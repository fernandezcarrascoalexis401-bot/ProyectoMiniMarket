package pe.edu.pe.venta_ms.service;
import pe.edu.pe.venta_ms.dto.ResumenVentaDTO;
import pe.edu.pe.venta_ms.dto.VentaRequestDTO;
import pe.edu.pe.venta_ms.dto.VentaResponseDTO;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface VentaService {

    VentaResponseDTO crear(VentaRequestDTO request);

    VentaResponseDTO obtenerPorId(Long id);

    List<VentaResponseDTO> obtenerTodas();

    VentaResponseDTO actualizar(Long id, VentaRequestDTO request);

    void eliminar(Long id);

    List<VentaResponseDTO> obtenerPorCliente(Long idCliente);

    List<VentaResponseDTO> obtenerPorVendedor(Long idVendedor);

    List<VentaResponseDTO> obtenerPorFecha(LocalDateTime inicio, LocalDateTime fin);

    List<ResumenVentaDTO> clienteQueComproMas();

    BigDecimal totalIngresosPorFecha(LocalDateTime inicio, LocalDateTime fin);

    BigDecimal totalIngresosPorVendedor(Long idVendedor);
    List<Object[]> obtenerVentasPorMetodoPago();
    Object[] resumenHoy();
}