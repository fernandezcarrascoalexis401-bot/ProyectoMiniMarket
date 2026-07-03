package pe.edu.pe.ms_producto.Dto;

public class CategoriaRequestDTO {

    private String nombre;

    public CategoriaRequestDTO() {
    }

    public CategoriaRequestDTO(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}