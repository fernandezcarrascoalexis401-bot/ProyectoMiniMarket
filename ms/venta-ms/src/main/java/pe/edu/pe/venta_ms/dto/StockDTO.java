package pe.edu.pe.venta_ms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StockDTO {

    private Long id;
    private ProductoDTO producto;
    private Long idCategoria;
    private Integer cantidad;
    private LocalDateTime fechaActualizacion;

    public StockDTO() {}

    public StockDTO(Long id, ProductoDTO producto, Long idCategoria,
                    Integer cantidad, LocalDateTime fechaActualizacion) {
        this.id = id;
        this.producto = producto;
        this.idCategoria = idCategoria;
        this.cantidad = cantidad;
        this.fechaActualizacion = fechaActualizacion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ProductoDTO getProducto() { return producto; }
    public void setProducto(ProductoDTO producto) { this.producto = producto; }
    public Long getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Long idCategoria) { this.idCategoria = idCategoria; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}