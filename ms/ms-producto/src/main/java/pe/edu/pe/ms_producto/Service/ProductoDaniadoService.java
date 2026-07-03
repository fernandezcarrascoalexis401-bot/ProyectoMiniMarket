package pe.edu.pe.ms_producto.Service;

import pe.edu.pe.ms_producto.Dto.ProductoDaniadoRequest;
import pe.edu.pe.ms_producto.Dto.ProductoDaniadoResponse;
import pe.edu.pe.ms_producto.Dto.ProductoDaniadoResumenDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface ProductoDaniadoService {
    List<ProductoDaniadoResponse> listar();
    ProductoDaniadoResponse buscarPorId(Long id);
    ProductoDaniadoResponse registrar(ProductoDaniadoRequest request);
    List<ProductoDaniadoResponse> buscarPorProducto(Long idProducto);
    List<ProductoDaniadoResponse> buscarPorUsuarioAdmin(Long idUsuarioAdmin);
    List<ProductoDaniadoResponse> buscarPorRangoFecha(LocalDateTime inicio, LocalDateTime fin);
    List<ProductoDaniadoResumenDTO> resumenPorProducto();
    void eliminar(Long id);
}