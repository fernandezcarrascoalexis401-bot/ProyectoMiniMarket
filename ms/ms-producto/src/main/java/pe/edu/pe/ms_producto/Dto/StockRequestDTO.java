package pe.edu.pe.ms_producto.Dto;

public class StockRequestDTO {

    private Long idProducto;
    private Integer cantidad;

    public StockRequestDTO() {}

    public StockRequestDTO(Long idProducto, Integer cantidad) {
        this.idProducto = idProducto;
        this.cantidad = cantidad;
    }

    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}