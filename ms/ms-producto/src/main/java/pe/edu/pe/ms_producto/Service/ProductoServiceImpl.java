package pe.edu.pe.ms_producto.Service;

import org.springframework.stereotype.Service;
import pe.edu.pe.ms_producto.Dto.CategoriaResponseDTO;
import pe.edu.pe.ms_producto.Dto.ProductoRequestDTO;
import pe.edu.pe.ms_producto.Dto.ProductoResponseDTO;
import pe.edu.pe.ms_producto.Entity.Categoria;
import pe.edu.pe.ms_producto.Entity.Producto;
import pe.edu.pe.ms_producto.Repository.CategoriaRepository;
import pe.edu.pe.ms_producto.Repository.ProductoRepository;

import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository repository;
    private final CategoriaRepository categoriaRepository;

    public ProductoServiceImpl(ProductoRepository repository, CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public ProductoResponseDTO guardar(ProductoRequestDTO request) {

        if (request.getIdCategoria() == null) {
            throw new RuntimeException("Debe indicar una categoría válida");
        }

        Categoria categoria = categoriaRepository.findById(request.getIdCategoria())
                .orElseThrow(() -> new RuntimeException(
                        "Categoría no encontrada con id: " + request.getIdCategoria()));

        Producto producto = new Producto();
        producto.setCategoria(categoria);
        producto.setNombre(request.getNombre());
        producto.setPrecioCompra(request.getPrecioCompra());
        producto.setPrecioVenta(request.getPrecioVenta());
        producto.setUrlImagen(request.getUrlImagen());
        producto.setActivo(request.getActivo() != null ? request.getActivo() : true);

        // Código de barras generado automáticamente (aún no hay lector Arduino)
        producto.setCodigoBarras(String.valueOf(System.currentTimeMillis()));

        Producto guardado = repository.save(producto);
        return mapToResponse(guardado);
    }

    @Override
    public List<ProductoResponseDTO> listar() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ProductoResponseDTO buscarPorId(Long id) {
        return repository.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    @Override
    public ProductoResponseDTO actualizar(Long id, ProductoRequestDTO request) {

        Producto producto = repository.findById(id).orElse(null);
        if (producto == null) {
            return null;
        }

        if (request.getIdCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(request.getIdCategoria())
                    .orElseThrow(() -> new RuntimeException(
                            "Categoría no encontrada con id: " + request.getIdCategoria()));
            producto.setCategoria(categoria);
        }

        producto.setNombre(request.getNombre());
        producto.setPrecioCompra(request.getPrecioCompra());
        producto.setPrecioVenta(request.getPrecioVenta());
        producto.setUrlImagen(request.getUrlImagen());

        if (request.getActivo() != null) {
            producto.setActivo(request.getActivo());
        }

        Producto actualizado = repository.save(producto);
        return mapToResponse(actualizado);
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    @Override
    public ProductoResponseDTO buscarPorCodigoBarras(String codigoBarras) {
        return repository.findByCodigoBarras(codigoBarras)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException(
                        "Producto no encontrado con código de barras: " + codigoBarras));
    }

    @Override
    public List<ProductoResponseDTO> buscarPorNombre(String nombre) {
        return repository.findByNombreContainingIgnoreCase(nombre).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<ProductoResponseDTO> listarActivos() {
        return repository.findAll().stream()
                .filter(Producto::getActivo)
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ProductoResponseDTO cambiarEstado(Long id, Boolean activo) {
        Producto producto = repository.findById(id).orElse(null);
        if (producto == null) {
            return null;
        }
        producto.setActivo(activo);
        Producto actualizado = repository.save(producto);
        return mapToResponse(actualizado);
    }

    private ProductoResponseDTO mapToResponse(Producto producto) {
        CategoriaResponseDTO categoriaDTO = producto.getCategoria() != null
                ? new CategoriaResponseDTO(producto.getCategoria().getId(), producto.getCategoria().getNombre())
                : null;

        return new ProductoResponseDTO(
                producto.getId(),
                categoriaDTO,
                producto.getCodigoBarras(),
                producto.getNombre(),
                producto.getPrecioCompra(),
                producto.getPrecioVenta(),
                producto.getUrlImagen(),
                producto.getActivo()
        );
    }
}