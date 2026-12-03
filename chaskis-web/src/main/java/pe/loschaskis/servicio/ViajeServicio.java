package pe.loschaskis.servicio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import pe.loschaskis.dto.FormularioReprogramacion;
import pe.loschaskis.dto.FormularioViaje;
import pe.loschaskis.dto.ResultadoLoteDto;
import pe.loschaskis.dto.ViajeListadoDto;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Bus;
import pe.loschaskis.modelo.Chofer;
import pe.loschaskis.modelo.Ruta;
import pe.loschaskis.modelo.Servicio;
import pe.loschaskis.modelo.Tarifa;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.modelo.enumeracion.EstadoBus;
import pe.loschaskis.modelo.enumeracion.EstadoViaje;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.BusRepositorio;
import pe.loschaskis.repositorio.ChoferRepositorio;
import pe.loschaskis.repositorio.ReservaTemporalRepositorio;
import pe.loschaskis.repositorio.RutaRepositorio;
import pe.loschaskis.repositorio.ServicioRepositorio;
import pe.loschaskis.repositorio.TarifaRepositorio;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import pe.loschaskis.repositorio.VentaRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;
import pe.loschaskis.util.FormatoUtil;

// Programar, editar, eliminar y reprogramar viajes; valida los choques de bus y de los dos choferes
@Service
public class ViajeServicio {

    private static final Logger log = LoggerFactory.getLogger(ViajeServicio.class);
    private static final int MAXIMO_DIAS_LOTE = 60;
    private static final List<EstadoViaje> PENDIENTES = List.of(EstadoViaje.PROGRAMADO, EstadoViaje.REPROGRAMADO);

    private final ViajeRepositorio viajeRepositorio;
    private final RutaRepositorio rutaRepositorio;
    private final ServicioRepositorio servicioRepositorio;
    private final BusRepositorio busRepositorio;
    private final ChoferRepositorio choferRepositorio;
    private final TarifaRepositorio tarifaRepositorio;
    private final BoletoRepositorio boletoRepositorio;
    private final ReservaTemporalRepositorio reservaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final VentaRepositorio ventaRepositorio;
    private final CorreoServicio correoServicio;
    private final SpringTemplateEngine motorPlantillas;
    private final String urlPublica;

    public ViajeServicio(ViajeRepositorio viajeRepositorio, RutaRepositorio rutaRepositorio,
                         ServicioRepositorio servicioRepositorio, BusRepositorio busRepositorio,
                         ChoferRepositorio choferRepositorio, TarifaRepositorio tarifaRepositorio,
                         BoletoRepositorio boletoRepositorio, ReservaTemporalRepositorio reservaRepositorio,
                         UsuarioRepositorio usuarioRepositorio, VentaRepositorio ventaRepositorio,
                         CorreoServicio correoServicio, SpringTemplateEngine motorPlantillas,
                         @Value("${chaskis.url-publica}") String urlPublica) {
        this.viajeRepositorio = viajeRepositorio;
        this.rutaRepositorio = rutaRepositorio;
        this.servicioRepositorio = servicioRepositorio;
        this.busRepositorio = busRepositorio;
        this.choferRepositorio = choferRepositorio;
        this.tarifaRepositorio = tarifaRepositorio;
        this.boletoRepositorio = boletoRepositorio;
        this.reservaRepositorio = reservaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.ventaRepositorio = ventaRepositorio;
        this.correoServicio = correoServicio;
        this.motorPlantillas = motorPlantillas;
        this.urlPublica = urlPublica;
    }

    // ---------- Consultas ----------

    // Sin fecha se listan todos los viajes
    public Page<ViajeListadoDto> listar(LocalDate fecha, Long rutaId, Long servicioId, EstadoViaje estado,
                                        Pageable pagina) {
        LocalDateTime desde = fecha == null ? LocalDateTime.of(2000, 1, 1, 0, 0) : fecha.atStartOfDay();
        LocalDateTime hasta = fecha == null ? LocalDateTime.of(2100, 1, 1, 0, 0) : fecha.plusDays(1).atStartOfDay();
        return viajeRepositorio.listar(desde, hasta, rutaId, servicioId, estado, LocalDateTime.now(), pagina);
    }

    public Viaje buscar(Long id) {
        return viajeRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese viaje"));
    }

    public boolean tienePasajesOReservas(Long viajeId) {
        return boletoRepositorio.countByViajeId(viajeId) > 0
                || reservaRepositorio.countByViajeIdAndExpiraEnAfter(viajeId, LocalDateTime.now()) > 0;
    }

