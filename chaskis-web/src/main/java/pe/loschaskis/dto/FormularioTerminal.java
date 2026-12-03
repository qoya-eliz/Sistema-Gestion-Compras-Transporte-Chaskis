package pe.loschaskis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Datos de un terminal
public class FormularioTerminal {

    private Long id;

    @NotBlank(message = "Escribe el código")
    @Pattern(regexp = "[A-Z]{3}", message = "El código son 3 letras mayúsculas (LIM)")
    private String codigo;

    @NotBlank(message = "Escribe el nombre")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String nombre;

    @NotBlank(message = "Escribe la ciudad")
    @Size(max = 50, message = "Máximo 50 caracteres")
    private String ciudad;

    @NotBlank(message = "Escribe la dirección")
    @Size(max = 150, message = "Máximo 150 caracteres")
    private String direccion;

    @NotBlank(message = "Escribe el horario")
    @Size(max = 60, message = "Máximo 60 caracteres")
    private String horario;

    @NotBlank(message = "Escribe el teléfono")
    @Size(max = 20, message = "Máximo 20 caracteres")
    private String telefono;

    @Size(max = 120, message = "Máximo 120 caracteres")
    private String foto;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }
}
