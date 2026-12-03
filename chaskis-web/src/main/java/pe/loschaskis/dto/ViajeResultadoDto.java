package pe.loschaskis.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import pe.loschaskis.modelo.enumeracion.EstadoViaje;
import pe.loschaskis.util.FormatoUtil;

// Una tarjeta de resultados: viaje, servicio, tarifa y asientos libres
public class ViajeResultadoDto {

    private final Long id;
    private final Long servicioId;
    private final String servicio;
    private final Integer angulo;
    private final String tipoAsiento;
    private final String incluye;
    private final String origen;
    private final String destino;
    private final LocalDateTime salida;
    private final LocalDateTime llegada;
    private final Integer duracionMinutos;
    private final BigDecimal precio;
    private final int capacidad;
    private final long vendidos;
    private final long reservados;
    private final EstadoViaje estado;

    public ViajeResultadoDto(Long id, Long servicioId, String servicio, Integer angulo, String tipoAsiento, String incluye,
                             String origen, String destino, LocalDateTime salida, LocalDateTime llegada,
                             Integer duracionMinutos, BigDecimal precio, Integer capacidad, Long vendidos,
                             Long reservados, EstadoViaje estado) {
        this.id = id;
        this.servicioId = servicioId;
        this.servicio = servicio;
        this.angulo = angulo;
        this.tipoAsiento = tipoAsiento;
        this.incluye = incluye;
        this.origen = origen;
        this.destino = destino;
        this.salida = salida;
        this.llegada = llegada;
        this.duracionMinutos = duracionMinutos;
        this.precio = precio;
        this.capacidad = capacidad;
        this.vendidos = vendidos;
        this.reservados = reservados;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public Long getServicioId() {
        return servicioId;
    }

    public String getServicio() {
        return servicio;
    }

    public String getNombreServicio() {
        return FormatoUtil.nombreServicio(servicio);
    }

    public Integer getAngulo() {
        return angulo;
    }

    public String getTipoAsiento() {
        return tipoAsiento;
    }

    public String getIncluye() {
        return incluye;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }

    public LocalDateTime getSalida() {
        return salida;
    }

    public LocalDateTime getLlegada() {
        return llegada;
    }

    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }

    public String getDuracion() {
        return FormatoUtil.duracion(duracionMinutos);
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public EstadoViaje getEstado() {
        return estado;
    }

    public boolean isReprogramado() {
        return estado == EstadoViaje.REPROGRAMADO;
    }

    // Días de diferencia entre la salida y la llegada («+1 día»)
    public long getDiasDeDiferencia() {
        return ChronoUnit.DAYS.between(salida.toLocalDate(), llegada.toLocalDate());
    }

    public long getDisponibles() {
        return Math.max(0, capacidad - vendidos - reservados);
    }

    public boolean isAgotado() {
        return getDisponibles() == 0;
    }

    // En rojo cuando quedan 5 o menos
    public boolean isPocos() {
        return getDisponibles() > 0 && getDisponibles() <= 5;
    }

    // Franja de salida: 0 madrugada, 1 mañana, 2 tarde, 3 noche
    public int getFranja() {
        int hora = salida.getHour();
        if (hora < 6) {
            return 0;
        }
        return hora < 12 ? 1 : hora < 18 ? 2 : 3;
    }
}
