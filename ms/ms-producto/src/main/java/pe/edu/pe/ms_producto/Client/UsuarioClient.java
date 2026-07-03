// pe.edu.pe.ms_producto.Client.UsuarioClient
package pe.edu.pe.ms_producto.Client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pe.edu.pe.ms_producto.Dto.UsuarioAdminDTO;

// "name" = spring.application.name del microservicio destino (registrado en Eureka)
// "path" = context-path + ruta del controller en ms-auth
@FeignClient(
        name = "ms-auth",
        url = "http://ms-auth:3030",          // FIX: URL del contenedor Docker
        path = "/ms-auth/usuarios"
)
public interface UsuarioClient {

    @GetMapping("/{id}")
    UsuarioAdminDTO findById(@PathVariable("id") Long id);
}