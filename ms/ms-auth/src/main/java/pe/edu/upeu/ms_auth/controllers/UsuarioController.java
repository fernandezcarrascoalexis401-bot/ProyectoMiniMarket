// pe.edu.upeu.ms_auth.controllers.UsuarioController
package pe.edu.upeu.ms_auth.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.ms_auth.dto.UsuarioAdminResponse;
import pe.edu.upeu.ms_auth.repository.UsuarioRepository;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioAdminResponse> findById(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .map(u -> new UsuarioAdminResponse(u.getId(), u.getUsername(), u.getNombres(), u.getApellidos()))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    // pe.edu.upeu.ms_auth.controllers.UsuarioController

    @GetMapping
    public ResponseEntity<List<UsuarioAdminResponse>> listarTodos() {
        List<UsuarioAdminResponse> usuarios = usuarioRepository.findAll()
                .stream()
                .map(u -> new UsuarioAdminResponse(u.getId(), u.getUsername(), u.getNombres(), u.getApellidos()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(usuarios);
    }
}