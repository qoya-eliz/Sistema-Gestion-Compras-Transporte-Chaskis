package pe.loschaskis.modelo;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import pe.loschaskis.modelo.enumeracion.CategoriaLicencia;

// Conductor y su licencia
@Entity
@Table(name = "chofer")
public class Chofer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 8)
    private String dni;

    @Column(nullable = false, length = 80)
    private String nombres;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 6)
    private CategoriaLicencia licenciaCategoria;

    @Column(nullable = false)
    private LocalDate licenciaVence;

    @Column(nullable = false, length = 9)
    private String celular;

    @Column(nullable = false)
    private boolean activo;

    public Chofer() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public CategoriaLicencia getLicenciaCategoria() {
        return licenciaCategoria;
    }

    public void setLicenciaCategoria(CategoriaLicencia licenciaCategoria) {
        this.licenciaCategoria = licenciaCategoria;
    }

    public LocalDate getLicenciaVence() {
        return licenciaVence;
    }

    public void setLicenciaVence(LocalDate licenciaVence) {
        this.licenciaVence = licenciaVence;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
