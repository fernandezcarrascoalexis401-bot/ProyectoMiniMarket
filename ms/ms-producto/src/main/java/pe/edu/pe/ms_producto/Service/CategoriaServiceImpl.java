package pe.edu.pe.ms_producto.Service;

import org.springframework.stereotype.Service;
import pe.edu.pe.ms_producto.Dto.CategoriaRequestDTO;
import pe.edu.pe.ms_producto.Dto.CategoriaResponseDTO;
import pe.edu.pe.ms_producto.Entity.Categoria;
import pe.edu.pe.ms_producto.Repository.CategoriaRepository;

import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaServiceImpl(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Override
    public CategoriaResponseDTO guardar(CategoriaRequestDTO request) {
        Categoria categoria = new Categoria();
        categoria.setNombre(request.getNombre());

        Categoria guardada = repository.save(categoria);
        return mapToResponse(guardada);
    }

    @Override
    public List<CategoriaResponseDTO> listar() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public CategoriaResponseDTO buscarPorId(Long id) {
        return repository.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    @Override
    public CategoriaResponseDTO actualizar(Long id, CategoriaRequestDTO request) {
        Categoria categoria = repository.findById(id).orElse(null);
        if (categoria == null) {
            return null;
        }
        categoria.setNombre(request.getNombre());
        Categoria actualizada = repository.save(categoria);
        return mapToResponse(actualizada);
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    private CategoriaResponseDTO mapToResponse(Categoria categoria) {
        return new CategoriaResponseDTO(categoria.getId(), categoria.getNombre());
    }
}