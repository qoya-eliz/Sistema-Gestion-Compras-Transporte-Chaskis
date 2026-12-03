package pe.loschaskis.modelo;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import pe.loschaskis.modelo.enumeracion.EstadoViaje;

// Salida programada con bus y dos choferes
@Entity
@Table(name = "viaje")
public class Viaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ruta_id", nullable = false)
    private Ruta ruta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chofer_principal_id", nullable = false)
    private Chofer choferPrincipal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chofer_relevo_id", nullable = false)
    private Chofer choferRelevo;

    // Fecha y hora vigentes
    @Column(nullable = false)
    private LocalDateTime salida;

    @Column(nullable = false)
    private LocalDateTime llegada;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 15)
    private EstadoViaje estado;

    // Datos de la reprogramación
    private LocalDateTime salidaOriginal;

    @Column(length = 200)
    private String motivoReprogramacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reprogramado_por")
    private Usuario reprogramadoPor;

    private LocalDateTime reprogramadoEn;

    // Datos del registro de salida
    private LocalDateTime salidaReal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salida_registrada_por")
    private Usuario salidaRegistradaPor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creado_por", nullable = false)
    private Usuario creadoPor;

    @Column(nullable = false)
    private LocalDateTime creadoEn;

    public Viaje() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Ruta getRuta() {
        return ruta;
    }

    public void setRuta(Ruta ruta) {
        this.ruta = ruta;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public Bus getBus() {
        return bus;
    }

    public void setBus(Bus bus) {
        this.bus = bus;
    }

    public Chofer getChoferPrincipal() {
        return choferPrincipal;
    }

    public void setChoferPrincipal(Chofer choferPrincipal) {
        this.choferPrincipal = choferPrincipal;
    }

    public Chofer getChoferRelevo() {
        return choferRelevo;
    }

    public void setChoferRelevo(Chofer choferRelevo) {
        this.choferRelevo = choferRelevo;
    }

    public LocalDateTime getSalida() {
        return salida;
    }

    public void setSalida(LocalDateTime salida) {
        this.salida = salida;
    }

    public LocalDateTime getLlegada() {
        return llegada;
    }

    public void setLlegada(LocalDateTime llegada) {
        this.llegada = llegada;
    }

    public EstadoViaje getEstado() {
        return estado;
    }

    public void setEstado(EstadoViaje estado) {
        this.estado = estado;
    }

    public LocalDateTime getSalidaOriginal() {
        return salidaOriginal;
    }

    public void setSalidaOriginal(LocalDateTime salidaOriginal) {
        this.salidaOriginal = salidaOriginal;
    }

    public String getMotivoReprogramacion() {
        return motivoReprogramacion;
    }

    public void setMotivoReprogramacion(String motivoReprogramacion) {
        this.motivoReprogramacion = motivoReprogramacion;
    }

    public Usuario getReprogramadoPor() {
        return reprogramadoPor;
    }

    public void setReprogramadoPor(Usuario reprogramadoPor) {
        this.reprogramadoPor = reprogramadoPor;
    }

    public LocalDateTime getReprogramadoEn() {
        return reprogramadoEn;
    }

    public void setReprogramadoEn(LocalDateTime reprogramadoEn) {
        this.reprogramadoEn = reprogramadoEn;
    }

    public LocalDateTime getSalidaReal() {
        return salidaReal;
    }

    public void setSalidaReal(LocalDateTime salidaReal) {
        this.salidaReal = salidaReal;
    }

    public Usuario getSalidaRegistradaPor() {
        return salidaRegistradaPor;
    }

    public void setSalidaRegistradaPor(Usuario salidaRegistradaPor) {
        this.salidaRegistradaPor = salidaRegistradaPor;
    }

    public Usuario getCreadoPor() {
        return creadoPor;
    }

    public void setCreadoPor(Usuario creadoPor) {
        this.creadoPor = creadoPor;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }
}
