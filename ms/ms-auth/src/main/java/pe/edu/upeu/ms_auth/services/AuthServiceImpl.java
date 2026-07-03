package pe.edu.upeu.ms_auth.services;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upeu.ms_auth.dto.*;
import pe.edu.upeu.ms_auth.entity.Rol;
import pe.edu.upeu.ms_auth.entity.Usuario;
import pe.edu.upeu.ms_auth.helper.JwtHelper;
import pe.edu.upeu.ms_auth.repository.RolRepository;
import pe.edu.upeu.ms_auth.repository.UsuarioRepository;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtHelper jwtHelper;

    public AuthServiceImpl(UsuarioRepository usuarioRepository,
                           RolRepository rolRepository,
                           PasswordEncoder passwordEncoder,
                           JwtHelper jwtHelper) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository     = rolRepository;
        this.passwordEncoder   = passwordEncoder;
        this.jwtHelper         = jwtHelper;
    }

    // ─── login ────────────────────────────────────────────────────────────────

    @Override
    public TokenResponse login(LoginRequest request) {
        log.info("Intento de login para usuario: {}", request.getUsername());

        // 1. Buscar usuario
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));

        // 2. Verificar que está activo
        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario inactivo");
        }

        // 3. Verificar contraseña
        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        // 4. Construir UsuarioResponse y generar token con sus datos
        UsuarioResponse usuarioResponse = toUsuarioResponse(usuario);
        String token = jwtHelper.createToken(usuarioResponse);

        log.info("Login exitoso para: {}", usuario.getUsername());
        return TokenResponse.builder()
                .accessToken(token)
                .usuario(usuarioResponse)
                .build();
    }

    // ─── validate ─────────────────────────────────────────────────────────────

    @Override
    public TokenResponse validateToken(String accessToken) {
        log.info("Validando token...");

        if (!jwtHelper.validateToken(accessToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido");
        }

        // Extraemos el username del token y devolvemos los datos frescos
        String username = jwtHelper.getUsernameFromToken(accessToken);
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuario del token no encontrado"));

        UsuarioResponse usuarioResponse = toUsuarioResponse(usuario);
        return TokenResponse.builder()
                .accessToken(accessToken)
                .usuario(usuarioResponse)
                .build();
    }

    // ─── register ─────────────────────────────────────────────────────────────

    @Override
    public UsuarioResponse register(RegisterRequest request) {
        log.info("Registrando nuevo usuario: {}", request.getUsername());

        // 1. Verificar que el username no exista ya
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El username ya está en uso");
        }

        // 2. Buscar el rol
        Rol rol = rolRepository.findById(request.getIdRol())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Rol no encontrado"));

        // 3. Crear el usuario con la contraseña hasheada con BCrypt
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUsername(request.getUsername());
        nuevoUsuario.setPassword(passwordEncoder.encode(request.getPassword()));
        nuevoUsuario.setNombres(request.getNombres());
        nuevoUsuario.setApellidos(request.getApellidos());
        nuevoUsuario.setRol(rol);
        nuevoUsuario.setActivo(true);

        Usuario guardado = usuarioRepository.save(nuevoUsuario);
        log.info("Usuario registrado con id: {}", guardado.getId());

        return toUsuarioResponse(guardado);
    }


    private UsuarioResponse toUsuarioResponse(Usuario u) {
        String rolNombre = (u.getRol() != null) ? u.getRol().getNombre() : "SIN_ROL";
        return new UsuarioResponse(
                u.getId(),
                u.getUsername(),
                u.getNombres(),
                u.getApellidos(),
                u.getActivo(),
                rolNombre
        );
    }
}