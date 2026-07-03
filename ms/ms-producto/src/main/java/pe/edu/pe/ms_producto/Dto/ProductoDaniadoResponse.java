package pe.edu.pe.ms_producto.Dto;

import pe.edu.pe.ms_producto.Entity.Producto;
import java.time.LocalDateTime;

public class ProductoDaniadoResponse {

    private Long id;
    private ProductoResponseDTO producto;
    private UsuarioAdminDTO usuarioAdmin;
    private Integer cantidad;
    private String justificacion;
    private LocalDateTime fechaReporte;

    public ProductoDaniadoResponse() {
    }

    public ProductoDaniadoResponse(Long id, ProductoResponseDTO producto, UsuarioAdminDTO usuarioAdmin, Integer cantidad, String justificacion, LocalDateTime fechaReporte) {
        this.id = id;
        this.producto = producto;
        this.usuarioAdmin = usuarioAdmin;
        this.cantidad = cantidad;
        this.justificacion = justificacion;
        this.fechaReporte = fechaReporte;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ProductoResponseDTO getProducto() {
        return producto;
    }

    public void setProducto(ProductoResponseDTO producto) {
        this.producto = producto;
    }

    public UsuarioAdminDTO getUsuarioAdmin() {
        return usuarioAdmin;
    }

    public void setUsuarioAdmin(UsuarioAdminDTO usuarioAdmin) {
        this.usuarioAdmin = usuarioAdmin;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getJustificacion() {
        return justificacion;
    }

    public void setJustificacion(String justificacion) {
        this.justificacion = justificacion;
    }

    public LocalDateTime getFechaReporte() {
        return fechaReporte;
    }

    public void setFechaReporte(LocalDateTime fechaReporte) {
        this.fechaReporte = fechaReporte;
    }
}