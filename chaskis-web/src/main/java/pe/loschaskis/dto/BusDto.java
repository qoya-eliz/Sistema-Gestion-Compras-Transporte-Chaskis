package pe.loschaskis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pe.loschaskis.modelo.enumeracion.EstadoBus;

// Bus en JSON. La placa y el servicio solo se exigen al crear (grupo Creacion)
public record BusDto(
        Long id,
        @NotBlank(message = "Escribe la placa", groups = BusDto.Creacion.class)
        @Pattern(regexp = "[A-Z0-9]{3}-[0-9]{3}", message = "La placa debe tener el formato ABC-123", groups = BusDto.Creacion.class)
        String placa,
        @NotBlank(message = "Escribe el servicio", groups = BusDto.Creacion.class)
        String servicio,
        @NotBlank(message = "Escribe la marca") @Size(max = 40, message = "Máximo 40 caracteres")
        String marca,
        @NotBlank(message = "Escribe el modelo") @Size(max = 40, message = "Máximo 40 caracteres")
        String modelo,
        @NotNull(message = "Escribe el año")
        Integer anio,
        Integer asientos,
        @NotNull(message = "Elige el estado")
        EstadoBus estado,
        Boolean activo) {

    // Grupo de validación solo para crear
    public interface Creacion {
    }
}
