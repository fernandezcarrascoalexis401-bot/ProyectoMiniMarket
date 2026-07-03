package pe.edu.ms.sales_systems.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.ms.sales_systems.Repository.ProductoRepository;
import pe.edu.ms.sales_systems.entity.Producto;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    @Override
    public Optional<Producto> findById(Long id) {
        return productoRepository.findById(id);
    }

    @Override
    public Producto save(Producto producto) {
        if (producto.getCodigoBarras() == null || producto.getCodigoBarras().isEmpty()) {
            String codigo = generarCodigoBarrasAleatorio();
            producto.setCodigoBarras(codigo);
        }

        return productoRepository.save(producto);
    }

    @Override
    public void deleteById(Long id) {
        productoRepository.deleteById(id);
    }

    @Override
    public List<Producto> findByNombreContaining(String nombre) {
        return productoRepository.findByNombreContaining(nombre);
    }

    @Override
    public Producto findByCodigoBarras(String codigoBarras) {
        return productoRepository.findByCodigoBarras(codigoBarras);
    }
    private String generarCodigoBarrasAleatorio() {
        int numero = ThreadLocalRandom.current().nextInt(100_000_000, 1_000_000_000);
        return String.valueOf(numero);
    }
}