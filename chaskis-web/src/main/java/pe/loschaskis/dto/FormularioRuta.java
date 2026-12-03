package pe.loschaskis.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

// Datos de una ruta con las tarifas de sus servicios
public class FormularioRuta {

    private Long id;

    @NotNull(message = "Elige el origen")
    private Long origenId;

    @NotNull(message = "Elige el destino")
    private Long destinoId;

    @NotNull(message = "Escribe la distancia")
    @Min(value = 1, message = "La distancia debe ser mayor que cero")
    private Integer distanciaKm;

    @Valid
    private List<FormularioTarifa> tarifas = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrigenId() {
        return origenId;
    }

    public void setOrigenId(Long origenId) {
        this.origenId = origenId;
    }

    public Long getDestinoId() {
        return destinoId;
    }

    public void setDestinoId(Long destinoId) {
        this.destinoId = destinoId;
    }

    public Integer getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(Integer distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    public List<FormularioTarifa> getTarifas() {
        return tarifas;
    }

    public void setTarifas(List<FormularioTarifa> tarifas) {
        this.tarifas = tarifas;
    }
}
