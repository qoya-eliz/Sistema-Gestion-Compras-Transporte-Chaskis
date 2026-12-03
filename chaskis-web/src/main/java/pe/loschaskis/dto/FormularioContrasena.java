package pe.loschaskis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Nueva contraseña (restablecer y activar cuenta)
public class FormularioContrasena {

    private String token;

    @NotBlank(message = "Escribe una contraseña")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
            message = "De 8 a 72 caracteres, con al menos una letra y un número")
    private String contrasena;

    @NotBlank(message = "Confirma tu contraseña")
    private String confirmarContrasena;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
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
}
