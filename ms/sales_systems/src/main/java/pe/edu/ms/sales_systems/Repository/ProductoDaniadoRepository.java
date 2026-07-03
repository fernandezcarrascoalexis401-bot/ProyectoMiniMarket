package pe.edu.ms.sales_systems.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.ms.sales_systems.entity.ProductoDaniado;

@Repository
public interface ProductoDaniadoRepository extends JpaRepository<ProductoDaniado, Long> {
}