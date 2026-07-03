package pe.edu.pe.ms_producto.Service;

import pe.edu.pe.ms_producto.Dto.StockRequestDTO;
import pe.edu.pe.ms_producto.Dto.StockResponseDTO;
import java.util.List;

public interface StockService {
    StockResponseDTO guardar(StockRequestDTO request);
    List<StockResponseDTO> listar();
    StockResponseDTO buscarPorId(Long id);
    StockResponseDTO buscarPorProducto(Long idProducto);
    void eliminar(Long id);
    List<StockResponseDTO> stockBajo(Integer umbral);
}