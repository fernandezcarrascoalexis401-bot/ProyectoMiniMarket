package pe.edu.pe.venta_ms.service;


import pe.edu.pe.venta_ms.dto.DetalleVentaRequestDTO;
import pe.edu.pe.venta_ms.dto.DetalleVentaResponseDTO;

import java.util.List;

public interface DetalleVentaService {

    DetalleVentaResponseDTO crear(Long idVenta, DetalleVentaRequestDTO request);

    DetalleVentaResponseDTO obtenerPorId(Long id);

    List<DetalleVentaResponseDTO> obtenerPorVenta(Long idVenta);

    DetalleVentaResponseDTO actualizar(Long id, DetalleVentaRequestDTO request);

    void eliminar(Long id);

    List<Object[]> productoMasVendido();
}