package pe.edu.ms.sales_systems.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.ms.sales_systems.Repository.DetalleVentaRepository;
import pe.edu.ms.sales_systems.entity.DetalleVenta;
import pe.edu.ms.sales_systems.entity.Stock;

import java.util.List;
import java.util.Optional;

@Service
public class DetalleVentaServiceImpl implements DetalleVentaService {

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Autowired
    private StockService stockService;

    @Override
    public List<DetalleVenta> findAll() {
        return detalleVentaRepository.findAll();
    }

    @Override
    public Optional<DetalleVenta> findById(Long id) {
        return detalleVentaRepository.findById(id);
    }

    @Override
    @Transactional
    public DetalleVenta save(DetalleVenta detalleVenta) {
        Stock stock = stockService.findByProductoId(detalleVenta.getProducto().getId());
        if (stock != null && stock.getCantidad() >= detalleVenta.getCantidad()) {
            stock.setCantidad(stock.getCantidad() - detalleVenta.getCantidad());
            stockService.save(stock);
        } else {
            throw new RuntimeException("Stock insuficiente para el producto");
        }
        return detalleVentaRepository.save(detalleVenta);
    }

    @Override
    public void deleteById(Long id) {
        detalleVentaRepository.deleteById(id);
    }

    @Override
    public List<DetalleVenta> findByVentaId(Long ventaId) {
        return detalleVentaRepository.findByVentaId(ventaId);
    }
}