package pe.loschaskis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

// Precio y duración de una ruta en un servicio
public class FormularioTarifa {

    private Long servicioId;

    @NotNull(message = "Escribe el precio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
    private BigDecimal precio;

    @NotNull(message = "Escribe las horas")
    @Min(value = 0, message = "Horas no válidas")
    @Max(value = 72, message = "Máximo 72 horas")
    private Integer horas;

    @NotNull(message = "Escribe los minutos")
    @Min(value = 0, message = "Minutos no válidos")
    @Max(value = 59, message = "Máximo 59 minutos")
    private Integer minutos;

    public Long getServicioId() {
        return servicioId;
    }

    public void setServicioId(Long servicioId) {
        this.servicioId = servicioId;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Integer getHoras() {
        return horas;
    }

    public void setHoras(Integer horas) {
        this.horas = horas;
    }

    public Integer getMinutos() {
        return minutos;
    }

    public void setMinutos(Integer minutos) {
        this.minutos = minutos;
    }

    public int duracionMinutos() {
        return (horas == null ? 0 : horas) * 60 + (minutos == null ? 0 : minutos);
    }
}
