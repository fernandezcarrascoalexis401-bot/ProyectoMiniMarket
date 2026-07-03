package pe.edu.pe.ms_producto.Dto;

public class UsuarioAdminDTO {

    private Long id;
    private String username;
    private String nombres;
    private String apellidos;

    public UsuarioAdminDTO() {
    }

    public UsuarioAdminDTO(Long id, String username, String nombres, String apellidos) {
        this.id = id;
        this.username = username;
        this.nombres = nombres;
        this.apellidos = apellidos;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }
}