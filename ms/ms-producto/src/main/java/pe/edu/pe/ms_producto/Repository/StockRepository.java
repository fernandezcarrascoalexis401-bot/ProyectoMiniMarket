package pe.edu.pe.ms_producto.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.pe.ms_producto.Entity.Stock;

import java.util.List;
import java.util.Optional;

@Repository

public interface StockRepository extends JpaRepository<Stock, Long> {
    Optional<Stock> findByProductoId(Long idProducto);
    @Query("SELECT s FROM Stock s WHERE s.cantidad <= :umbral")
    List<Stock> findStockBajo(@Param("umbral") Integer umbral);
}
