package pe.edu.pe.venta_ms.dto;

import java.math.BigDecimal;

public class ResumenVentaDTO {

    private Long idCliente;
    private Long totalVentas;
    private BigDecimal totalIngresos;

    public ResumenVentaDTO() {
    }

    public ResumenVentaDTO(Long idCliente, Long totalVentas, BigDecimal totalIngresos) {
        this.idCliente = idCliente;
        this.totalVentas = totalVentas;
        this.totalIngresos = totalIngresos;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public Long getTotalVentas() {
        return totalVentas;
    }

    public void setTotalVentas(Long totalVentas) {
        this.totalVentas = totalVentas;
    }

    public BigDecimal getTotalIngresos() {
        return totalIngresos;
    }

    public void setTotalIngresos(BigDecimal totalIngresos) {
        this.totalIngresos = totalIngresos;
    }
}