package pe.edu.pe.ms_producto.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.pe.ms_producto.Entity.ProductoDaniado;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductoDaniadoRepository extends JpaRepository<ProductoDaniado, Long> {

    List<ProductoDaniado> findByProductoId(Long idProducto);

    List<ProductoDaniado> findByIdUsuarioAdmin(Long idUsuarioAdmin);

    List<ProductoDaniado> findByFechaReporteBetween(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);

    @Query("SELECT p.producto.id, p.producto.nombre, COUNT(p), SUM(p.cantidad), MAX(p.fechaReporte) " +
            "FROM ProductoDaniado p " +
            "GROUP BY p.producto.id, p.producto.nombre " +
            "ORDER BY SUM(p.cantidad) DESC")
    List<Object[]> resumenPorProducto();
}