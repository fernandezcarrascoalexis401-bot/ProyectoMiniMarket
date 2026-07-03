package pe.edu.ms.sales_systems.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.ms.sales_systems.entity.Stock;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    Stock findByProductoId(Long productoId);
}