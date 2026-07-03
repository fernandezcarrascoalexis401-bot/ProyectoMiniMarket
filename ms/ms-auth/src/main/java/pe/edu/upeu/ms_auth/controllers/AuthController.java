package pe.edu.upeu.ms_auth.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.ms_auth.dto.*;
import pe.edu.upeu.ms_auth.services.AuthService;

@RestController
@RequestMapping("auth")
public class AuthController {

    private final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        log.info("POST /auth/login -> username: {}", request.getUsername());
        return ResponseEntity.ok(authService.login(request));
    }


    @PostMapping("jwt")
    public ResponseEntity<TokenResponse> validateToken(@RequestBody TokenRequest request) {
        return ResponseEntity.ok(authService.validateToken(request.getAccessToken().trim()));
    }


    @PostMapping("register")
    public ResponseEntity<UsuarioResponse> register(@RequestBody RegisterRequest request) {
        log.info("POST /auth/register -> username: {}", request.getUsername());
        UsuarioResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}