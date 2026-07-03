package pe.edu.ms.sales_systems.services;

import pe.edu.ms.sales_systems.entity.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    List<Usuario> findAll();
    Optional<Usuario> findById(Long id);
    Usuario save(Usuario usuario);
    void deleteById(Long id);
    Usuario findByUsername(String username);
}