package pe.edu.pe.venta_ms.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pe.edu.pe.venta_ms.FeignClient.ClienteFeignClient;
import pe.edu.pe.venta_ms.FeignClient.StockFeignClient;
import pe.edu.pe.venta_ms.dto.*;
import pe.edu.pe.venta_ms.entity.DetalleVenta;
import pe.edu.pe.venta_ms.entity.Venta;
import pe.edu.pe.venta_ms.repository.DetalleVentaRepository;
import pe.edu.pe.venta_ms.repository.VentaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ClienteFeignClient clienteFeignClient;
    private final StockFeignClient stockFeignClient;

    public VentaServiceImpl(VentaRepository ventaRepository,
                            DetalleVentaRepository detalleVentaRepository,
                            ClienteFeignClient clienteFeignClient,
                            StockFeignClient stockFeignClient) {
        this.ventaRepository = ventaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.clienteFeignClient = clienteFeignClient;
        this.stockFeignClient = stockFeignClient;
    }

    @Override
    @Transactional
    public VentaResponseDTO crear(VentaRequestDTO request) {

        // ── 1. Resolver cliente ──────────────────────────────────────────────
        Long idCliente;
        String nombreCliente;

        if (request.getIdCliente() == null) {
            if (request.getClienteNuevo() == null) {
                throw new RuntimeException(
                        "Debe enviar idCliente o los datos del cliente nuevo.");
            }
            ClienteDTO clienteCreado = clienteFeignClient.crear(request.getClienteNuevo());
            idCliente    = clienteCreado.getId();
            nombreCliente = clienteCreado.getNombres() + " " + clienteCreado.getApellidos();
        } else {
            ClienteDTO clienteExistente = clienteFeignClient.obtenerPorId(request.getIdCliente());
            if (clienteExistente == null) {
                throw new RuntimeException(
                        "No se encontró el cliente con id: " + request.getIdCliente());
            }
            idCliente    = clienteExistente.getId();
            nombreCliente = clienteExistente.getNombres() + " " + clienteExistente.getApellidos();
        }

        if (request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new RuntimeException("La venta debe tener al menos un producto.");
        }

        // ── 2. Guardar cabecera de venta (total se recalcula luego) ─────────
        Venta venta = new Venta(
                null,
                idCliente,
                request.getIdUsuarioVendedor(),
                LocalDateTime.now(),
                request.getMetodoPago(),
                request.getCodigoValidacion(),
                BigDecimal.ZERO,   // total provisional
                null
        );
        Venta ventaGuardada = ventaRepository.save(venta);

        // ── 3. Procesar cada detalle ─────────────────────────────────────────
        List<DetalleVenta> detallesGuardados = new ArrayList<>();
        BigDecimal totalCalculado = BigDecimal.ZERO;

        for (DetalleVentaRequestDTO detalleReq : request.getDetalles()) {

            // 3a. Verificar stock disponible
            StockDTO stock = stockFeignClient.obtenerStockPorProducto(
                    detalleReq.getIdProducto());

            if (stock == null) {
                throw new RuntimeException(
                        "No existe stock para el producto id: "
                                + detalleReq.getIdProducto());
            }

            if (stock.getCantidad() < detalleReq.getCantidad()) {
                throw new RuntimeException(
                        "Stock insuficiente para el producto id: "
                                + detalleReq.getIdProducto()
                                + ". Disponible: " + stock.getCantidad()
                                + ", solicitado: " + detalleReq.getCantidad());
            }

            // 3b. Calcular precio real
            if (stock.getProducto() != null
                    && stock.getProducto().getPrecioVenta() != null) {
                totalCalculado = totalCalculado.add(
                        stock.getProducto().getPrecioVenta()
                                .multiply(BigDecimal.valueOf(detalleReq.getCantidad())));
            }

            // ✅ 3c. Descontar stock — un solo endpoint limpio, sin mandar
            //         el objeto StockDTO completo de vuelta
            stockFeignClient.descontarStock(
                    detalleReq.getIdProducto(),
                    detalleReq.getCantidad());

            // 3d. Guardar detalle
            DetalleVenta detalle = new DetalleVenta(
                    null,
                    ventaGuardada,
                    detalleReq.getIdProducto(),
                    detalleReq.getCantidad(),
                    detalleReq.getPrecioUnitario()
            );
            detallesGuardados.add(detalleVentaRepository.save(detalle));
        }

        // ── 4. Actualizar total real ─────────────────────────────────────────
        ventaGuardada.setTotal(totalCalculado);
        ventaGuardada = ventaRepository.save(ventaGuardada);

        // ── 5. Construir respuesta ───────────────────────────────────────────
        List<DetalleVentaResponseDTO> detallesResponse = new ArrayList<>();

        for (DetalleVenta d : detallesGuardados) {
            BigDecimal subtotal = d.getPrecioUnitario()
                    .multiply(BigDecimal.valueOf(d.getCantidad()));

            // Una sola llamada al stock para armar el response
            StockDTO stockResp = stockFeignClient
                    .obtenerStockPorProducto(d.getIdProducto());

            BigDecimal ganancia = BigDecimal.ZERO;
            String nombreProducto = "N/A";

            if (stockResp != null && stockResp.getProducto() != null) {
                nombreProducto = stockResp.getProducto().getNombre();
                BigDecimal pv = stockResp.getProducto().getPrecioVenta();
                BigDecimal pc = stockResp.getProducto().getPrecioCompra();
                if (pv != null && pc != null) {
                    ganancia = pv.subtract(pc)
                            .multiply(BigDecimal.valueOf(d.getCantidad()));
                }
            }

            detallesResponse.add(new DetalleVentaResponseDTO(
                    d.getId(),
                    ventaGuardada.getId(),
                    d.getIdProducto(),
                    nombreProducto,
                    d.getCantidad(),
                    d.getPrecioUnitario(),
                    subtotal,
                    ganancia
            ));
        }

        return new VentaResponseDTO(
                ventaGuardada.getId(),
                idCliente,
                nombreCliente,
                ventaGuardada.getIdUsuarioVendedor(),
                ventaGuardada.getFechaVenta(),
                ventaGuardada.getMetodoPago(),
                ventaGuardada.getCodigoValidacion(),
                ventaGuardada.getTotal(),
                detallesResponse
        );
    }

    // ── El resto de métodos no cambia ────────────────────────────────────────

    @Override
    public VentaResponseDTO obtenerPorId(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Venta no encontrada con id: " + id));
        return mapearVentaAResponse(venta);
    }

    @Override
    public List<VentaResponseDTO> obtenerTodas() {
        List<VentaResponseDTO> respuesta = new ArrayList<>();
        for (Venta v : ventaRepository.findAll()) {
            respuesta.add(mapearVentaAResponse(v));
        }
        return respuesta;
    }

    @Override
    @Transactional
    public VentaResponseDTO actualizar(Long id, VentaRequestDTO request) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Venta no encontrada con id: " + id));

        if (request.getMetodoPago()       != null) venta.setMetodoPago(request.getMetodoPago());
        if (request.getCodigoValidacion() != null) venta.setCodigoValidacion(request.getCodigoValidacion());
        if (request.getTotal()            != null) venta.setTotal(request.getTotal());

        return mapearVentaAResponse(ventaRepository.save(venta));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!ventaRepository.existsById(id)) {
            throw new RuntimeException("Venta no encontrada con id: " + id);
        }
        ventaRepository.deleteById(id);
    }

    @Override
    public List<VentaResponseDTO> obtenerPorCliente(Long idCliente) {
        List<VentaResponseDTO> respuesta = new ArrayList<>();
        for (Venta v : ventaRepository.findByIdCliente(idCliente)) {
            respuesta.add(mapearVentaAResponse(v));
        }
        return respuesta;
    }

    @Override
    public List<VentaResponseDTO> obtenerPorVendedor(Long idVendedor) {
        List<VentaResponseDTO> respuesta = new ArrayList<>();
        for (Venta v : ventaRepository.findByIdUsuarioVendedor(idVendedor)) {
            respuesta.add(mapearVentaAResponse(v));
        }
        return respuesta;
    }

    @Override
    public List<VentaResponseDTO> obtenerPorFecha(LocalDateTime inicio, LocalDateTime fin) {
        List<VentaResponseDTO> respuesta = new ArrayList<>();
        for (Venta v : ventaRepository.findByFechaVentaBetween(inicio, fin)) {
            respuesta.add(mapearVentaAResponse(v));
        }
        return respuesta;
    }

    @Override public List<ResumenVentaDTO> clienteQueComproMas()  { return ventaRepository.clienteQueComproMas(); }
    @Override public List<Object[]> obtenerVentasPorMetodoPago()  { return ventaRepository.ventasPorMetodoPago(); }
    @Override
    public Object[] resumenHoy() {
        return ventaRepository.resumenHoy();
    }
    @Override
    public BigDecimal totalIngresosPorFecha(LocalDateTime inicio, LocalDateTime fin) {
        BigDecimal t = ventaRepository.totalIngresosPorFecha(inicio, fin);
        return t != null ? t : BigDecimal.ZERO;
    }

    @Override
    public BigDecimal totalIngresosPorVendedor(Long idVendedor) {
        BigDecimal t = ventaRepository.totalIngresosPorVendedor(idVendedor);
        return t != null ? t : BigDecimal.ZERO;
    }

    // ── Mapper privado ───────────────────────────────────────────────────────
    private VentaResponseDTO mapearVentaAResponse(Venta venta) {
        List<DetalleVenta> detalles = detalleVentaRepository.findByVentaId(venta.getId());
        List<DetalleVentaResponseDTO> detallesResponse = new ArrayList<>();

        for (DetalleVenta d : detalles) {
            BigDecimal subtotal = d.getPrecioUnitario()
                    .multiply(BigDecimal.valueOf(d.getCantidad()));

            StockDTO stock = stockFeignClient.obtenerStockPorProducto(d.getIdProducto());
            BigDecimal ganancia = BigDecimal.ZERO;
            String nombreProducto = "N/A";

            if (stock != null && stock.getProducto() != null) {
                nombreProducto = stock.getProducto().getNombre();
                BigDecimal pv = stock.getProducto().getPrecioVenta();
                BigDecimal pc = stock.getProducto().getPrecioCompra();
                if (pv != null && pc != null) {
                    ganancia = pv.subtract(pc)
                            .multiply(BigDecimal.valueOf(d.getCantidad()));
                }
            }

            detallesResponse.add(new DetalleVentaResponseDTO(
                    d.getId(), venta.getId(), d.getIdProducto(),
                    nombreProducto, d.getCantidad(),
                    d.getPrecioUnitario(), subtotal, ganancia
            ));
        }

        String nombreCliente = "N/A";
        try {
            ClienteDTO cliente = clienteFeignClient.obtenerPorId(venta.getIdCliente());
            if (cliente != null) {
                nombreCliente = cliente.getNombres() + " " + cliente.getApellidos();
            }
        } catch (Exception ignored) {}

        return new VentaResponseDTO(
                venta.getId(), venta.getIdCliente(), nombreCliente,
                venta.getIdUsuarioVendedor(), venta.getFechaVenta(),
                venta.getMetodoPago(), venta.getCodigoValidacion(),
                venta.getTotal(), detallesResponse
        );
    }


}