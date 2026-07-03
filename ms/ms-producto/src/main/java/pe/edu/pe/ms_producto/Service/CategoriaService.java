package pe.edu.pe.ms_producto.Service;

import pe.edu.pe.ms_producto.Dto.CategoriaRequestDTO;
import pe.edu.pe.ms_producto.Dto.CategoriaResponseDTO;

import java.util.List;

public interface CategoriaService {

    CategoriaResponseDTO guardar(CategoriaRequestDTO request);

    List<CategoriaResponseDTO> listar();

    CategoriaResponseDTO buscarPorId(Long id);

    CategoriaResponseDTO actualizar(Long id, CategoriaRequestDTO request);

    void eliminar(Long id);
}