    public FormularioViaje formularioDe(Long id) {
        Viaje viaje = buscar(id);
        validarEditable(viaje);
        FormularioViaje formulario = new FormularioViaje();
        formulario.setId(viaje.getId());
        formulario.setRutaId(viaje.getRuta().getId());
        formulario.setServicioId(viaje.getServicio().getId());
        formulario.setBusId(viaje.getBus().getId());
        formulario.setChoferPrincipalId(viaje.getChoferPrincipal().getId());
        formulario.setChoferRelevoId(viaje.getChoferRelevo().getId());
        formulario.setSalida(viaje.getSalida());
        return formulario;
    }

    // ---------- Programar (uno o en lote) ----------

    @Transactional
    public ResultadoLoteDto programar(FormularioViaje formulario, Long idCreador) {
        List<LocalDateTime> salidas = new ArrayList<>();
        salidas.add(formulario.getSalida());
        if (formulario.isRepetir()) {
            LocalDate hasta = formulario.getRepetirHasta();
            LocalDate desde = formulario.getSalida().toLocalDate();
            if (hasta == null || hasta.isBefore(desde)) {
                throw new ReglaNegocioExcepcion("Elige hasta qué día se repite el viaje");
            }
            if (desde.plusDays(MAXIMO_DIAS_LOTE).isBefore(hasta)) {
                throw new ReglaNegocioExcepcion("Se pueden programar hasta " + MAXIMO_DIAS_LOTE + " días de una vez");
            }
            LocalTime hora = formulario.getSalida().toLocalTime();
            for (LocalDate dia = desde.plusDays(1); !dia.isAfter(hasta); dia = dia.plusDays(1)) {
                salidas.add(dia.atTime(hora));
            }
        }

        int creados = 0;
        List<String> omitidos = new ArrayList<>();
        for (LocalDateTime salida : salidas) {
            try {
                crearViaje(formulario, salida, idCreador);
                creados++;
            } catch (ReglaNegocioExcepcion e) {
                // Un viaje solo: el error se muestra tal cual; en lote se informa el día
                if (!formulario.isRepetir()) {
                    throw e;
                }
                omitidos.add(FormatoUtil.fecha(salida.toLocalDate()) + ": " + e.getMessage());
            }
        }
        return new ResultadoLoteDto(creados, omitidos);
    }

    private void crearViaje(FormularioViaje formulario, LocalDateTime salida, Long idCreador) {
        if (!salida.isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioExcepcion("La salida debe ser posterior a la fecha y hora actual");
        }
        Ruta ruta = buscarRuta(formulario.getRutaId());
        Servicio servicio = buscarServicio(formulario.getServicioId());
        Tarifa tarifa = buscarTarifa(ruta, servicio);
        LocalDateTime llegada = salida.plusMinutes(tarifa.getDuracionMinutos());
        Bus bus = buscarBus(formulario.getBusId());
        Chofer principal = buscarChofer(formulario.getChoferPrincipalId());
        Chofer relevo = buscarChofer(formulario.getChoferRelevoId());
        validarAsignacion(servicio, bus, principal, relevo, salida, llegada, -1L);

        Viaje viaje = new Viaje();
        viaje.setRuta(ruta);
        viaje.setServicio(servicio);
        viaje.setBus(bus);
        viaje.setChoferPrincipal(principal);
        viaje.setChoferRelevo(relevo);
        viaje.setSalida(salida);
        viaje.setLlegada(llegada);
        viaje.setEstado(EstadoViaje.PROGRAMADO);
        viaje.setCreadoPor(usuarioRepositorio.getReferenceById(idCreador));
        viaje.setCreadoEn(LocalDateTime.now());
        viajeRepositorio.saveAndFlush(viaje);
    }

    // ---------- Editar y eliminar (solo sin pasajes) ----------

    @Transactional
    public void editar(FormularioViaje formulario) {
        Viaje viaje = buscar(formulario.getId());
        validarEditable(viaje);
        if (!formulario.getSalida().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioExcepcion("La salida debe ser posterior a la fecha y hora actual");
        }
        Ruta ruta = buscarRuta(formulario.getRutaId());
        Servicio servicio = buscarServicio(formulario.getServicioId());
        Tarifa tarifa = buscarTarifa(ruta, servicio);
        LocalDateTime llegada = formulario.getSalida().plusMinutes(tarifa.getDuracionMinutos());
        Bus bus = buscarBus(formulario.getBusId());
        Chofer principal = buscarChofer(formulario.getChoferPrincipalId());
        Chofer relevo = buscarChofer(formulario.getChoferRelevoId());
        validarAsignacion(servicio, bus, principal, relevo, formulario.getSalida(), llegada, viaje.getId());

        viaje.setRuta(ruta);
        viaje.setServicio(servicio);
        viaje.setBus(bus);
        viaje.setChoferPrincipal(principal);
        viaje.setChoferRelevo(relevo);
        viaje.setSalida(formulario.getSalida());
        viaje.setLlegada(llegada);
        viajeRepositorio.save(viaje);
    }

