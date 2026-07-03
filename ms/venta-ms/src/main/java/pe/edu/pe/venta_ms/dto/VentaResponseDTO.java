package pe.edu.pe.venta_ms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VentaResponseDTO {

    private Long id;
    private Long idCliente;
    private String nombreCliente;
    private Long idUsuarioVendedor;
    private LocalDateTime fechaVenta;
    private String metodoPago;
    private String codigoValidacion;
    private BigDecimal total;
    private List<DetalleVentaResponseDTO> detalles;

    public VentaResponseDTO() {}

    public VentaResponseDTO(Long id, Long idCliente, String nombreCliente,
                            Long idUsuarioVendedor, LocalDateTime fechaVenta,
                            String metodoPago, String codigoValidacion,
                            BigDecimal total, List<DetalleVentaResponseDTO> detalles) {
        this.id = id;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.idUsuarioVendedor = idUsuarioVendedor;
        this.fechaVenta = fechaVenta;
        this.metodoPago = metodoPago;
        this.codigoValidacion = codigoValidacion;
        this.total = total;
        this.detalles = detalles;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getIdCliente() { return idCliente; }
    public void setIdCliente(Long idCliente) { this.idCliente = idCliente; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public Long getIdUsuarioVendedor() { return idUsuarioVendedor; }
    public void setIdUsuarioVendedor(Long idUsuarioVendedor) { this.idUsuarioVendedor = idUsuarioVendedor; }
    public LocalDateTime getFechaVenta() { return fechaVenta; }
    public void setFechaVenta(LocalDateTime fechaVenta) { this.fechaVenta = fechaVenta; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public String getCodigoValidacion() { return codigoValidacion; }
    public void setCodigoValidacion(String codigoValidacion) { this.codigoValidacion = codigoValidacion; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public List<DetalleVentaResponseDTO> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVentaResponseDTO> detalles) { this.detalles = detalles; }
}
