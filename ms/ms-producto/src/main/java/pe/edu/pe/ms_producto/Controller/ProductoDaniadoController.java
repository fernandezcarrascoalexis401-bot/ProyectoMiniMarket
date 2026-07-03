package pe.edu.pe.ms_producto.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.ms_producto.Dto.ProductoDaniadoRequest;
import pe.edu.pe.ms_producto.Dto.ProductoDaniadoResponse;
import pe.edu.pe.ms_producto.Dto.ProductoDaniadoResumenDTO;
import pe.edu.pe.ms_producto.Service.ProductoDaniadoService;

import java.time.LocalDateTime;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/producto-daniado")
@Tag(name = "Micro servicio Producto Dañado", description = "Api para la gestion de productos dañados")
public class ProductoDaniadoController {

    private final ProductoDaniadoService productoDaniadoService;

    public ProductoDaniadoController(ProductoDaniadoService productoDaniadoService) {
        this.productoDaniadoService = productoDaniadoService;
    }

    @GetMapping("/lista")
    @Operation(summary = "Lista todos los reportes de productos dañados")
    public ResponseEntity<List<ProductoDaniadoResponse>> getAll() {
        return ResponseEntity.ok(productoDaniadoService.listar());
    }

    @GetMapping("/id/{id}")
    @Operation(summary = "Busca un reporte por id")
    public ResponseEntity<ProductoDaniadoResponse> findById(@PathVariable Long id) {
        ProductoDaniadoResponse response = productoDaniadoService.buscarPorId(id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Reporta un producto dañado y descuenta del stock")
    public ResponseEntity<?> create(@RequestBody ProductoDaniadoRequest request) {
        try {
            return ResponseEntity.ok(productoDaniadoService.registrar(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un reporte de producto dañado")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ProductoDaniadoResponse response = productoDaniadoService.buscarPorId(id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        productoDaniadoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/producto/{idProducto}")
    @Operation(summary = "Lista reportes de un producto específico")
    public ResponseEntity<List<ProductoDaniadoResponse>> buscarPorProducto(@PathVariable Long idProducto) {
        return ResponseEntity.ok(productoDaniadoService.buscarPorProducto(idProducto));
    }

    @GetMapping("/usuario/{idUsuarioAdmin}")
    @Operation(summary = "Lista reportes hechos por un usuario específico")
    public ResponseEntity<List<ProductoDaniadoResponse>> buscarPorUsuario(@PathVariable Long idUsuarioAdmin) {
        return ResponseEntity.ok(productoDaniadoService.buscarPorUsuarioAdmin(idUsuarioAdmin));
    }

    @GetMapping("/reporte/fecha")
    @Operation(summary = "Lista reportes dentro de un rango de fechas (para reportes del admin)")
    public ResponseEntity<List<ProductoDaniadoResponse>> buscarPorRangoFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(productoDaniadoService.buscarPorRangoFecha(inicio, fin));
    }

    @GetMapping("/resumen")
    @Operation(summary = "Resumen agregado de productos dañados por producto (dashboard del admin)")
    public ResponseEntity<List<ProductoDaniadoResumenDTO>> resumenPorProducto() {
        return ResponseEntity.ok(productoDaniadoService.resumenPorProducto());
    }
}