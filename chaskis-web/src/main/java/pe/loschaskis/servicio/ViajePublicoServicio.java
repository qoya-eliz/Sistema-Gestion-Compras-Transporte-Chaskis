package pe.loschaskis.servicio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import pe.loschaskis.dto.ViajeResultadoDto;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.modelo.enumeracion.EstadoViaje;
import pe.loschaskis.repositorio.ViajeRepositorio;

// Búsqueda de viajes del portal (A2) y datos de un viaje para comprar
@Service
public class ViajePublicoServicio {

    private static final List<EstadoViaje> VENDIBLES = List.of(EstadoViaje.PROGRAMADO, EstadoViaje.REPROGRAMADO);

    private final ViajeRepositorio viajeRepositorio;

    public ViajePublicoServicio(ViajeRepositorio viajeRepositorio) {
        this.viajeRepositorio = viajeRepositorio;
    }

    // Mensaje de error de la búsqueda, o nulo si es correcta
    public String validarBusqueda(String origen, String destino, LocalDate fecha) {
        if (origen == null || origen.isBlank() || destino == null || destino.isBlank() || fecha == null) {
            return "Elige el origen, el destino y la fecha";
        }
        if (origen.equalsIgnoreCase(destino)) {
            return "El origen y el destino deben ser distintos";
        }
        if (fecha.isBefore(LocalDate.now())) {
            return "La fecha de ida no puede ser anterior a hoy";
        }
        return null;
    }

    // Filtra por servicio y franja horaria en el servidor y ordena
    public List<ViajeResultadoDto> buscar(String origen, String destino, LocalDate fecha, Set<Long> servicios,
                                          Set<Integer> franjas, String orden) {
        List<ViajeResultadoDto> viajes = viajeRepositorio.buscarParaPortal(origen.toUpperCase(), destino.toUpperCase(),
                fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay(), LocalDateTime.now(), VENDIBLES);
        Comparator<ViajeResultadoDto> orden1 = switch (orden == null ? "" : orden) {
            case "precio" -> Comparator.comparing(ViajeResultadoDto::getPrecio).thenComparing(ViajeResultadoDto::getSalida);
            case "rapido" -> Comparator.comparing(ViajeResultadoDto::getDuracionMinutos).thenComparing(ViajeResultadoDto::getSalida);
            default -> Comparator.comparing(ViajeResultadoDto::getSalida);
        };
        return viajes.stream()
                .filter(v -> servicios.isEmpty() || servicios.contains(v.getServicioId()))
                .filter(v -> franjas.isEmpty() || franjas.contains(v.getFranja()))
                .sorted(orden1)
                .toList();
    }

    // Resumen de un viaje que todavía se puede comprar
    public ViajeResultadoDto resumenParaComprar(Long id) {
        ViajeResultadoDto resumen = resumen(id);
        Viaje viaje = viajeRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese viaje"));
        if (!seVende(viaje)) {
            throw new ReglaNegocioExcepcion("Ese viaje ya salió. Busca otra salida");
        }
        return resumen;
    }

    public ViajeResultadoDto resumen(Long id) {
        return viajeRepositorio.resumenPorId(id, LocalDateTime.now())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese viaje"));
    }

    // Se vende hasta la hora de salida (decisión 11)
    public boolean seVende(Viaje viaje) {
        return viaje.getSalidaReal() == null && viaje.getSalida().isAfter(LocalDateTime.now())
                && VENDIBLES.contains(viaje.getEstado());
    }
}
