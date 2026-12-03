package pe.loschaskis.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Datos de un servicio
public class FormularioServicio {

    private Long id;

    private String nombre;

    @NotNull(message = "Escribe el ángulo")
    @Min(value = 90, message = "Mínimo 90")
    @Max(value = 180, message = "Máximo 180")
    private Integer anguloAsiento;

    @NotBlank(message = "Escribe el tipo de asiento")
    @Size(max = 30, message = "Máximo 30 caracteres")
    private String tipoAsiento;

    @NotNull(message = "Escribe las filas")
    @Min(value = 1, message = "Mínimo 1")
    @Max(value = 20, message = "Máximo 20")
    private Integer filas;

    @NotNull(message = "Escribe los asientos de la izquierda")
    @Min(value = 1, message = "Mínimo 1")
    @Max(value = 3, message = "Máximo 3")
    private Integer asientosIzquierda;

    @NotNull(message = "Escribe los asientos de la derecha")
    @Min(value = 1, message = "Mínimo 1")
    @Max(value = 3, message = "Máximo 3")
    private Integer asientosDerecha;

    @NotBlank(message = "Escribe lo que incluye")
    @Size(max = 255, message = "Máximo 255 caracteres")
    private String incluye;

    @Size(max = 255, message = "Máximo 255 caracteres")
    private String descripcion;

    @Size(max = 120, message = "Máximo 120 caracteres")
    private String foto;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getAnguloAsiento() {
        return anguloAsiento;
    }

    public void setAnguloAsiento(Integer anguloAsiento) {
        this.anguloAsiento = anguloAsiento;
    }

    public String getTipoAsiento() {
        return tipoAsiento;
    }

    public void setTipoAsiento(String tipoAsiento) {
        this.tipoAsiento = tipoAsiento;
    }

    public Integer getFilas() {
        return filas;
    }

    public void setFilas(Integer filas) {
        this.filas = filas;
    }

    public Integer getAsientosIzquierda() {
        return asientosIzquierda;
    }

    public void setAsientosIzquierda(Integer asientosIzquierda) {
        this.asientosIzquierda = asientosIzquierda;
    }

    public Integer getAsientosDerecha() {
        return asientosDerecha;
    }

    public void setAsientosDerecha(Integer asientosDerecha) {
        this.asientosDerecha = asientosDerecha;
    }

    public String getIncluye() {
        return incluye;
    }

    public void setIncluye(String incluye) {
        this.incluye = incluye;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    // Capacidad = filas × (izquierda + derecha)
    public int capacidadCalculada() {
        return (filas == null ? 0 : filas) * ((asientosIzquierda == null ? 0 : asientosIzquierda)
                + (asientosDerecha == null ? 0 : asientosDerecha));
    }
}
