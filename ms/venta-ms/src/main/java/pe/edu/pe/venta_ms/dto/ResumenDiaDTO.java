package pe.edu.pe.venta_ms.dto;
import java.math.BigDecimal;

public class ResumenDiaDTO {
    private BigDecimal totalIngresos;
    private Long cantidadVentas;
    private String fecha;

    public ResumenDiaDTO(BigDecimal totalIngresos, Long cantidadVentas, String fecha) {
        this.totalIngresos = totalIngresos;
        this.cantidadVentas = cantidadVentas;
        this.fecha = fecha;
    }
    // getters y setters
    public BigDecimal getTotalIngresos() { return totalIngresos; }
    public void setTotalIngresos(BigDecimal totalIngresos) { this.totalIngresos = totalIngresos; }
    public Long getCantidadVentas() { return cantidadVentas; }
    public void setCantidadVentas(Long cantidadVentas) { this.cantidadVentas = cantidadVentas; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}