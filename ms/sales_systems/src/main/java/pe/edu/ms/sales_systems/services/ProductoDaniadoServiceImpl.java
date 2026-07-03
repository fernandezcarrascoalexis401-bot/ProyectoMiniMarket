package pe.edu.ms.sales_systems.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.ms.sales_systems.Repository.ProductoDaniadoRepository;
import pe.edu.ms.sales_systems.entity.ProductoDaniado;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoDaniadoServiceImpl implements ProductoDaniadoService {

    @Autowired
    private ProductoDaniadoRepository productoDaniadoRepository;

    @Override
    public List<ProductoDaniado> findAll() {
        return productoDaniadoRepository.findAll();
    }

    @Override
    public Optional<ProductoDaniado> findById(Long id) {
        return productoDaniadoRepository.findById(id);
    }

    @Override
    public ProductoDaniado save(ProductoDaniado productoDaniado) {
        return productoDaniadoRepository.save(productoDaniado);
    }

    @Override
    public void deleteById(Long id) {
        productoDaniadoRepository.deleteById(id);
    }
}