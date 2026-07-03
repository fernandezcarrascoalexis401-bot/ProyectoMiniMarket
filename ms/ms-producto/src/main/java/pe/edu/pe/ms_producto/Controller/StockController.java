package pe.edu.pe.ms_producto.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.ms_producto.Dto.StockRequestDTO;
import pe.edu.pe.ms_producto.Dto.StockResponseDTO;
import pe.edu.pe.ms_producto.Service.StockService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/stock")
@Tag(name = "Stock", description = "API para gestión de stock de productos")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping
    @Operation(summary = "Crea o actualiza el stock de un producto")
    public ResponseEntity<StockResponseDTO> guardar(@RequestBody StockRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockService.guardar(request));
    }

    @GetMapping("/lista")
    @Operation(summary = "Lista todo el stock")
    public ResponseEntity<List<StockResponseDTO>> listar() {
        return ResponseEntity.ok(stockService.listar());
    }

    @GetMapping("/id/{id}")
    @Operation(summary = "Busca stock por su id")
    public ResponseEntity<StockResponseDTO> buscarPorId(@PathVariable Long id) {
        StockResponseDTO response = stockService.buscarPorId(id);
        return response != null ? ResponseEntity.ok(response) : ResponseEntity.notFound().build();
    }

    @GetMapping("/producto/{idProducto}")
    @Operation(summary = "Busca stock por id de producto")
    public ResponseEntity<StockResponseDTO> buscarPorProducto(@PathVariable Long idProducto) {
        StockResponseDTO response = stockService.buscarPorProducto(idProducto);
        return response != null ? ResponseEntity.ok(response) : ResponseEntity.notFound().build();
    }

    @PutMapping("/edit/{id}")
    @Operation(summary = "Edita el stock por su id (uso administrativo)")
    public ResponseEntity<StockResponseDTO> editar(
            @PathVariable Long id,
            @RequestBody StockRequestDTO request) {

        StockResponseDTO existente = stockService.buscarPorId(id);
        if (existente == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(stockService.guardar(request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un registro de stock")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        stockService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/bajo/{umbral}")
    @Operation(summary = "Lista productos con stock menor o igual al umbral")
    public ResponseEntity<List<StockResponseDTO>> stockBajo(@PathVariable Integer umbral) {
        return ResponseEntity.ok(stockService.stockBajo(umbral));
    }

    // ── Endpoints consumidos por ms-venta vía Feign ──────────────────────────

    @PutMapping("/descontar/{idProducto}")
    @Operation(summary = "Descuenta N unidades del stock (llamado por ms-venta)")
    public ResponseEntity<?> descontar(
            @PathVariable Long idProducto,
            @RequestParam int cantidad) {

        StockResponseDTO stock = stockService.buscarPorProducto(idProducto);

        if (stock == null) {
            return ResponseEntity.notFound().build();
        }
        if (stock.getCantidad() < cantidad) {
            return ResponseEntity.badRequest()
                    .body("Stock insuficiente. Disponible: " + stock.getCantidad()
                            + ", solicitado: " + cantidad);
        }

        StockRequestDTO request = new StockRequestDTO(
                idProducto,
                stock.getCantidad() - cantidad
        );
        return ResponseEntity.ok(stockService.guardar(request));
    }

    @PutMapping("/devolver/{idProducto}")
    @Operation(summary = "Devuelve N unidades al stock (por cancelación de detalle)")
    public ResponseEntity<?> devolver(
            @PathVariable Long idProducto,
            @RequestParam int cantidad) {

        StockResponseDTO stock = stockService.buscarPorProducto(idProducto);

        if (stock == null) {
            return ResponseEntity.notFound().build();
        }

        StockRequestDTO request = new StockRequestDTO(
                idProducto,
                stock.getCantidad() + cantidad
        );
        return ResponseEntity.ok(stockService.guardar(request));
    }
}