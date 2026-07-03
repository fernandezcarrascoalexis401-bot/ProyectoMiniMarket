package pe.edu.pe.ms_producto.Dto;

import java.time.LocalDateTime;

public class ProductoDaniadoResumenDTO {

    private Long idProducto;
    private String nombreProducto;
    private Long totalReportes;
    private Long totalUnidadesDaniadas;
    private LocalDateTime ultimoReporte;

    public ProductoDaniadoResumenDTO() {
    }

    public ProductoDaniadoResumenDTO(Long idProducto, String nombreProducto, Long totalReportes,
                                     Long totalUnidadesDaniadas, LocalDateTime ultimoReporte) {
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.totalReportes = totalReportes;
        this.totalUnidadesDaniadas = totalUnidadesDaniadas;
        this.ultimoReporte = ultimoReporte;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public Long getTotalReportes() {
        return totalReportes;
    }

    public void setTotalReportes(Long totalReportes) {
        this.totalReportes = totalReportes;
    }

    public Long getTotalUnidadesDaniadas() {
        return totalUnidadesDaniadas;
    }

    public void setTotalUnidadesDaniadas(Long totalUnidadesDaniadas) {
        this.totalUnidadesDaniadas = totalUnidadesDaniadas;
    }

    public LocalDateTime getUltimoReporte() {
        return ultimoReporte;
    }

    public void setUltimoReporte(LocalDateTime ultimoReporte) {
        this.ultimoReporte = ultimoReporte;
    }
}