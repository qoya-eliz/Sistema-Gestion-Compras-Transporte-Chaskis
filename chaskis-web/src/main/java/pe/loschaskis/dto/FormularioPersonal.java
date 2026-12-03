package pe.loschaskis.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import pe.loschaskis.modelo.enumeracion.Rol;
import pe.loschaskis.modelo.enumeracion.TipoDocumento;

// Datos del formulario de personal (ADMIN o EMBARQUE)
public class FormularioPersonal {

    private Long id;

    @NotNull(message = "Elige el tipo de documento")
    private TipoDocumento tipoDocumento = TipoDocumento.DNI;

    @NotBlank(message = "Escribe el número de documento")
    private String numeroDocumento;

    @NotBlank(message = "Escribe los nombres")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String nombres;

    @NotBlank(message = "Escribe los apellidos")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String apellidos;

    @NotBlank(message = "Escribe el correo")
    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 120, message = "Máximo 120 caracteres")
    private String correo;

    @Pattern(regexp = "|9\\d{8}", message = "El celular debe tener 9 dígitos y empezar en 9")
    private String celular;

    @NotNull(message = "Elige el rol")
    private Rol rol = Rol.EMBARQUE;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TipoDocumento getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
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

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
