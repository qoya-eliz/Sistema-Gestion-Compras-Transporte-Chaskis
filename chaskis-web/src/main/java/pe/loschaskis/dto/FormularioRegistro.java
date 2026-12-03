package pe.loschaskis.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import pe.loschaskis.modelo.enumeracion.TipoDocumento;

// Datos del formulario Crear cuenta
public class FormularioRegistro {

    @NotNull(message = "Elige el tipo de documento")
    private TipoDocumento tipoDocumento = TipoDocumento.DNI;

    @NotBlank(message = "Escribe el número de documento")
    private String numeroDocumento;

    @NotBlank(message = "Escribe tus nombres")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String nombres;

    @NotBlank(message = "Escribe tus apellidos")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String apellidos;

    @NotBlank(message = "Escribe tu correo")
    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 120, message = "Máximo 120 caracteres")
    private String correo;

    @NotBlank(message = "Escribe tu celular")
    @Pattern(regexp = "9\\d{8}", message = "El celular debe tener 9 dígitos y empezar en 9")
    private String celular;

    @NotBlank(message = "Escribe una contraseña")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
            message = "De 8 a 72 caracteres, con al menos una letra y un número")
    private String contrasena;

    @NotBlank(message = "Confirma tu contraseña")
    private String confirmarContrasena;

    @AssertTrue(message = "Debes aceptar los términos y la política de privacidad")
    private boolean aceptaTerminos;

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

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getConfirmarContrasena() {
        return confirmarContrasena;
    }

    public void setConfirmarContrasena(String confirmarContrasena) {
        this.confirmarContrasena = confirmarContrasena;
    }

    public boolean isAceptaTerminos() {
        return aceptaTerminos;
    }

    public void setAceptaTerminos(boolean aceptaTerminos) {
        this.aceptaTerminos = aceptaTerminos;
    }
}
