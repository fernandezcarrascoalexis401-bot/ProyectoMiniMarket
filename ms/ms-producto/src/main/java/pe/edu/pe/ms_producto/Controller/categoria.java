package pe.edu.pe.ms_producto.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.ms_producto.Dto.CategoriaRequestDTO;
import pe.edu.pe.ms_producto.Dto.CategoriaResponseDTO;
import pe.edu.pe.ms_producto.Service.CategoriaService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Micro servicio Categoria", description = "Api para la gestion de categorias")
public class categoria {

    private final CategoriaService categoriaService;

    public categoria(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/lista")
    @Operation(summary = "Lista todas las categorias")
    public ResponseEntity<List<CategoriaResponseDTO>> getAll() {
        return ResponseEntity.ok(categoriaService.listar());
    }

    @GetMapping("/id/{id}")
    @Operation(summary = "Busca categoria por id")
    public ResponseEntity<CategoriaResponseDTO> findById(@PathVariable Long id) {

        CategoriaResponseDTO categoria = categoriaService.buscarPorId(id);

        if (categoria == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(categoria);
    }

    @PostMapping
    @Operation(summary = "Crear categoria")
    public ResponseEntity<CategoriaResponseDTO> create(@RequestBody CategoriaRequestDTO request) {
        return ResponseEntity.ok(categoriaService.guardar(request));
    }

    @PutMapping("/edit/{id}")
    @Operation(summary = "Editar categoria")
    public ResponseEntity<CategoriaResponseDTO> update(
            @PathVariable Long id,
            @RequestBody CategoriaRequestDTO request) {

        CategoriaResponseDTO actualizada = categoriaService.actualizar(id, request);

        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoria")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        CategoriaResponseDTO categoria = categoriaService.buscarPorId(id);

        if (categoria == null) {
            return ResponseEntity.notFound().build();
        }

        categoriaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}