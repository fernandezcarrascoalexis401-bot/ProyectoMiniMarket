package pe.edu.pe.venta_ms.dto;

import java.math.BigDecimal;
import java.util.List;

public class VentaRequestDTO {

    // Si llega null → se crea un cliente nuevo con los datos de clienteNuevo
    private Long idCliente;
    private ClienteDTO clienteNuevo;

    private Long idUsuarioVendedor;
    private String metodoPago;
    private String codigoValidacion;
    private BigDecimal total;

    private List<DetalleVentaRequestDTO> detalles;

    public VentaRequestDTO() {}

    public VentaRequestDTO(Long idCliente, ClienteDTO clienteNuevo,
                           Long idUsuarioVendedor, String metodoPago,
                           String codigoValidacion, BigDecimal total,
                           List<DetalleVentaRequestDTO> detalles) {
        this.idCliente = idCliente;
        this.clienteNuevo = clienteNuevo;
        this.idUsuarioVendedor = idUsuarioVendedor;
        this.metodoPago = metodoPago;
        this.codigoValidacion = codigoValidacion;
        this.total = total;
        this.detalles = detalles;
    }

    public Long getIdCliente() { return idCliente; }
    public void setIdCliente(Long idCliente) { this.idCliente = idCliente; }
    public ClienteDTO getClienteNuevo() { return clienteNuevo; }
    public void setClienteNuevo(ClienteDTO clienteNuevo) { this.clienteNuevo = clienteNuevo; }
    public Long getIdUsuarioVendedor() { return idUsuarioVendedor; }
    public void setIdUsuarioVendedor(Long idUsuarioVendedor) { this.idUsuarioVendedor = idUsuarioVendedor; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public String getCodigoValidacion() { return codigoValidacion; }
    public void setCodigoValidacion(String codigoValidacion) { this.codigoValidacion = codigoValidacion; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public List<DetalleVentaRequestDTO> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVentaRequestDTO> detalles) { this.detalles = detalles; }
}