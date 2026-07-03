package pe.edu.pe.ms_producto.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.pe.ms_producto.Client.UsuarioClient;
import pe.edu.pe.ms_producto.Dto.ProductoDaniadoRequest;
import pe.edu.pe.ms_producto.Dto.ProductoDaniadoResponse;
import pe.edu.pe.ms_producto.Dto.ProductoDaniadoResumenDTO;
import pe.edu.pe.ms_producto.Dto.ProductoResponseDTO;
import pe.edu.pe.ms_producto.Dto.UsuarioAdminDTO;
import pe.edu.pe.ms_producto.Entity.Producto;
import pe.edu.pe.ms_producto.Entity.ProductoDaniado;
import pe.edu.pe.ms_producto.Entity.Stock;
import pe.edu.pe.ms_producto.Repository.ProductoDaniadoRepository;
import pe.edu.pe.ms_producto.Repository.ProductoRepository;
import pe.edu.pe.ms_producto.Repository.StockRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductoDaniadoServiceImpl implements ProductoDaniadoService {

    private static final int JUSTIFICACION_MIN_LENGTH = 5;

    private final ProductoDaniadoRepository productoDaniadoRepository;
    private final ProductoRepository productoRepository;
    private final StockRepository stockRepository;
    private final UsuarioClient usuarioClient;

    public ProductoDaniadoServiceImpl(ProductoDaniadoRepository productoDaniadoRepository,
                                      ProductoRepository productoRepository,
                                      StockRepository stockRepository,
                                      UsuarioClient usuarioClient) {
        this.productoDaniadoRepository = productoDaniadoRepository;
        this.productoRepository = productoRepository;
        this.stockRepository = stockRepository;
        this.usuarioClient = usuarioClient;
    }

    @Override
    public List<ProductoDaniadoResponse> listar() {
        return productoDaniadoRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ProductoDaniadoResponse buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id no puede ser nulo");
        }
        return productoDaniadoRepository.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    @Override
    @Transactional
    public ProductoDaniadoResponse registrar(ProductoDaniadoRequest request) {

        validarRequest(request);

        Producto producto = productoRepository.findById(request.getIdProducto())
                .orElseThrow(() -> new RuntimeException(
                        "Producto no encontrado con id: " + request.getIdProducto()));

        UsuarioAdminDTO usuarioAdmin;
        try {
            usuarioAdmin = usuarioClient.findById(request.getIdUsuarioAdmin());
        } catch (Exception e) {
            throw new RuntimeException(
                    "Usuario administrador no encontrado con id: " + request.getIdUsuarioAdmin());
        }

        if (usuarioAdmin == null) {
            throw new RuntimeException(
                    "Usuario administrador no encontrado con id: " + request.getIdUsuarioAdmin());
        }

        Stock stock = stockRepository.findByProductoId(producto.getId())
                .orElseThrow(() -> new RuntimeException(
                        "No existe stock registrado para el producto"));

        if (stock.getCantidad() < request.getCantidad()) {
            throw new RuntimeException(
                    "Stock insuficiente. Disponible: " + stock.getCantidad()
                            + ", solicitado: " + request.getCantidad());
        }

        stock.setCantidad(stock.getCantidad() - request.getCantidad());
        stockRepository.save(stock);

        ProductoDaniado entidad = new ProductoDaniado();
        entidad.setProducto(producto);
        entidad.setIdUsuarioAdmin(request.getIdUsuarioAdmin());
        entidad.setCantidad(request.getCantidad());
        entidad.setJustificacion(request.getJustificacion().trim());

        ProductoDaniado guardado = productoDaniadoRepository.save(entidad);

        return mapToResponse(guardado);
    }

    @Override
    public List<ProductoDaniadoResponse> buscarPorProducto(Long idProducto) {
        if (idProducto == null) {
            throw new IllegalArgumentException("El id de producto no puede ser nulo");
        }
        return productoDaniadoRepository.findByProductoId(idProducto).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<ProductoDaniadoResponse> buscarPorUsuarioAdmin(Long idUsuarioAdmin) {
        if (idUsuarioAdmin == null) {
            throw new IllegalArgumentException("El id de usuario no puede ser nulo");
        }
        return productoDaniadoRepository.findByIdUsuarioAdmin(idUsuarioAdmin).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<ProductoDaniadoResponse> buscarPorRangoFecha(LocalDateTime inicio, LocalDateTime fin) {
        if (inicio == null || fin == null) {
            throw new IllegalArgumentException("Debe indicar fecha de inicio y fin");
        }
        if (inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha fin");
        }
        return productoDaniadoRepository.findByFechaReporteBetween(inicio, fin).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<ProductoDaniadoResumenDTO> resumenPorProducto() {
        List<Object[]> filas = productoDaniadoRepository.resumenPorProducto();
        return filas.stream()
                .map(fila -> new ProductoDaniadoResumenDTO(
                        (Long) fila[0],
                        (String) fila[1],
                        (Long) fila[2],
                        fila[3] != null ? ((Number) fila[3]).longValue() : 0L,
                        (LocalDateTime) fila[4]))
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id no puede ser nulo");
        }
        if (!productoDaniadoRepository.existsById(id)) {
            throw new RuntimeException("No existe el reporte con id: " + id);
        }
        productoDaniadoRepository.deleteById(id);
    }

    private void validarRequest(ProductoDaniadoRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula");
        }
        if (request.getIdProducto() == null) {
            throw new IllegalArgumentException("Debe indicar el producto");
        }
        if (request.getIdUsuarioAdmin() == null) {
            throw new IllegalArgumentException("Debe indicar el usuario responsable");
        }
        if (request.getCantidad() == null || request.getCantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        if (request.getJustificacion() == null || request.getJustificacion().trim().length() < JUSTIFICACION_MIN_LENGTH) {
            throw new IllegalArgumentException(
                    "La justificación debe tener al menos " + JUSTIFICACION_MIN_LENGTH + " caracteres");
        }
    }

    private ProductoDaniadoResponse mapToResponse(ProductoDaniado entidad) {

        UsuarioAdminDTO usuarioAdmin;

        try {
            usuarioAdmin = usuarioClient.findById(entidad.getIdUsuarioAdmin());
        } catch (Exception e) {
            usuarioAdmin = null;
        }

        Producto producto = entidad.getProducto();
        ProductoResponseDTO productoDTO = null;

        if (producto != null) {
            productoDTO = new ProductoResponseDTO(
                    producto.getId(),
                    null,
                    producto.getCodigoBarras(),
                    producto.getNombre(),
                    producto.getPrecioCompra(),
                    producto.getPrecioVenta(),
                    producto.getUrlImagen(),
                    producto.getActivo()
            );
        }

        return new ProductoDaniadoResponse(
                entidad.getId(),
                productoDTO,
                usuarioAdmin,
                entidad.getCantidad(),
                entidad.getJustificacion(),
                entidad.getFechaReporte()
        );
    }
}