package pe.edu.pe.ms_cliente.service;

import pe.edu.pe.ms_cliente.entity.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteService {
List<Cliente>findAll();
Optional<Cliente> findById(Long id);
Cliente  save(Cliente cliente);
void  deleteById(Long id);
Cliente findByDni(String dni);
}
