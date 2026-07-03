package pe.edu.ms.sales_systems.services;

import pe.edu.ms.sales_systems.entity.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoService {
    List<Producto> findAll();
    Optional<Producto> findById(Long id);
    Producto save(Producto producto);
    void deleteById(Long id);
    List<Producto> findByNombreContaining(String nombre);
    Producto findByCodigoBarras(String codigoBarras);
}