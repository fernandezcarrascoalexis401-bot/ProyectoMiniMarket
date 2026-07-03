package pe.edu.pe.venta_ms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.venta_ms.dto.*;
import pe.edu.pe.venta_ms.FeignClient.ProductoFeignClient;
import pe.edu.pe.venta_ms.FeignClient.StockFeignClient;
import pe.edu.pe.venta_ms.service.DetalleVentaService;

@RestController
@RequestMapping("/api/arduino")
@Tag(name = "Arduino Integration", description = "Endpoints para el lector de barras Arduino")
public class ArduinoController {

    private final ProductoFeignClient productoFeignClient;
    private final StockFeignClient stockFeignClient;
    private final DetalleVentaService detalleVentaService;

    public ArduinoController(ProductoFeignClient productoFeignClient,
                             StockFeignClient stockFeignClient,
                             DetalleVentaService detalleVentaService) {
        this.productoFeignClient = productoFeignClient;
        this.stockFeignClient = stockFeignClient;
        this.detalleVentaService = detalleVentaService;
    }
    @GetMapping("/scan/{codigoBarras}")
    @Operation(summary = "Escanear código de barras con Arduino")
    public ResponseEntity<ScanResultDTO> scan(@PathVariable String codigoBarras) {
        try {
            ProductoDTO producto = productoFeignClient.buscarPorCodigoBarras(codigoBarras);

            if (!Boolean.TRUE.equals(producto.getActivo())) {
                return ResponseEntity.ok(new ScanResultDTO(
                        codigoBarras, producto, 0, "Producto inactivo"));
            }

            StockDTO stock = stockFeignClient.obtenerStockPorProducto(producto.getId());
            int cantidad = stock != null ? stock.getCantidad() : 0;

            return ResponseEntity.ok(new ScanResultDTO(
                    codigoBarras, producto, cantidad,
                    cantidad > 0 ? "Producto disponible" : "Sin stock"));

        } catch (Exception e) {
            return ResponseEntity.ok(new ScanResultDTO(
                    codigoBarras, null, 0, "Producto no encontrado"));
        }
    }
    @PostMapping("/scan-y-agregar")
    @Operation(summary = "Escanear y agregar automáticamente al detalle de venta")
    public ResponseEntity<DetalleVentaResponseDTO> scanYAgregar(
            @RequestParam String codigoBarras,
            @RequestParam Long idVenta,
            @RequestParam(defaultValue = "1") Integer cantidad) {
        try {
            ProductoDTO producto = productoFeignClient.buscarPorCodigoBarras(codigoBarras);

            DetalleVentaRequestDTO request = new DetalleVentaRequestDTO(
                    producto.getId(),
                    cantidad,
                    producto.getPrecioVenta()   // usa el precio de venta automáticamente
            );

            DetalleVentaResponseDTO detalle = detalleVentaService.crear(idVenta, request);
            return ResponseEntity.ok(detalle);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
