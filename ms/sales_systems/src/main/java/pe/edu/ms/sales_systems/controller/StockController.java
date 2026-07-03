package pe.edu.ms.sales_systems.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.ms.sales_systems.entity.Stock;
import pe.edu.ms.sales_systems.services.StockService;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@Tag(name = "Stock", description = "API para gestión de stock")
public class StockController {

    @Autowired
    private StockService stockService;

    @GetMapping
    @Operation(summary = "Obtener todo el stock")
    public ResponseEntity<List<Stock>> getAll() {
        return ResponseEntity.ok(stockService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener stock por ID")
    public ResponseEntity<Stock> getById(@PathVariable Long id) {
        return stockService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/producto/{productoId}")
    @Operation(summary = "Obtener stock por ID de producto")
    public ResponseEntity<Stock> getByProductoId(@PathVariable Long productoId) {
        Stock stock = stockService.findByProductoId(productoId);
        return stock != null ? ResponseEntity.ok(stock) : ResponseEntity.notFound().build();
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo stock")
    public ResponseEntity<Stock> create(@RequestBody Stock stock) {
        return ResponseEntity.ok(stockService.save(stock));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar stock por ID")
    public ResponseEntity<Stock> update(@PathVariable Long id, @RequestBody Stock stock) {
        if (!stockService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        stock.setId(id);
        return ResponseEntity.ok(stockService.save(stock));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar stock por ID")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!stockService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        stockService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}