package pe.edu.ms.sales_systems.services;

import pe.edu.ms.sales_systems.entity.Stock;

import java.util.List;
import java.util.Optional;

public interface StockService {
    List<Stock> findAll();
    Optional<Stock> findById(Long id);
    Stock save(Stock stock);
    void deleteById(Long id);
    Stock findByProductoId(Long productoId);
}