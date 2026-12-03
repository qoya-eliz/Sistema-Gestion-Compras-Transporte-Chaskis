package pe.loschaskis.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import pe.loschaskis.modelo.enumeracion.CategoriaLicencia;

// Una fila del listado de choferes
public class ChoferListadoDto {

    private final Long id;
    private final String dni;
    private final String nombres;
    private final String apellidos;
    private final CategoriaLicencia categoria;
    private final LocalDate licenciaVence;
    private final String celular;
    private final boolean activo;
    private final LocalDateTime proximoViaje;

    public ChoferListadoDto(Long id, String dni, String nombres, String apellidos, CategoriaLicencia categoria, LocalDate licenciaVence, String celular, boolean activo, LocalDateTime proximoViaje) {
        this.id = id;
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.categoria = categoria;
        this.licenciaVence = licenciaVence;
        this.celular = celular;
        this.activo = activo;
        this.proximoViaje = proximoViaje;
    }

    public Long getId() {
        return id;
    }

    public String getDni() {
        return dni;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public CategoriaLicencia getCategoria() {
        return categoria;
    }

    public LocalDate getLicenciaVence() {
        return licenciaVence;
    }

    public String getCelular() {
        return celular;
    }

    public boolean isActivo() {
        return activo;
    }

    public LocalDateTime getProximoViaje() {
        return proximoViaje;
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    // VENCIDA, POR_VENCER (menos de 30 días) o VIGENTE
    public String getEstadoLicencia() {
        LocalDate hoy = LocalDate.now();
        if (licenciaVence.isBefore(hoy)) {
            return "VENCIDA";
        }
        return licenciaVence.isBefore(hoy.plusDays(30)) ? "POR_VENCER" : "VIGENTE";
    }
}
