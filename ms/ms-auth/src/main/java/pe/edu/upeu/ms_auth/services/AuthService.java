package pe.edu.upeu.ms_auth.services;

import pe.edu.upeu.ms_auth.dto.LoginRequest;
import pe.edu.upeu.ms_auth.dto.RegisterRequest;
import pe.edu.upeu.ms_auth.dto.TokenResponse;
import pe.edu.upeu.ms_auth.dto.UsuarioResponse;

public interface AuthService {
    /** Autentica al usuario y devuelve el token + sus datos. */
    TokenResponse login(LoginRequest request);

    /** Valida el token y retorna el mismo token si es válido. */
    TokenResponse validateToken(String accessToken);

    /** Registra un nuevo usuario con contraseña encriptada. */
    UsuarioResponse register(RegisterRequest request);
}