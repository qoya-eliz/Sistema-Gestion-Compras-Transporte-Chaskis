package pe.loschaskis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import pe.loschaskis.modelo.enumeracion.CategoriaLicencia;

// Datos de un chofer
public class FormularioChofer {

    private Long id;

    @NotBlank(message = "Escribe el DNI")
    @Pattern(regexp = "[0-9]{8}", message = "El DNI debe tener 8 dígitos")
    private String dni;

    @NotBlank(message = "Escribe los nombres")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String nombres;

    @NotBlank(message = "Escribe los apellidos")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String apellidos;

    @NotNull(message = "Elige la categoría de licencia")
    private CategoriaLicencia licenciaCategoria;

    @NotNull(message = "Escribe el vencimiento de la licencia")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate licenciaVence;

    @NotBlank(message = "Escribe el celular")
    @Pattern(regexp = "9[0-9]{8}", message = "El celular debe tener 9 dígitos y empezar en 9")
    private String celular;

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
}
