package pe.edu.ms.sales_systems.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.ms.sales_systems.entity.Venta;
import pe.edu.ms.sales_systems.services.VentaService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Venta", description = "API para gestión de ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    // 📌 LISTAR TODAS LAS VENTAS
    @GetMapping
    @Operation(summary = "Obtener todas las ventas")
    public ResponseEntity<List<Venta>> getAll() {
        return ResponseEntity.ok(ventaService.findAll());
    }

    // 📌 OBTENER VENTA POR ID
    @GetMapping("/{id}")
    @Operation(summary = "Obtener venta por ID")
    public ResponseEntity<Venta> getById(@PathVariable Long id) {

        Optional<Venta> venta = ventaService.findById(id);

        return venta.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 📌 VENTAS POR CLIENTE
    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Obtener ventas por ID de cliente")
    public ResponseEntity<List<Venta>> getByClienteId(@PathVariable Long clienteId) {
        return ResponseEntity.ok(ventaService.findByClienteId(clienteId));
    }

    // 📌 CREAR VENTA (CORREGIDO)
    @PostMapping
    @Operation(summary = "Crear una nueva venta con detalles")
    public ResponseEntity<Venta> create(@RequestBody Venta venta) {

        Venta nuevaVenta = ventaService.save(venta);

        return ResponseEntity.ok(nuevaVenta);
    }

    // 📌 ACTUALIZAR VENTA
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar venta por ID")
    public ResponseEntity<Venta> update(@PathVariable Long id, @RequestBody Venta venta) {

        Optional<Venta> existing = ventaService.findById(id);

        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        venta.setId(id);

        return ResponseEntity.ok(ventaService.save(venta));
    }

    // 📌 ELIMINAR VENTA
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar venta por ID")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        Optional<Venta> venta = ventaService.findById(id);

        if (venta.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ventaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // 📌 CREAR EN LOTE
    @PostMapping("/lote")
    @Operation(summary = "Crear ventas en lote")
    public ResponseEntity<List<Venta>> crearVentasEnLote(@RequestBody List<Venta> ventas) {

        List<Venta> guardadas = ventaService.saveAll(ventas);

        return ResponseEntity.ok(guardadas);
    }
}