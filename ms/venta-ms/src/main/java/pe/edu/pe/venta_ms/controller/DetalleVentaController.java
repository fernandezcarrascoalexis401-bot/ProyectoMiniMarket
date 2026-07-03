package pe.edu.pe.venta_ms.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.venta_ms.dto.DetalleVentaRequestDTO;
import pe.edu.pe.venta_ms.dto.DetalleVentaResponseDTO;
import pe.edu.pe.venta_ms.service.DetalleVentaService;

import java.util.List;

@RestController
@RequestMapping("/api/detalles-venta")
public class DetalleVentaController {

    private final DetalleVentaService detalleVentaService;

    public DetalleVentaController(DetalleVentaService detalleVentaService) {
        this.detalleVentaService = detalleVentaService;
    }

    @PostMapping("/venta/{idVenta}")
    public ResponseEntity<DetalleVentaResponseDTO> crear(
            @PathVariable Long idVenta,
            @RequestBody DetalleVentaRequestDTO request) {
        DetalleVentaResponseDTO response = detalleVentaService.crear(idVenta, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetalleVentaResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(detalleVentaService.obtenerPorId(id));
    }

    @GetMapping("/venta/{idVenta}")
    public ResponseEntity<List<DetalleVentaResponseDTO>> obtenerPorVenta(
            @PathVariable Long idVenta) {
        return ResponseEntity.ok(detalleVentaService.obtenerPorVenta(idVenta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DetalleVentaResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody DetalleVentaRequestDTO request) {
        return ResponseEntity.ok(detalleVentaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        detalleVentaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reporte/producto-mas-vendido")
    public ResponseEntity<List<Object[]>> productoMasVendido() {
        return ResponseEntity.ok(detalleVentaService.productoMasVendido());
    }
}