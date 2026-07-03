package pe.edu.upeu.ms_auth.helper;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upeu.ms_auth.dto.UsuarioResponse;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtHelper {

    private final Logger log = LoggerFactory.getLogger(JwtHelper.class);

    @Value("${application.jwt.secret}")
    private String jwtSecret;


    public String createToken(UsuarioResponse usuario) {
        final var now = new Date();
        // Token válido por 1 hora
        final var expiration = new Date(now.getTime() + (3600L * 1000));

        Map<String, Object> claims = new HashMap<>();
        claims.put("id",        usuario.getId());
        claims.put("nombres",   usuario.getNombres());
        claims.put("apellidos", usuario.getApellidos());
        claims.put("rol",       usuario.getRolNombre());
        claims.put("activo",    usuario.getActivo());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(usuario.getUsername())
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(getSecretKey())
                .compact();
    }

    /** Valida que el token no esté expirado ni sea inválido. */
    public boolean validateToken(String token) {
        log.info("JwtHelper.validateToken: {}", token);
        try {
            return getExpirationDate(token).after(new Date());
        } catch (Exception e) {
            log.error("Error validando JWT", e);
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "JWT inválido o expirado: " + e.getMessage()
            );
        }
    }

    /** Extrae el subject (username) del token. */
    public String getUsernameFromToken(String token) {
        return getClaim(token, Claims::getSubject);
    }

    /** Extrae todos los claims del token. */
    public Claims getAllClaims(String token) {
        return parseToken(token);
    }


    private Date getExpirationDate(String token) {
        return getClaim(token, Claims::getExpiration);
    }

    private <T> T getClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(parseToken(token));
    }

    private Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }
}