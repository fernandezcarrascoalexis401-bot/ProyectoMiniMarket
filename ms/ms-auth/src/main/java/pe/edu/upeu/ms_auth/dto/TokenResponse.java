package pe.edu.upeu.ms_auth.dto;

/**
 * Respuesta del login: incluye el accessToken JWT
 * y los datos del usuario para que el cliente no tenga
 * que hacer una segunda llamada.
 */
public class TokenResponse {

    private String accessToken;
    private UsuarioResponse usuario;

    public TokenResponse() {}

    public TokenResponse(String accessToken, UsuarioResponse usuario) {
        this.accessToken = accessToken;
        this.usuario = usuario;
    }

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

    public UsuarioResponse getUsuario() { return usuario; }
    public void setUsuario(UsuarioResponse usuario) { this.usuario = usuario; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String accessToken;
        private UsuarioResponse usuario;

        public Builder accessToken(String accessToken) {
            this.accessToken = accessToken;
            return this;
        }

        public Builder usuario(UsuarioResponse usuario) {
            this.usuario = usuario;
            return this;
        }

        public TokenResponse build() {
            return new TokenResponse(accessToken, usuario);
        }
    }
}