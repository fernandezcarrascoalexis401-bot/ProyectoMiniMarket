// service/ArduinoScanService.java
package pe.edu.pe.venta_ms.service;

import org.springframework.stereotype.Service;
import pe.edu.pe.venta_ms.FeignClient.ProductoFeignClient;
import pe.edu.pe.venta_ms.FeignClient.StockFeignClient;
import pe.edu.pe.venta_ms.dto.ProductoDTO;
import pe.edu.pe.venta_ms.dto.ScanResultDTO;
import pe.edu.pe.venta_ms.dto.StockDTO;

@Service
public class ArduinoScanService {

    private final ProductoFeignClient productoFeignClient;
    private final StockFeignClient stockFeignClient;

    public ArduinoScanService(ProductoFeignClient productoFeignClient,
                              StockFeignClient stockFeignClient) {
        this.productoFeignClient = productoFeignClient;
        this.stockFeignClient = stockFeignClient;
    }

    public ScanResultDTO procesarScan(String codigoBarras) {
        try {
            ProductoDTO producto = productoFeignClient.buscarPorCodigoBarras(codigoBarras);
            StockDTO stock = stockFeignClient.obtenerStockPorProducto(producto.getId());
            int cantidad = stock != null ? stock.getCantidad() : 0;
            return new ScanResultDTO(codigoBarras, producto, cantidad, "OK");
        } catch (Exception e) {
            return new ScanResultDTO(codigoBarras, null, 0, "No encontrado");
        }
    }
}