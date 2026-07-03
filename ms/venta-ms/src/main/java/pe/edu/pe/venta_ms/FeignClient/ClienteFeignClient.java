package pe.edu.pe.venta_ms.FeignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.venta_ms.dto.ClienteDTO;

@FeignClient(
        name = "ms-cliente",
        url = "http://ms-cliente:8084",       // FIX: URL del contenedor Docker
        contextId = "clienteFeignClient",
        path = "/cliente/api/clientes"
)
public interface ClienteFeignClient {

    @GetMapping("/id/{id}")
    ClienteDTO obtenerPorId(@PathVariable("id") Long id);

    @PostMapping
    ClienteDTO crear(@RequestBody ClienteDTO clienteDTO);

    @GetMapping("/dni/{dni}")
    ClienteDTO obtenerPorDni(@PathVariable("dni") String dni);
}
