package pe.edu.ms.sales_systems.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.ms.sales_systems.Repository.*;
import pe.edu.ms.sales_systems.entity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private  StockService stockService;



    @Override
    public List<Venta> findAll() {
        return ventaRepository.findAll();
    }

    @Override
    public Optional<Venta> findById(Long id) {
        return ventaRepository.findById(id);
    }


    @Override
    @Transactional
    public Venta save(Venta venta) {


        if (venta.getCliente() != null) {

            Cliente cli = venta.getCliente();

            if (cli.getId() != null) {
                Cliente clienteBD = clienteRepository.findById(cli.getId())
                        .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
                venta.setCliente(clienteBD);
            }
            else if (cli.getDni() != null && !cli.getDni().isEmpty()) {

                Cliente clienteBD = clienteRepository.findByDni(cli.getDni());

                    if (clienteBD != null) {
                        venta.setCliente(clienteBD);
                    } else {
                        Cliente nuevo = clienteRepository.save(cli);
                        venta.setCliente(nuevo);
                    }
            }
            else {
                throw new RuntimeException("Debe enviar DNI para registrar al cliente.");
            }
        } else {
            throw new RuntimeException("Debe enviar datos de cliente.");
        }


        if (venta.getUsuarioVendedor() != null && venta.getUsuarioVendedor().getId() != null) {
            Usuario usuario = usuarioRepository.findById(venta.getUsuarioVendedor().getId())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            venta.setUsuarioVendedor(usuario);
        }


        if (venta.getDetalles() != null && !venta.getDetalles().isEmpty()) {

            List<DetalleVenta> detallesLimpios = new ArrayList<>();

            for (DetalleVenta det : venta.getDetalles()) {

                if (det.getProducto() == null || det.getProducto().getId() == null) {
                    throw new RuntimeException("Producto no enviado en detalle");
                }

                Producto producto = productoRepository.findById(det.getProducto().getId())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

                det.setProducto(producto);

                // STOCK
                Stock stock = stockService.findByProductoId(producto.getId());
                if (stock == null)
                    throw new RuntimeException("El producto no tiene stock registrado");

                if (stock.getCantidad() < det.getCantidad())
                    throw new RuntimeException("Stock insuficiente para el producto: " + producto.getNombre());

                stock.setCantidad(stock.getCantidad() - det.getCantidad());
                stockService.save(stock);

                if (det.getId() != null && det.getId() == 0)
                    det.setId(null);

                det.setVenta(venta);
                detallesLimpios.add(det);
            }

            venta.setDetalles(detallesLimpios);
        } else {
            venta.setDetalles(new ArrayList<>());
        }

        return ventaRepository.save(venta);
    }


    @Override
    public void deleteById(Long id) {
        ventaRepository.deleteById(id);
    }


    @Override
    public List<Venta> findByClienteId(Long clienteId) {
        return ventaRepository.findByClienteId(clienteId);
    }

    @Override
    @Transactional
    public List<Venta> saveAll(List<Venta> ventas) {

        for (Venta venta : ventas) {


            if (venta.getCliente() != null && venta.getCliente().getId() != null) {
                Cliente cliente = clienteRepository.findById(venta.getCliente().getId())
                        .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

                venta.setCliente(cliente);
            }


            if (venta.getUsuarioVendedor() != null && venta.getUsuarioVendedor().getId() != null) {
                Usuario usuario = usuarioRepository.findById(venta.getUsuarioVendedor().getId())
                        .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

                venta.setUsuarioVendedor(usuario);
            }

            if (venta.getDetalles() != null) {

                for (DetalleVenta det : venta.getDetalles()) {

                    Producto producto = productoRepository.findById(det.getProducto().getId())
                            .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

                    det.setProducto(producto);
                    det.setVenta(venta);

                    if (det.getId() != null && det.getId() == 0) {
                        det.setId(null);
                    }
                }
            }
        }

        return ventaRepository.saveAll(ventas);
    }
}