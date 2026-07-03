package pe.edu.pe.venta_ms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.pe.venta_ms.dto.ResumenVentaDTO;
import pe.edu.pe.venta_ms.entity.Venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {

    // Todas las ventas de un cliente
    List<Venta> findByIdCliente(Long idCliente);

    // Ventas por vendedor
    List<Venta> findByIdUsuarioVendedor(Long idUsuarioVendedor);

    // Ventas en un rango de fechas
    List<Venta> findByFechaVentaBetween(LocalDateTime inicio, LocalDateTime fin);

    // Ventas por método de pago
    List<Venta> findByMetodoPago(String metodoPago);

    // Cliente que más compró
    //instancia
    @Query("""
            SELECT new pe.edu.pe.venta_ms.dto.ResumenVentaDTO(
                v.idCliente,
                COUNT(v.id),
                SUM(v.total)
            )
            FROM Venta v
            GROUP BY v.idCliente
            ORDER BY COUNT(v.id) DESC
            """)
    List<ResumenVentaDTO> clienteQueComproMas();

    // Total de ingresos en un rango de fechas
    @Query("""
            SELECT SUM(v.total)
            FROM Venta v
            WHERE v.fechaVenta BETWEEN :inicio AND :fin
            """)
    BigDecimal totalIngresosPorFecha(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    // Ingresos totales por vendedor
    @Query("""
            SELECT SUM(v.total)
            FROM Venta v
            WHERE v.idUsuarioVendedor = :idVendedor
            """)
    BigDecimal totalIngresosPorVendedor(
            @Param("idVendedor") Long idVendedor
    );


    @Query("SELECT v.metodoPago, COUNT(v.id), SUM(v.total) FROM Venta v GROUP BY v.metodoPago")
    List<Object[]> ventasPorMetodoPago();

    @Query(value = """
            SELECT COALESCE(SUM(v.total), 0), COUNT(v.id)
            FROM venta_schema.venta v
            WHERE DATE(v.fecha_venta) = CURRENT_DATE
            """, nativeQuery = true)
    Object[] resumenHoy();
}