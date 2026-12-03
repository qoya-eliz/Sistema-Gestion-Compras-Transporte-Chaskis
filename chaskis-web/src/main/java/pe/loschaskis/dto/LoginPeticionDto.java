package pe.loschaskis.dto;

import jakarta.validation.constraints.NotBlank;

// Datos que envía la API para iniciar sesión
public record LoginPeticionDto(
        @NotBlank(message = "Escribe el correo") String correo,
        @NotBlank(message = "Escribe la contraseña") String contrasena) {
}
