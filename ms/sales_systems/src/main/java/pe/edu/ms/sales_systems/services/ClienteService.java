package pe.edu.ms.sales_systems.services;

import pe.edu.ms.sales_systems.entity.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteService {
    List<Cliente> findAll();
    Optional<Cliente> findById(Long id);
    Cliente save(Cliente cliente);
    void deleteById(Long id);
    Cliente findByDni(String dni);
}