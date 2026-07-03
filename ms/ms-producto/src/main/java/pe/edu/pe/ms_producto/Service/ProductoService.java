package pe.edu.pe.ms_producto.Service;

import pe.edu.pe.ms_producto.Dto.ProductoRequestDTO;
import pe.edu.pe.ms_producto.Dto.ProductoResponseDTO;

import java.util.List;

public interface ProductoService {

    ProductoResponseDTO guardar(ProductoRequestDTO request);

    List<ProductoResponseDTO> listar();

    ProductoResponseDTO buscarPorId(Long id);

    ProductoResponseDTO actualizar(Long id, ProductoRequestDTO request);

    void eliminar(Long id);

    ProductoResponseDTO buscarPorCodigoBarras(String codigoBarras);

    List<ProductoResponseDTO> buscarPorNombre(String nombre);

    List<ProductoResponseDTO> listarActivos();

    ProductoResponseDTO cambiarEstado(Long id, Boolean activo);
}