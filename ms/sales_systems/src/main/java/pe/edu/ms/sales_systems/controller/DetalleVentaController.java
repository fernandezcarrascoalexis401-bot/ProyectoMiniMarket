package pe.edu.ms.sales_systems.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.ms.sales_systems.entity.DetalleVenta;
import pe.edu.ms.sales_systems.services.DetalleVentaService;

import java.util.List;

@RestController
@RequestMapping("/api/detalles-venta")
@Tag(name = "DetalleVenta", description = "API para gestión de detalles de venta")
public class DetalleVentaController {

    @Autowired
    private DetalleVentaService detalleVentaService;

    @GetMapping
    @Operation(summary = "Obtener todos los detalles de venta")
    public ResponseEntity<List<DetalleVenta>> getAll() {
        return ResponseEntity.ok(detalleVentaService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de venta por ID")
    public ResponseEntity<DetalleVenta> getById(@PathVariable Long id) {
        return detalleVentaService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/venta/{ventaId}")
    @Operation(summary = "Obtener detalles de venta por ID de venta")
    public ResponseEntity<List<DetalleVenta>> getByVentaId(@PathVariable Long ventaId) {
        return ResponseEntity.ok(detalleVentaService.findByVentaId(ventaId));
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo detalle de venta")
    public ResponseEntity<DetalleVenta> create(@RequestBody DetalleVenta detalleVenta) {
        return ResponseEntity.ok(detalleVentaService.save(detalleVenta));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar detalle de venta por ID")
    public ResponseEntity<DetalleVenta> update(@PathVariable Long id, @RequestBody DetalleVenta detalleVenta) {
        if (!detalleVentaService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        detalleVenta.setId(id);
        return ResponseEntity.ok(detalleVentaService.save(detalleVenta));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar detalle de venta por ID")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!detalleVentaService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        detalleVentaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}