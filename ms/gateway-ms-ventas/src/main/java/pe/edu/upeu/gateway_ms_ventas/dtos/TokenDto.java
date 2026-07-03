package pe.edu.upeu.gateway_ms_ventas.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
public class TokenDto {
    private String accessToken;

    public TokenDto() {
    }

    public TokenDto(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
    public static class Builder {

        private String accessToken;


        public Builder accessToken(String accessToken) {
            this.accessToken = accessToken;
            return this;
        }
        public TokenDto build() {
            return new TokenDto(accessToken);
        }
    }

    // Método estático para el builder
    public static Builder builder() {
        return new Builder();
    }
}