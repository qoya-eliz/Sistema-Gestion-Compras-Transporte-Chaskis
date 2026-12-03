package pe.loschaskis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

// Datos para reprogramar un viaje
public class FormularioReprogramacion {

    @NotNull(message = "Escribe la nueva fecha y hora de salida")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime nuevaSalida;

    @NotBlank(message = "Escribe el motivo")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String motivo;

    @NotNull(message = "Elige el bus")
    private Long busId;

    @NotNull(message = "Elige el chofer principal")
    private Long choferPrincipalId;

    @NotNull(message = "Elige el chofer de relevo")
    private Long choferRelevoId;

    public LocalDateTime getNuevaSalida() {
        return nuevaSalida;
    }

    public void setNuevaSalida(LocalDateTime nuevaSalida) {
        this.nuevaSalida = nuevaSalida;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Long getBusId() {
        return busId;
    }

    public void setBusId(Long busId) {
        this.busId = busId;
    }

    public Long getChoferPrincipalId() {
        return choferPrincipalId;
    }

    public void setChoferPrincipalId(Long choferPrincipalId) {
        this.choferPrincipalId = choferPrincipalId;
    }

    public Long getChoferRelevoId() {
        return choferRelevoId;
    }

    public void setChoferRelevoId(Long choferRelevoId) {
        this.choferRelevoId = choferRelevoId;
    }
}
