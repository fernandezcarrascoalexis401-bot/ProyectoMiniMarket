package pe.edu.pe.ms_producto.Dto;

public class ProductoResponseDTO {

    private Long id;
    private CategoriaResponseDTO categoria;
    private String codigoBarras;
    private String nombre;
    private Double precioCompra;
    private Double precioVenta;
    private String urlImagen;
    private Boolean activo;

    public ProductoResponseDTO() {
    }

    public ProductoResponseDTO(Long id, CategoriaResponseDTO categoria, String codigoBarras,
                               String nombre, Double precioCompra, Double precioVenta,
                               String urlImagen, Boolean activo) {
        this.id = id;
        this.categoria = categoria;
        this.codigoBarras = codigoBarras;
        this.nombre = nombre;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.urlImagen = urlImagen;
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CategoriaResponseDTO getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaResponseDTO categoria) {
        this.categoria = categoria;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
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