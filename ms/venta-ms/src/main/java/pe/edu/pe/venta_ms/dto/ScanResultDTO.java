package pe.edu.pe.venta_ms.dto;

public class ScanResultDTO {
    private String codigoBarras;
    private ProductoDTO producto;
    private Integer stockDisponible;
    private String mensaje;

    public ScanResultDTO() {}

    public ScanResultDTO(String codigoBarras, ProductoDTO producto,
                         Integer stockDisponible, String mensaje) {
        this.codigoBarras = codigoBarras;
        this.producto = producto;
        this.stockDisponible = stockDisponible;
        this.mensaje = mensaje;
    }

    // getters y setters
    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }
    public ProductoDTO getProducto() { return producto; }
    public void setProducto(ProductoDTO producto) { this.producto = producto; }
    public Integer getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(Integer stockDisponible) { this.stockDisponible = stockDisponible; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