    // Eliminación física: solo un viaje programado, sin pasajes vendidos ni reservas vigentes
    @Transactional
    public void eliminar(Long id) {
        Viaje viaje = buscar(id);
        if (viaje.getEstado() != EstadoViaje.PROGRAMADO) {
            throw new ReglaNegocioExcepcion("Solo se elimina un viaje programado. Este viaje ya fue reprogramado, salió o terminó");
        }
        validarEditable(viaje);
        reservaRepositorio.deleteByViajeId(id);
        viajeRepositorio.delete(viaje);
    }

    private void validarEditable(Viaje viaje) {
        if (!PENDIENTES.contains(viaje.getEstado()) || !viaje.getSalida().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioExcepcion("Este viaje ya salió; no se puede modificar");
        }
        if (tienePasajesOReservas(viaje.getId())) {
            throw new ReglaNegocioExcepcion("Este viaje tiene pasajes vendidos o reservas vigentes: solo se puede reprogramar");
        }
    }

    // ---------- Reprogramar ----------

    @Transactional
    public Viaje reprogramar(Long id, FormularioReprogramacion formulario, Long idUsuario) {
        Viaje viaje = buscar(id);
        if (!PENDIENTES.contains(viaje.getEstado()) || viaje.getSalidaReal() != null
                || !viaje.getSalida().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioExcepcion("Solo se reprograma un viaje que no ha salido");
        }
        if (!formulario.getNuevaSalida().isAfter(viaje.getSalida())) {
            throw new ReglaNegocioExcepcion("La nueva salida debe ser posterior a la actual ("
                    + FormatoUtil.fechaHora(viaje.getSalida()) + ")");
        }
        Tarifa tarifa = buscarTarifa(viaje.getRuta(), viaje.getServicio());
        LocalDateTime llegada = formulario.getNuevaSalida().plusMinutes(tarifa.getDuracionMinutos());
        Bus bus = buscarBus(formulario.getBusId());
        Chofer principal = buscarChofer(formulario.getChoferPrincipalId());
        Chofer relevo = buscarChofer(formulario.getChoferRelevoId());
        validarAsignacion(viaje.getServicio(), bus, principal, relevo, formulario.getNuevaSalida(), llegada, viaje.getId());

        // Se conserva siempre la primera salida
        if (viaje.getSalidaOriginal() == null) {
            viaje.setSalidaOriginal(viaje.getSalida());
        }
        viaje.setSalida(formulario.getNuevaSalida());
        viaje.setLlegada(llegada);
        viaje.setBus(bus);
        viaje.setChoferPrincipal(principal);
        viaje.setChoferRelevo(relevo);
        viaje.setMotivoReprogramacion(formulario.getMotivo().trim());
        viaje.setReprogramadoPor(usuarioRepositorio.getReferenceById(idUsuario));
        viaje.setReprogramadoEn(LocalDateTime.now());
        viaje.setEstado(EstadoViaje.REPROGRAMADO);
        return viajeRepositorio.save(viaje);
    }

    // Avisa por correo a cada comprador; no se escribe a cuentas ficticias (@correo-demo.pe). Devuelve cuántos se enviaron
    public int avisarReprogramacion(Long viajeId) {
        Viaje viaje = buscar(viajeId);
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("EEEE d MMM, HH:mm", Locale.forLanguageTag("es-PE"));
        int enviados = 0;
        for (Venta venta : ventaRepositorio.findByViajeId(viajeId)) {
            String correo = venta.getCorreoContacto();
            if (correo == null || correo.toLowerCase().endsWith("@correo-demo.pe")) {
                continue;
            }
            try {
                Context contexto = new Context();
                contexto.setVariable("ruta", viaje.getRuta().getTerminalOrigen().getCiudad() + " → "
                        + viaje.getRuta().getTerminalDestino().getCiudad());
                contexto.setVariable("nuevaSalida", formato.format(viaje.getSalida()));
                contexto.setVariable("motivo", viaje.getMotivoReprogramacion());
                contexto.setVariable("codigo", venta.getCodigo());
                contexto.setVariable("enlace", urlPublica + "/mis-reservas/" + venta.getCodigo());
                correoServicio.enviarHtml(correo, "Tu viaje fue reprogramado",
                        motorPlantillas.process("correo/reprogramacion", contexto));
                enviados++;
            } catch (RuntimeException e) {
                log.warn("No se envió el aviso de reprogramación a {}: {}", correo, e.getMessage());
            }
        }
        return enviados;
    }

