package pe.edu.pe.venta_ms.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Entity
@Table(name = "venta", schema = "venta_schema")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_cliente")
    private Long idCliente;

    @Column(name = "id_usuario_vendedor", nullable = false)
    private Long idUsuarioVendedor;

    @Column(name = "fecha_venta", updatable = false)
    private LocalDateTime fechaVenta;

    @Column(name = "metodo_pago", length = 32, nullable = false)
    private String metodoPago;

    @Column(name = "codigo_validacion", length = 64)
    private String codigoValidacion;

    @Column(name = "total", nullable = false)
    private BigDecimal total;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DetalleVenta> detalles;

    @PrePersist
    public void prePersist() {
        this.fechaVenta = LocalDateTime.now();
    }

    public Venta() {
    }

    public Venta(Long id, Long idCliente, Long idUsuarioVendedor, LocalDateTime fechaVenta, String metodoPago, String codigoValidacion, BigDecimal total, List<DetalleVenta> detalles) {
        this.id = id;
        this.idCliente = idCliente;
        this.idUsuarioVendedor = idUsuarioVendedor;
        this.fechaVenta = fechaVenta;
        this.metodoPago = metodoPago;
        this.codigoValidacion = codigoValidacion;
        this.total = total;
        this.detalles = detalles;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public Long getIdUsuarioVendedor() {
        return idUsuarioVendedor;
    }

    public void setIdUsuarioVendedor(Long idUsuarioVendedor) {
        this.idUsuarioVendedor = idUsuarioVendedor;
    }

    public LocalDateTime getFechaVenta() {
        return fechaVenta;
    }

    public void setFechaVenta(LocalDateTime fechaVenta) {
        this.fechaVenta = fechaVenta;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getCodigoValidacion() {
        return codigoValidacion;
    }

    public void setCodigoValidacion(String codigoValidacion) {
        this.codigoValidacion = codigoValidacion;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<DetalleVenta> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleVenta> detalles) {
        this.detalles = detalles;
    }
}
