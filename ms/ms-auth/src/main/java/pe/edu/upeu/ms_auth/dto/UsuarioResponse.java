package pe.edu.upeu.ms_auth.dto;

public class UsuarioResponse {

    private Long id;
    private String username;
    private String nombres;
    private String apellidos;
    private Boolean activo;
    private String rolNombre;

    public UsuarioResponse() {}

    public UsuarioResponse(Long id, String username, String nombres,
                           String apellidos, Boolean activo, String rolNombre) {
        this.id = id;
        this.username = username;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.activo = activo;
        this.rolNombre = rolNombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public String getRolNombre() { return rolNombre; }
    public void setRolNombre(String rolNombre) { this.rolNombre = rolNombre; }
}