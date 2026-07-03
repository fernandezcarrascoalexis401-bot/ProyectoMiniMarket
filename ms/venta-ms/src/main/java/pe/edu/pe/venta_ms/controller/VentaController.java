package pe.edu.pe.venta_ms.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.venta_ms.FeignClient.ClienteFeignClient;
import pe.edu.pe.venta_ms.dto.*;
import pe.edu.pe.venta_ms.service.VentaService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService ventaService;
    private final ClienteFeignClient clienteFeignClient;

    public VentaController(VentaService ventaService, ClienteFeignClient clienteFeignClient) {
        this.ventaService = ventaService;
        this.clienteFeignClient = clienteFeignClient;
    }

    @PostMapping
    public ResponseEntity<VentaResponseDTO> crear(@RequestBody VentaRequestDTO request) {
        VentaResponseDTO response = ventaService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ventaService.obtenerPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<VentaResponseDTO>> obtenerTodas() {
        return ResponseEntity.ok(ventaService.obtenerTodas());
    }

    @PutMapping("/{id}")
    public ResponseEntity<VentaResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody VentaRequestDTO request) {
        return ResponseEntity.ok(ventaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ventaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<VentaResponseDTO>> obtenerPorCliente(
            @PathVariable Long idCliente) {
        return ResponseEntity.ok(ventaService.obtenerPorCliente(idCliente));
    }

    @GetMapping("/vendedor/{idVendedor}")
    public ResponseEntity<List<VentaResponseDTO>> obtenerPorVendedor(
            @PathVariable Long idVendedor) {
        return ResponseEntity.ok(ventaService.obtenerPorVendedor(idVendedor));
    }

    @GetMapping("/fecha")
    public ResponseEntity<List<VentaResponseDTO>> obtenerPorFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(ventaService.obtenerPorFecha(inicio, fin));
    }

    // ─── Reportes ─────────────────────────────────────────────────────────────

    @GetMapping("/reporte/cliente-mas-compras")
    public ResponseEntity<List<ResumenVentaDTO>> clienteQueComproMas() {
        return ResponseEntity.ok(ventaService.clienteQueComproMas());
    }

    @GetMapping("/reporte/ingresos-por-fecha")
    public ResponseEntity<BigDecimal> ingresosPorFecha(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate inicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fin) {

        LocalDateTime inicioDateTime = inicio.atStartOfDay();
        LocalDateTime finDateTime = fin.plusDays(1).atStartOfDay();

        return ResponseEntity.ok(ventaService.totalIngresosPorFecha(inicioDateTime, finDateTime));
    }

    @GetMapping("/reporte/ingresos-vendedor/{idVendedor}")
    public ResponseEntity<BigDecimal> ingresosPorVendedor(@PathVariable Long idVendedor) {
        return ResponseEntity.ok(ventaService.totalIngresosPorVendedor(idVendedor));
    }
    @GetMapping("/reporte/ventas-por-metodo-pago")
    public ResponseEntity<List<Object[]>> obtenerVentasPorMetodoPago() {
        return ResponseEntity.ok(ventaService.obtenerVentasPorMetodoPago());
    }
    @GetMapping("/reporte/hoy")
    public ResponseEntity<ResumenDiaDTO> resumenHoy() {
        Object[] resultado = ventaService.resumenHoy();
        BigDecimal total = BigDecimal.ZERO;
        Long cantidad = 0L;
        // resultado puede ser null o tener valores null si no hay ventas hoy
        if (resultado != null && resultado.length >= 2) {
            total    = resultado[0] != null ? new BigDecimal(resultado[0].toString()) : BigDecimal.ZERO;
            cantidad = resultado[1] != null ? ((Number) resultado[1]).longValue()     : 0L;
        }
        String fecha = LocalDate.now().toString();
        return ResponseEntity.ok(new ResumenDiaDTO(total, cantidad, fecha));
    }

    // VentaController.java — agrega en la sección de utilidades
    @GetMapping("/cliente/dni/{dni}")
    @Operation(summary = "Buscar cliente por DNI para agregar a la venta")
    public ResponseEntity<ClienteDTO> buscarClientePorDni(@PathVariable String dni) {
        try {
            ClienteDTO cliente = clienteFeignClient.obtenerPorDni(dni);
            if (cliente == null) return ResponseEntity.notFound().build();
            return ResponseEntity.ok(cliente);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}