package pe.edu.pe.venta_ms.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pe.edu.pe.venta_ms.FeignClient.StockFeignClient;
import pe.edu.pe.venta_ms.dto.DetalleVentaRequestDTO;
import pe.edu.pe.venta_ms.dto.DetalleVentaResponseDTO;
import pe.edu.pe.venta_ms.dto.StockDTO;
import pe.edu.pe.venta_ms.entity.DetalleVenta;
import pe.edu.pe.venta_ms.entity.Venta;
import pe.edu.pe.venta_ms.repository.DetalleVentaRepository;
import pe.edu.pe.venta_ms.repository.VentaRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class DetalleVentaServiceImpl implements DetalleVentaService {

    private final DetalleVentaRepository detalleVentaRepository;
    private final VentaRepository        ventaRepository;
    private final StockFeignClient        stockFeignClient;

    public DetalleVentaServiceImpl(DetalleVentaRepository detalleVentaRepository,
                                   VentaRepository        ventaRepository,
                                   StockFeignClient        stockFeignClient) {
        this.detalleVentaRepository = detalleVentaRepository;
        this.ventaRepository        = ventaRepository;
        this.stockFeignClient        = stockFeignClient;
    }

    @Override
    @Transactional
    public DetalleVentaResponseDTO crear(Long idVenta, DetalleVentaRequestDTO request) {
        Venta venta = ventaRepository.findById(idVenta)
                .orElseThrow(() -> new RuntimeException(
                        "Venta no encontrada con id: " + idVenta));

        // Verificar stock disponible
        StockDTO stock = stockFeignClient.obtenerStockPorProducto(request.getIdProducto());

        if (stock == null) {
            throw new RuntimeException(
                    "No existe stock para el producto id: " + request.getIdProducto());
        }
        if (stock.getCantidad() < request.getCantidad()) {
            throw new RuntimeException(
                    "Stock insuficiente. Disponible: " + stock.getCantidad()
                            + ", solicitado: " + request.getCantidad());
        }

        // ✅ Descontar usando el nuevo endpoint limpio
        stockFeignClient.descontarStock(request.getIdProducto(), request.getCantidad());

        DetalleVenta detalle = new DetalleVenta(
                null, venta,
                request.getIdProducto(),
                request.getCantidad(),
                request.getPrecioUnitario()
        );

        // Refrescar stock para el response (ya con la cantidad actualizada)
        StockDTO stockActualizado = stockFeignClient
                .obtenerStockPorProducto(request.getIdProducto());

        return mapearAResponse(detalleVentaRepository.save(detalle), stockActualizado);
    }

    @Override
    public DetalleVentaResponseDTO obtenerPorId(Long id) {
        DetalleVenta detalle = detalleVentaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Detalle no encontrado con id: " + id));
        StockDTO stock = stockFeignClient.obtenerStockPorProducto(detalle.getIdProducto());
        return mapearAResponse(detalle, stock);
    }

    @Override
    public List<DetalleVentaResponseDTO> obtenerPorVenta(Long idVenta) {
        List<DetalleVentaResponseDTO> respuesta = new ArrayList<>();
        for (DetalleVenta d : detalleVentaRepository.findByVentaId(idVenta)) {
            StockDTO stock = stockFeignClient.obtenerStockPorProducto(d.getIdProducto());
            respuesta.add(mapearAResponse(d, stock));
        }
        return respuesta;
    }

    @Override
    @Transactional
    public DetalleVentaResponseDTO actualizar(Long id, DetalleVentaRequestDTO request) {
        DetalleVenta detalle = detalleVentaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Detalle no encontrado con id: " + id));

        StockDTO stock = stockFeignClient.obtenerStockPorProducto(detalle.getIdProducto());
        if (stock == null) {
            throw new RuntimeException(
                    "No existe stock para el producto id: " + detalle.getIdProducto());
        }

        int diferencia = request.getCantidad() - detalle.getCantidad();

        if (diferencia > 0) {
            // Se piden más unidades → descontar la diferencia
            if (stock.getCantidad() < diferencia) {
                throw new RuntimeException(
                        "Stock insuficiente. Disponible: " + stock.getCantidad()
                                + ", adicional requerido: " + diferencia);
            }
            // ✅ Solo descontar la diferencia positiva
            stockFeignClient.descontarStock(detalle.getIdProducto(), diferencia);

        } else if (diferencia < 0) {
            // Se piden menos unidades → devolver al stock
            // ✅ Necesitamos un endpoint de devolución también
            // Por ahora usamos el endpoint de edición solo para devolver:
            stockFeignClient.devolverStock(detalle.getIdProducto(), Math.abs(diferencia));
        }
        // diferencia == 0 → no tocar el stock

        detalle.setCantidad(request.getCantidad());
        detalle.setPrecioUnitario(request.getPrecioUnitario());

        StockDTO stockActualizado = stockFeignClient
                .obtenerStockPorProducto(detalle.getIdProducto());

        return mapearAResponse(detalleVentaRepository.save(detalle), stockActualizado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        DetalleVenta detalle = detalleVentaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Detalle no encontrado con id: " + id));

        // Devolver unidades al stock cuando se cancela el detalle
        StockDTO stock = stockFeignClient.obtenerStockPorProducto(detalle.getIdProducto());
        if (stock != null) {
            // ✅ Devolución limpia
            stockFeignClient.devolverStock(detalle.getIdProducto(), detalle.getCantidad());
        }

        detalleVentaRepository.deleteById(id);
    }

    @Override
    public List<Object[]> productoMasVendido() {
        return detalleVentaRepository.productoMasVendido();
    }

    // ── Mapper privado ───────────────────────────────────────────────────────
    private DetalleVentaResponseDTO mapearAResponse(DetalleVenta d, StockDTO stock) {
        BigDecimal subtotal  = d.getPrecioUnitario()
                .multiply(BigDecimal.valueOf(d.getCantidad()));
        BigDecimal ganancia  = BigDecimal.ZERO;
        String nombreProducto = "N/A";

        if (stock != null && stock.getProducto() != null) {
            nombreProducto = stock.getProducto().getNombre();
            BigDecimal pv  = stock.getProducto().getPrecioVenta();
            BigDecimal pc  = stock.getProducto().getPrecioCompra();
            if (pv != null && pc != null) {
                ganancia = pv.subtract(pc).multiply(BigDecimal.valueOf(d.getCantidad()));
            }
        }

        return new DetalleVentaResponseDTO(
                d.getId(), d.getVenta().getId(), d.getIdProducto(),
                nombreProducto, d.getCantidad(),
                d.getPrecioUnitario(), subtotal, ganancia
        );
    }
}