package pe.edu.pe.venta_ms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.pe.venta_ms.entity.DetalleVenta;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    // Todos los detalles de una venta
    List<DetalleVenta> findByVentaId(Long idVenta);

    // Detalles por producto (para historial)
    List<DetalleVenta> findByIdProducto(Long idProducto);


    @Query("SELECT d.idProducto, SUM(d.cantidad), SUM(d.cantidad * d.precioUnitario) " +
            "FROM DetalleVenta d GROUP BY d.idProducto ORDER BY SUM(d.cantidad) DESC")
    List<Object[]> productoMasVendido();

    // Ganancia total: se calcula en ServiceImpl consultando precioCompra de producto-ms
    // Aquí traemos los datos base para el cálculo
    @Query("SELECT d.idProducto, SUM(d.cantidad), SUM(d.precioUnitario * d.cantidad) " +
            "FROM DetalleVenta d " +
            "WHERE d.venta.id = :idVenta " +
            "GROUP BY d.idProducto")
    List<Object[]> resumenPorVenta(Long idVenta);

    // Total vendido por producto en rango de ventas
    @Query("SELECT d.idProducto, SUM(d.cantidad) " +
            "FROM DetalleVenta d " +
            "WHERE d.venta.fechaVenta BETWEEN :inicio AND :fin " +
            "GROUP BY d.idProducto")
    List<Object[]> cantidadVendidaPorProductoEnFecha(
            java.time.LocalDateTime inicio,
            java.time.LocalDateTime fin);
}
