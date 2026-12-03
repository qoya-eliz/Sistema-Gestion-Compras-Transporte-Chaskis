package pe.loschaskis.dto;

import java.time.LocalDateTime;

import pe.loschaskis.modelo.enumeracion.EstadoViaje;
import pe.loschaskis.util.FormatoUtil;

// Une viaje, ruta, terminales, servicio, bus y los dos choferes para listar
public class ViajeListadoDto {

    private final Long id;
    private final LocalDateTime salida;
    private final LocalDateTime llegada;
    private final String codigoRuta;
    private final String origen;
    private final String destino;
    private final String servicio;
    private final String placa;
    private final String choferes;
    private final EstadoViaje estado;
    private final int capacidad;
    private final long vendidos;
    private final long reservas;

    public ViajeListadoDto(Long id, LocalDateTime salida, LocalDateTime llegada, String codigoRuta, String origen,
                           String destino, String servicio, String placa, String nombresPrincipal,
                           String apellidosPrincipal, String nombresRelevo, String apellidosRelevo,
                           EstadoViaje estado, Integer capacidad, Long vendidos, Long reservas) {
        this.id = id;
        this.salida = salida;
        this.llegada = llegada;
        this.codigoRuta = codigoRuta;
        this.origen = origen;
        this.destino = destino;
        this.servicio = FormatoUtil.nombreServicio(servicio);
        this.placa = placa;
        // «J. Quispe / R. Flores»
        this.choferes = FormatoUtil.nombreCorto(nombresPrincipal, apellidosPrincipal) + " / "
                + FormatoUtil.nombreCorto(nombresRelevo, apellidosRelevo);
        this.estado = estado;
        this.capacidad = capacidad;
        this.vendidos = vendidos;
        this.reservas = reservas;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getSalida() {
        return salida;
    }

    public LocalDateTime getLlegada() {
        return llegada;
    }

    public String getCodigoRuta() {
        return codigoRuta;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }

    public String getServicio() {
        return servicio;
    }

    public String getPlaca() {
        return placa;
    }

    public String getChoferes() {
        return choferes;
    }

    public EstadoViaje getEstado() {
        return estado;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public long getVendidos() {
        return vendidos;
    }

    public long getReservas() {
        return reservas;
    }

    // «19/27»
    public String getOcupacion() {
        return vendidos + "/" + capacidad;
    }

    public int getPorcentaje() {
        return capacidad == 0 ? 0 : (int) Math.round(vendidos * 100.0 / capacidad);
    }

    // Todavía no sale ni está en ruta o finalizado
    public boolean isPendiente() {
        return (estado == EstadoViaje.PROGRAMADO || estado == EstadoViaje.REPROGRAMADO)
                && salida.isAfter(LocalDateTime.now());
    }

    // Editar solo sin pasajes vendidos ni reservas vigentes
    public boolean isEditable() {
        return isPendiente() && vendidos == 0 && reservas == 0;
    }

    // Eliminar solo un viaje programado, sin pasajes ni reservas
    public boolean isEliminable() {
        return isEditable() && estado == EstadoViaje.PROGRAMADO;
    }

    public String getRutaTexto() {
        return origen + " → " + destino;
    }
}
