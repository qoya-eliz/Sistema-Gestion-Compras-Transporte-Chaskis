package pe.loschaskis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pe.loschaskis.modelo.enumeracion.EstadoBus;

// Datos de un bus
public class FormularioBus {

    private Long id;

    @NotBlank(message = "Escribe la placa")
    @Pattern(regexp = "[A-Z0-9]{3}-[0-9]{3}", message = "La placa debe tener el formato ABC-123")
    private String placa;

    @NotNull(message = "Elige el servicio")
    private Long servicioId;

    @NotBlank(message = "Escribe la marca")
    @Size(max = 40, message = "Máximo 40 caracteres")
    private String marca;

    @NotBlank(message = "Escribe el modelo")
    @Size(max = 40, message = "Máximo 40 caracteres")
    private String modelo;

    @NotNull(message = "Escribe el año")
    private Integer anio;

    @NotNull(message = "Elige el estado")
    private EstadoBus estado = EstadoBus.OPERATIVO;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public Long getServicioId() {
        return servicioId;
    }

    public void setServicioId(Long servicioId) {
        this.servicioId = servicioId;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public EstadoBus getEstado() {
        return estado;
    }

    public void setEstado(EstadoBus estado) {
        this.estado = estado;
    }
}
