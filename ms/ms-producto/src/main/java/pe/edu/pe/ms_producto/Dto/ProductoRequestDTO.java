package pe.edu.pe.ms_producto.Dto;

public class ProductoRequestDTO {

    private Long idCategoria;
    private String nombre;
    private Double precioCompra;
    private Double precioVenta;
    private String urlImagen;
    private Boolean activo;

    public ProductoRequestDTO() {
    }

    public ProductoRequestDTO(Long idCategoria, String nombre, Double precioCompra,
                              Double precioVenta, String urlImagen, Boolean activo) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.urlImagen = urlImagen;
        this.activo = activo;
    }

    public Long getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Long idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(Double precioCompra) {
        this.precioCompra = precioCompra;
    }

    public Double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(Double precioVenta) {
        this.precioVenta = precioVenta;
    }

    public String getUrlImagen() {
        return urlImagen;
    }

    public void setUrlImagen(String urlImagen) {
        this.urlImagen = urlImagen;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}