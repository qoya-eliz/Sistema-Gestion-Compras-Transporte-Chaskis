package pe.loschaskis.servicio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.dto.BusListadoDto;
import pe.loschaskis.dto.FormularioBus;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Bus;
import pe.loschaskis.modelo.Servicio;
import pe.loschaskis.modelo.enumeracion.EstadoBus;
import pe.loschaskis.modelo.enumeracion.EstadoViaje;
import pe.loschaskis.repositorio.BusRepositorio;
import pe.loschaskis.repositorio.ServicioRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;

// Flota de buses: lo usan el panel y, más adelante, la API
@Service
public class BusServicio {

    private static final List<EstadoViaje> PENDIENTES = List.of(EstadoViaje.PROGRAMADO, EstadoViaje.REPROGRAMADO);

    private final BusRepositorio busRepositorio;
    private final ServicioRepositorio servicioRepositorio;
    private final ViajeRepositorio viajeRepositorio;

    public BusServicio(BusRepositorio busRepositorio, ServicioRepositorio servicioRepositorio,
                       ViajeRepositorio viajeRepositorio) {
        this.busRepositorio = busRepositorio;
        this.servicioRepositorio = servicioRepositorio;
        this.viajeRepositorio = viajeRepositorio;
    }

    public Page<BusListadoDto> listar(Long servicioId, EstadoBus estado, Boolean activo, Pageable pagina) {
        return busRepositorio.listar(servicioId, estado, activo, pagina);
    }

    public Bus buscar(Long id) {
        return busRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese bus"));
    }

    // Para la API: busca por placa
    public Bus buscarPorPlaca(String placa) {
        return busRepositorio.findByPlaca(placa.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe un bus con la placa " + placa));
    }

    public FormularioBus formularioDe(Long id) {
        Bus bus = buscar(id);
        FormularioBus formulario = new FormularioBus();
        formulario.setId(bus.getId());
        formulario.setPlaca(bus.getPlaca());
        formulario.setServicioId(bus.getServicio().getId());
        formulario.setMarca(bus.getMarca());
        formulario.setModelo(bus.getModelo());
        formulario.setAnio(bus.getAnio());
        formulario.setEstado(bus.getEstado());
        return formulario;
    }

    @Transactional
    public Bus guardar(FormularioBus formulario) {
        String placa = formulario.getPlaca().trim().toUpperCase();
        int anioMaximo = LocalDate.now().getYear() + 1;
        if (formulario.getAnio() < 2010 || formulario.getAnio() > anioMaximo) {
            throw new ReglaNegocioExcepcion("El año debe estar entre 2010 y " + anioMaximo);
        }
        boolean repetida = formulario.getId() == null
                ? busRepositorio.existsByPlaca(placa)
                : busRepositorio.existsByPlacaAndIdNot(placa, formulario.getId());
        if (repetida) {
            throw new ReglaNegocioExcepcion("Ya existe un bus con la placa " + placa);
        }
        Servicio servicio = servicioRepositorio.findById(formulario.getServicioId())
                .orElseThrow(() -> new ReglaNegocioExcepcion("Elige un servicio válido"));

        Bus bus = formulario.getId() == null ? new Bus() : buscar(formulario.getId());
        // Cambiar de servicio cambia el plano: no se permite si el bus ya tiene viajes
        if (bus.getId() != null && !bus.getServicio().getId().equals(servicio.getId())
                && viajeRepositorio.existsByBusId(bus.getId())) {
            throw new ReglaNegocioExcepcion("Este bus ya tiene viajes: no se puede cambiar su servicio");
        }
        bus.setPlaca(placa);
        bus.setServicio(servicio);
        bus.setMarca(formulario.getMarca().trim());
        bus.setModelo(formulario.getModelo().trim());
        bus.setAnio(formulario.getAnio());
        bus.setEstado(formulario.getEstado());
        if (bus.getId() == null) {
            bus.setActivo(true);
        }
        return busRepositorio.save(bus);
    }

    // Eliminación lógica: no se desactiva un bus con viajes futuros
    @Transactional
    public void desactivar(Long id) {
        Bus bus = buscar(id);
        long futuros = viajeRepositorio.contarFuturosDeBus(id, LocalDateTime.now(), PENDIENTES);
        if (futuros > 0) {
            throw new ReglaNegocioExcepcion("Este bus tiene " + futuros + (futuros == 1 ? " viaje programado" : " viajes programados")
                    + ". Reasígnalos antes de desactivarlo.");
        }
        bus.setActivo(false);
        busRepositorio.save(bus);
    }

    @Transactional
    public void activar(Long id) {
        Bus bus = buscar(id);
        bus.setActivo(true);
        busRepositorio.save(bus);
    }
}