    // ---------- Reglas comunes ----------

    // Bus del mismo servicio, operativo y activo; choferes activos, con licencia vigente y distintos; sin choques
    private void validarAsignacion(Servicio servicio, Bus bus, Chofer principal, Chofer relevo,
                                   LocalDateTime salida, LocalDateTime llegada, Long excluir) {
        if (!bus.getServicio().getId().equals(servicio.getId())) {
            throw new ReglaNegocioExcepcion("El bus " + bus.getPlaca() + " no es del servicio "
                    + FormatoUtil.nombreServicio(servicio.getNombre()));
        }
        if (!bus.isActivo() || bus.getEstado() != EstadoBus.OPERATIVO) {
            throw new ReglaNegocioExcepcion("El bus " + bus.getPlaca() + " no está operativo o está inactivo");
        }
        if (principal.getId().equals(relevo.getId())) {
            throw new ReglaNegocioExcepcion("El chofer principal y el de relevo deben ser personas distintas");
        }
        for (Chofer chofer : List.of(principal, relevo)) {
            if (!chofer.isActivo()) {
                throw new ReglaNegocioExcepcion("El chofer " + nombreChofer(chofer) + " está inactivo");
            }
            if (chofer.getLicenciaVence().isBefore(salida.toLocalDate())) {
                throw new ReglaNegocioExcepcion("La licencia de " + nombreChofer(chofer) + " vence el "
                        + FormatoUtil.fecha(chofer.getLicenciaVence()) + ", antes del viaje");
            }
        }

        List<Viaje> choques = viajeRepositorio.buscarChoques(excluir, salida, llegada, bus.getId(),
                principal.getId(), relevo.getId());
        for (Viaje otro : choques) {
            if (otro.getBus().getId().equals(bus.getId())) {
                throw new ReglaNegocioExcepcion("El bus " + bus.getPlaca() + " ya tiene el viaje " + textoViaje(otro)
                        + " al " + FormatoUtil.fechaCorta(otro.getLlegada()) + ". Elige otra hora o asigna otro bus");
            }
        }
        for (Chofer chofer : List.of(principal, relevo)) {
            for (Viaje otro : choques) {
                String papel = null;
                if (otro.getChoferPrincipal().getId().equals(chofer.getId())) {
                    papel = "como principal";
                } else if (otro.getChoferRelevo().getId().equals(chofer.getId())) {
                    papel = "como relevo";
                }
                if (papel != null) {
                    throw new ReglaNegocioExcepcion("El chofer " + nombreChofer(chofer) + " ya está asignado ("
                            + papel + ") al viaje " + textoViaje(otro) + ". Elige otra hora o asigna a otra persona");
                }
            }
        }
    }

    // «LIM → CUS del 24/01 17:00»
    private String textoViaje(Viaje viaje) {
        return viaje.getRuta().getTerminalOrigen().getCodigo() + " → " + viaje.getRuta().getTerminalDestino().getCodigo()
                + " del " + FormatoUtil.fechaCorta(viaje.getSalida());
    }

    private String nombreChofer(Chofer chofer) {
        return FormatoUtil.nombreCorto(chofer.getNombres(), chofer.getApellidos());
    }

    private Ruta buscarRuta(Long id) {
        Ruta ruta = rutaRepositorio.findById(id).orElseThrow(() -> new ReglaNegocioExcepcion("Elige una ruta válida"));
        if (!ruta.isActivo()) {
            throw new ReglaNegocioExcepcion("La ruta " + ruta.getCodigo() + " está inactiva");
        }
        return ruta;
    }

    private Servicio buscarServicio(Long id) {
        Servicio servicio = servicioRepositorio.findById(id)
                .orElseThrow(() -> new ReglaNegocioExcepcion("Elige un servicio válido"));
        if (!servicio.isActivo()) {
            throw new ReglaNegocioExcepcion("El servicio " + FormatoUtil.nombreServicio(servicio.getNombre()) + " está inactivo");
        }
        return servicio;
    }

    private Tarifa buscarTarifa(Ruta ruta, Servicio servicio) {
        return tarifaRepositorio.findByRutaIdAndServicioId(ruta.getId(), servicio.getId())
                .orElseThrow(() -> new ReglaNegocioExcepcion("No hay tarifa para esa ruta y ese servicio"));
    }

    private Bus buscarBus(Long id) {
        return busRepositorio.findById(id).orElseThrow(() -> new ReglaNegocioExcepcion("Elige un bus válido"));
    }

    private Chofer buscarChofer(Long id) {
        return choferRepositorio.findById(id).orElseThrow(() -> new ReglaNegocioExcepcion("Elige un chofer válido"));
    }
}
