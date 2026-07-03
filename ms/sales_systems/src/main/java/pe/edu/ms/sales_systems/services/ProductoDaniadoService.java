package pe.edu.ms.sales_systems.services;

import pe.edu.ms.sales_systems.entity.ProductoDaniado;

import java.util.List;
import java.util.Optional;

public interface ProductoDaniadoService {
    List<ProductoDaniado> findAll();
    Optional<ProductoDaniado> findById(Long id);
    ProductoDaniado save(ProductoDaniado productoDaniado);
    void deleteById(Long id);
}