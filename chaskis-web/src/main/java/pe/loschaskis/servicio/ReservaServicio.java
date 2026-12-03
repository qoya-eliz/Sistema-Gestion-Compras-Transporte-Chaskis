package pe.loschaskis.servicio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.dto.CompraEnCurso;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.excepcion.ReservaVencidaExcepcion;
import pe.loschaskis.modelo.ReservaTemporal;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.ReservaTemporalRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;

// Reserva temporal de asientos: 9 minutos, la hora la pone el servidor
@Service
public class ReservaServicio {

    public static final int MINUTOS_RESERVA = 9;
    private static final Logger log = LoggerFactory.getLogger(ReservaServicio.class);

    private final ReservaTemporalRepositorio reservaRepositorio;
    private final BoletoRepositorio boletoRepositorio;
    private final ViajeRepositorio viajeRepositorio;
    private final ViajePublicoServicio viajePublicoServicio;

    public ReservaServicio(ReservaTemporalRepositorio reservaRepositorio, BoletoRepositorio boletoRepositorio,
                           ViajeRepositorio viajeRepositorio, ViajePublicoServicio viajePublicoServicio) {
        this.reservaRepositorio = reservaRepositorio;
        this.boletoRepositorio = boletoRepositorio;
        this.viajeRepositorio = viajeRepositorio;
        this.viajePublicoServicio = viajePublicoServicio;
    }

    // Aparta los asientos; si alguno ya no está libre no aparta ninguno
    @Transactional
    public CompraEnCurso reservar(Long viajeId, List<Integer> asientos, CompraEnCurso anterior) {
        if (asientos == null || asientos.isEmpty()) {
            throw new ReglaNegocioExcepcion("Elige al menos un asiento");
        }
        Viaje viaje = viajeRepositorio.bloquearPorId(viajeId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese viaje"));
        if (!viajePublicoServicio.seVende(viaje)) {
            throw new ReglaNegocioExcepcion("Ese viaje ya salió. Busca otra salida");
        }
        Set<Integer> distintos = new HashSet<>(asientos);
        int capacidad = viaje.getServicio().getCapacidad();
        if (distintos.size() != asientos.size() || asientos.stream().anyMatch(a -> a == null || a < 1 || a > capacidad)) {
            throw new ReglaNegocioExcepcion("Los asientos elegidos no son válidos");
        }

        // Se libera lo que esta misma sesión tenía apartado antes
        String token = anterior != null && anterior.getToken() != null ? anterior.getToken() : UUID.randomUUID().toString();
        reservaRepositorio.borrarDeSesion(token);
        LocalDateTime ahora = LocalDateTime.now();
        reservaRepositorio.borrarVencidas(ahora);

        Set<Integer> vendidos = new HashSet<>(boletoRepositorio.asientosVendidos(viajeId));
        Set<Integer> apartados = new HashSet<>();
        for (ReservaTemporal r : reservaRepositorio.findByViajeIdAndExpiraEnAfter(viajeId, ahora)) {
            apartados.add(r.getNumeroAsiento());
        }
        for (Integer asiento : asientos) {
            if (vendidos.contains(asiento) || apartados.contains(asiento)) {
                throw new ReglaNegocioExcepcion("El asiento " + asiento + " acaba de ser tomado, elige otro");
            }
        }

        LocalDateTime expira = ahora.plusMinutes(MINUTOS_RESERVA);
        List<ReservaTemporal> nuevas = new ArrayList<>();
        for (Integer asiento : asientos) {
            ReservaTemporal reserva = new ReservaTemporal();
            reserva.setViaje(viaje);
            reserva.setNumeroAsiento(asiento);
            reserva.setTokenSesion(token);
            reserva.setExpiraEn(expira);
            reserva.setCreadoEn(ahora);
            nuevas.add(reserva);
        }
        // La restricción única (viaje, asiento) es la última defensa
        reservaRepositorio.saveAllAndFlush(nuevas);

        CompraEnCurso compra = new CompraEnCurso();
        compra.setViajeId(viajeId);
        compra.setAsientos(new ArrayList<>(asientos));
        compra.setToken(token);
        compra.setExpiraEn(expira);
        if (anterior != null) {
            compra.setCorreo(anterior.getCorreo());
            compra.setCelular(anterior.getCelular());
        }
        return compra;
    }

    @Transactional
    public void liberar(CompraEnCurso compra) {
        if (compra != null && compra.getToken() != null) {
            reservaRepositorio.borrarDeSesion(compra.getToken());
        }
    }

    // Verifica en la base que la reserva siga viva; si no, lanza ReservaVencidaExcepcion
    @Transactional(readOnly = true)
    public LocalDateTime exigirVigente(CompraEnCurso compra) {
        if (compra == null || compra.getToken() == null) {
            throw new ReservaVencidaExcepcion("No hay una compra en curso");
        }
        List<ReservaTemporal> reservas = reservaRepositorio.findByTokenSesion(compra.getToken());
        LocalDateTime ahora = LocalDateTime.now();
        boolean completa = reservas.size() == compra.getAsientos().size()
                && reservas.stream().allMatch(r -> r.getExpiraEn().isAfter(ahora));
        if (!completa) {
            throw new ReservaVencidaExcepcion("Tu tiempo terminó. Los asientos se liberaron");
        }
        return reservas.get(0).getExpiraEn();
    }

    // Cada minuto se borran las reservas vencidas
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void limpiarVencidas() {
        int borradas = reservaRepositorio.borrarVencidas(LocalDateTime.now());
        if (borradas > 0) {
            log.info("Se liberaron {} reservas vencidas", borradas);
        }
    }
}
