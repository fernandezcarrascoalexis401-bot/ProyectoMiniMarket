package pe.edu.pe.ms_producto.Dto;

import java.time.LocalDateTime;

public class StockResponseDTO {

    private Long id;
    private ProductoResponseDTO producto;
    private Integer cantidad;
    private LocalDateTime fechaActualizacion;

    public StockResponseDTO() {}

    public StockResponseDTO(Long id, ProductoResponseDTO producto,
                            Integer cantidad, LocalDateTime fechaActualizacion) {
        this.id = id;
        this.producto = producto;
        this.cantidad = cantidad;
        this.fechaActualizacion = fechaActualizacion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ProductoResponseDTO getProducto() { return producto; }
    public void setProducto(ProductoResponseDTO producto) { this.producto = producto; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}