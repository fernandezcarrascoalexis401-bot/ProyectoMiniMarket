package pe.edu.ms.sales_systems.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.ms.sales_systems.entity.ProductoDaniado;
import pe.edu.ms.sales_systems.services.ProductoDaniadoService;

import java.util.List;

@RestController
@RequestMapping("/api/productos-daniados")
@Tag(name = "ProductoDaniado", description = "API para gestión de productos dañados")
public class ProductoDaniadoController {

    @Autowired
    private ProductoDaniadoService productoDaniadoService;

    @GetMapping
    @Operation(summary = "Obtener todos los productos dañados")
    public ResponseEntity<List<ProductoDaniado>> getAll() {
        return ResponseEntity.ok(productoDaniadoService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto dañado por ID")
    public ResponseEntity<ProductoDaniado> getById(@PathVariable Long id) {
        return productoDaniadoService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo producto dañado")
    public ResponseEntity<ProductoDaniado> create(@RequestBody ProductoDaniado productoDaniado) {
        return ResponseEntity.ok(productoDaniadoService.save(productoDaniado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto dañado por ID")
    public ResponseEntity<ProductoDaniado> update(@PathVariable Long id, @RequestBody ProductoDaniado productoDaniado) {
        if (!productoDaniadoService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        productoDaniado.setId(id);
        return ResponseEntity.ok(productoDaniadoService.save(productoDaniado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto dañado por ID")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!productoDaniadoService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        productoDaniadoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}