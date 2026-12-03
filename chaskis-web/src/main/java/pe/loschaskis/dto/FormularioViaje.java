package pe.loschaskis.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

// Datos para programar o editar un viaje
public class FormularioViaje {

    private Long id;

    @NotNull(message = "Elige la ruta")
    private Long rutaId;

    @NotNull(message = "Elige el servicio")
    private Long servicioId;

    @NotNull(message = "Elige el bus")
    private Long busId;

    @NotNull(message = "Elige el chofer principal")
    private Long choferPrincipalId;

    @NotNull(message = "Elige el chofer de relevo")
    private Long choferRelevoId;

    @NotNull(message = "Escribe la fecha y hora de salida")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime salida;

    private boolean repetir;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate repetirHasta;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRutaId() {
        return rutaId;
    }

    public void setRutaId(Long rutaId) {
        this.rutaId = rutaId;
    }

    public Long getServicioId() {
        return servicioId;
    }

    public void setServicioId(Long servicioId) {
        this.servicioId = servicioId;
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

    public LocalDateTime getSalida() {
        return salida;
    }

    public void setSalida(LocalDateTime salida) {
        this.salida = salida;
    }

    public boolean isRepetir() {
        return repetir;
    }

    public void setRepetir(boolean repetir) {
        this.repetir = repetir;
    }

    public LocalDate getRepetirHasta() {
        return repetirHasta;
    }

    public void setRepetirHasta(LocalDate repetirHasta) {
        this.repetirHasta = repetirHasta;
    }
}
