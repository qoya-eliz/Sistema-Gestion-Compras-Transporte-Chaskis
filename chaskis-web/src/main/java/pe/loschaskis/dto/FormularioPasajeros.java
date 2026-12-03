package pe.loschaskis.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Paso A4: un bloque por asiento y los datos de contacto
public class FormularioPasajeros {

    @Valid
    private List<PasajeroCompra> pasajeros = new ArrayList<>();

    @NotBlank(message = "Escribe tu correo")
    @Email(message = "Escribe un correo válido")
    private String correo;

    @NotBlank(message = "Confirma tu correo")
    private String confirmarCorreo;

    @NotBlank(message = "Escribe tu celular")
    @Pattern(regexp = "9\\d{8}", message = "El celular tiene 9 dígitos y empieza en 9")
    private String celular;

    public List<PasajeroCompra> getPasajeros() {
        return pasajeros;
    }

    public void setPasajeros(List<PasajeroCompra> pasajeros) {
        this.pasajeros = pasajeros;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getConfirmarCorreo() {
        return confirmarCorreo;
    }

    public void setConfirmarCorreo(String confirmarCorreo) {
        this.confirmarCorreo = confirmarCorreo;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }
}
