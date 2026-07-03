package pe.edu.pe.venta_ms.FeignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pe.edu.pe.venta_ms.dto.ProductoDTO;

@FeignClient(
        name = "ms-producto",
        url = "http://ms-producto:8085",      // FIX: URL del contenedor Docker
        contextId = "productoFeignClient",
        path = "/producto/api/productos"
)
public interface ProductoFeignClient {

    @GetMapping("/barras/{codigoBarras}")
    ProductoDTO buscarPorCodigoBarras(@PathVariable("codigoBarras") String codigoBarras);

    @GetMapping("/id/{id}")
    ProductoDTO buscarPorId(@PathVariable("id") Long id);
}
