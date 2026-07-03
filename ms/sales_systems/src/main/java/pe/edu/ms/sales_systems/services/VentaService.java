package pe.edu.ms.sales_systems.services;

import pe.edu.ms.sales_systems.entity.Venta;

import java.util.List;
import java.util.Optional;

public interface VentaService {
    List<Venta> findAll();
    Optional<Venta> findById(Long id);
    Venta save(Venta venta);
    void deleteById(Long id);
    List<Venta> findByClienteId(Long clienteId);
    List<Venta> saveAll(List<Venta> ventas);
}