package pe.edu.pe.ms_producto.Service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pe.edu.pe.ms_producto.Dto.*;
import pe.edu.pe.ms_producto.Entity.Producto;
import pe.edu.pe.ms_producto.Entity.Stock;
import pe.edu.pe.ms_producto.Repository.ProductoRepository;
import pe.edu.pe.ms_producto.Repository.StockRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StockServiceImpl implements StockService {

    private final StockRepository    stockRepository;
    private final ProductoRepository productoRepository;

    public StockServiceImpl(StockRepository stockRepository,
                            ProductoRepository productoRepository) {
        this.stockRepository    = stockRepository;
        this.productoRepository = productoRepository;
    }

    // ── Crear o actualizar stock ─────────────────────────────────────────────
    @Override
    @Transactional
    public StockResponseDTO guardar(StockRequestDTO request) {

        Producto producto = productoRepository.findById(request.getIdProducto())
                .orElseThrow(() -> new RuntimeException(
                        "Producto no encontrado con id: " + request.getIdProducto()));

        // Si ya existe stock para ese producto → actualizar, si no → crear
        Stock stock = stockRepository.findByProductoId(request.getIdProducto())
                .orElse(new Stock());

        stock.setProducto(producto);
        stock.setCantidad(request.getCantidad());
        // fechaActualizacion la setea @PrePersist/@PreUpdate automáticamente

        return mapearAResponse(stockRepository.save(stock));
    }

    // ── Listar todos ─────────────────────────────────────────────────────────
    @Override
    public List<StockResponseDTO> listar() {
        return stockRepository.findAll()
                .stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    // ── Buscar por id de stock ───────────────────────────────────────────────
    @Override
    public StockResponseDTO buscarPorId(Long id) {
        return stockRepository.findById(id)
                .map(this::mapearAResponse)
                .orElse(null);
    }

    // ── Buscar por id de producto ────────────────────────────────────────────
    @Override
    public StockResponseDTO buscarPorProducto(Long idProducto) {
        return stockRepository.findByProductoId(idProducto)
                .map(this::mapearAResponse)
                .orElse(null);
    }

    // ── Eliminar ─────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!stockRepository.existsById(id)) {
            throw new RuntimeException("Stock no encontrado con id: " + id);
        }
        stockRepository.deleteById(id);
    }

    // ── Stock bajo umbral ────────────────────────────────────────────────────
    @Override
    public List<StockResponseDTO> stockBajo(Integer umbral) {
        return stockRepository.findStockBajo(umbral)
                .stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    // ── Mapper: Stock → StockResponseDTO ────────────────────────────────────
    public StockResponseDTO mapearAResponse(Stock stock) {

        // 1. Categoria → CategoriaResponseDTO
        CategoriaResponseDTO categoriaDTO = null;
        if (stock.getProducto().getCategoria() != null) {
            categoriaDTO = new CategoriaResponseDTO(
                    stock.getProducto().getCategoria().getId(),
                    stock.getProducto().getCategoria().getNombre()
            );
        }

        // 2. Producto → ProductoResponseDTO
        Producto p = stock.getProducto();
        ProductoResponseDTO productoDTO = new ProductoResponseDTO(
                p.getId(),
                categoriaDTO,
                p.getCodigoBarras(),
                p.getNombre(),
                p.getPrecioCompra(),
                p.getPrecioVenta(),
                p.getUrlImagen(),
                p.getActivo()
        );

        // 3. Stock → StockResponseDTO
        return new StockResponseDTO(
                stock.getId(),
                productoDTO,
                stock.getCantidad(),
                stock.getFechaActualizacion()
        );
    }
}