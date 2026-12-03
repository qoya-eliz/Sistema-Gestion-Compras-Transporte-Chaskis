package pe.loschaskis.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Tipo de servicio y plano del bus
@Entity
@Table(name = "servicio")
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String nombre;

    @Column(nullable = false)
    private Integer anguloAsiento;

    @Column(nullable = false, length = 30)
    private String tipoAsiento;

    @Column(nullable = false)
    private Integer filas;

    @Column(nullable = false)
    private Integer asientosIzquierda;

    @Column(nullable = false)
    private Integer asientosDerecha;

    // filas x (izquierda + derecha)
    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false, length = 255)
    private String incluye;

    @Column(length = 255)
    private String descripcion;

    @Column(length = 120)
    private String foto;

    @Column(nullable = false)
    private boolean activo;

    public Servicio() {
    }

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

    public Integer getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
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

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
