package pe.edu.pe.ms_producto.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.ms_producto.Dto.ProductoRequestDTO;
import pe.edu.pe.ms_producto.Dto.ProductoResponseDTO;
import pe.edu.pe.ms_producto.Service.ProductoService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/productos")
@Tag(name = "Micro servicio Producto", description = "Api para la gestion de productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/lista")
    @Operation(summary = "Lista todos los productos")
    public ResponseEntity<List<ProductoResponseDTO>> getAll() {
        return ResponseEntity.ok(productoService.listar());
    }

    @GetMapping("/id/{id}")
    @Operation(summary = "Busca producto por id")
    public ResponseEntity<ProductoResponseDTO> findById(@PathVariable Long id) {

        ProductoResponseDTO producto = productoService.buscarPorId(id);

        if (producto == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(producto);
    }

    @PostMapping
    @Operation(summary = "Crear producto")
    public ResponseEntity<ProductoResponseDTO> create(@RequestBody ProductoRequestDTO request) {
        return ResponseEntity.ok(productoService.guardar(request));
    }

    @PutMapping("/edit/{id}")
    @Operation(summary = "Editar producto")
    public ResponseEntity<ProductoResponseDTO> update(
            @PathVariable Long id,
            @RequestBody ProductoRequestDTO request) {

        ProductoResponseDTO actualizado = productoService.actualizar(id, request);

        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        ProductoResponseDTO producto = productoService.buscarPorId(id);

        if (producto == null) {
            return ResponseEntity.notFound().build();
        }

        productoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/barras/{codigoBarras}")
    @Operation(summary = "Buscar producto por código de barras (Arduino)")
    public ResponseEntity<ProductoResponseDTO> findByCodigoBarras(@PathVariable String codigoBarras) {
        try {
            return ResponseEntity.ok(productoService.buscarPorCodigoBarras(codigoBarras));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar productos por nombre")
    public ResponseEntity<List<ProductoResponseDTO>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(productoService.buscarPorNombre(nombre));
    }

    @GetMapping("/activos")
    @Operation(summary = "Lista solo productos activos")
    public ResponseEntity<List<ProductoResponseDTO>> listarActivos() {
        return ResponseEntity.ok(productoService.listarActivos());
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Activar o desactivar un producto")
    public ResponseEntity<ProductoResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Boolean activo) {

        ProductoResponseDTO actualizado = productoService.cambiarEstado(id, activo);

        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(actualizado);
    }
}