package pe.edu.pe.ms_cliente.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pe.ms_cliente.entity.Cliente;
import pe.edu.pe.ms_cliente.service.ClienteService;

import javax.swing.text.html.HTML;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Micro servicio Cliente", description = "Api para la gestion de los Clientes")
public class ClienteController {
    private final ClienteService clienteService;
    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }
     @GetMapping("/lista")
    @Operation(summary = "Lista de todos los clientes")
    public ResponseEntity<List<Cliente>> getAll(){
         return ResponseEntity.ok(clienteService.findAll());
     }

     @GetMapping("/id/{id}")
    @Operation(summary = "Busca a los clientes mediante su id")
    public ResponseEntity<Cliente> findById(@PathVariable Long id){
    return clienteService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/dni/{dni}")
    @Operation(summary = "Busca a los clientes mediante su dni")
    public ResponseEntity<Cliente> findByDni(@PathVariable String dni) {
        return ResponseEntity.ok(clienteService.findByDni(dni));
    }

    @PostMapping
    @Operation(summary = "Crea los clientes")
    public ResponseEntity<Cliente> create(@RequestBody Cliente cliente){
    return  ResponseEntity.ok(clienteService.save(cliente));
    }

    @PutMapping("edit/{id}")
    @Operation(summary = "Edita a los clientes")
    public ResponseEntity<Cliente> update(@PathVariable Long id, @RequestBody Cliente cliente){
        if (!clienteService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        cliente.setId(id);
        return ResponseEntity.ok(clienteService.save(cliente));

    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina a los clientes")
    public ResponseEntity<Cliente> delete(@PathVariable Long id){
        if (!clienteService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        clienteService.deleteById(id);
        return ResponseEntity.noContent().build();

    }
}
