package pe.edu.pe.venta_ms.FeignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.venta_ms.dto.StockDTO;

@FeignClient(
        name = "ms-producto",
        url = "http://ms-producto:8085",
        contextId = "stockFeignClient",
        path = "/producto/api/stock"
)
public interface StockFeignClient {

    @GetMapping("/producto/{idProducto}")
    StockDTO obtenerStockPorProducto(@PathVariable("idProducto") Long idProducto);

    // Descuenta N unidades del stock del producto
    @PutMapping("/descontar/{idProducto}")
    StockDTO descontarStock(
            @PathVariable("idProducto") Long idProducto,
            @RequestParam("cantidad") int cantidad);

    // Devuelve N unidades al stock (por cancelación o corrección)
    @PutMapping("/devolver/{idProducto}")
    StockDTO devolverStock(
            @PathVariable("idProducto") Long idProducto,
            @RequestParam("cantidad") int cantidad);
}