package pe.edu.pe.ms_producto.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.pe.ms_producto.Entity.Categoria;
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
