package pe.loschaskis.servicio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.dto.FormularioRuta;
import pe.loschaskis.dto.FormularioTarifa;
import pe.loschaskis.dto.RutaListadoDto;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Ruta;
import pe.loschaskis.modelo.Servicio;
import pe.loschaskis.modelo.Tarifa;
import pe.loschaskis.modelo.Terminal;
import pe.loschaskis.repositorio.RutaRepositorio;
import pe.loschaskis.repositorio.ServicioRepositorio;
import pe.loschaskis.repositorio.TarifaRepositorio;
import pe.loschaskis.repositorio.TerminalRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;
import pe.loschaskis.util.FormatoUtil;

// Rutas con sus 3 tarifas (una por servicio)
@Service
public class RutaServicio {

    private final RutaRepositorio rutaRepositorio;
    private final TarifaRepositorio tarifaRepositorio;
    private final ServicioRepositorio servicioRepositorio;
    private final TerminalRepositorio terminalRepositorio;
    private final ViajeRepositorio viajeRepositorio;

    public RutaServicio(RutaRepositorio rutaRepositorio, TarifaRepositorio tarifaRepositorio,
                        ServicioRepositorio servicioRepositorio, TerminalRepositorio terminalRepositorio,
                        ViajeRepositorio viajeRepositorio) {
        this.rutaRepositorio = rutaRepositorio;
        this.tarifaRepositorio = tarifaRepositorio;
        this.servicioRepositorio = servicioRepositorio;
        this.terminalRepositorio = terminalRepositorio;
        this.viajeRepositorio = viajeRepositorio;
    }

    public Page<RutaListadoDto> listar(Boolean activo, Pageable pagina) {
        Page<Ruta> rutas = rutaRepositorio.listar(activo, pagina);
        Map<Long, List<Tarifa>> tarifasPorRuta = tarifasDe(rutas.getContent());
        List<RutaListadoDto> filas = rutas.getContent().stream().map(ruta -> {
            String precios = tarifasPorRuta.getOrDefault(ruta.getId(), List.of()).stream()
                    .map(t -> precioCorto(t.getPrecio())).collect(Collectors.joining(" · "));
            return new RutaListadoDto(ruta.getId(), ruta.getCodigo(), ruta.getTerminalOrigen().getCiudad(),
                    ruta.getTerminalDestino().getCiudad(), ruta.getDistanciaKm(), precios.isEmpty() ? "" : "S/ " + precios,
                    ruta.isActivo());
        }).toList();
        return new PageImpl<>(filas, pagina, rutas.getTotalElements());
    }

    // Tarifario completo para el PDF: una fila por ruta, con precio y duración de cada servicio
    public List<List<String>> tarifario(Boolean activo) {
        List<Ruta> rutas = rutaRepositorio.listar(activo, Pageable.unpaged()).getContent();
        Map<Long, List<Tarifa>> tarifasPorRuta = tarifasDe(rutas);
        List<List<String>> filas = new ArrayList<>();
        for (Ruta ruta : rutas) {
            List<String> fila = new ArrayList<>();
            fila.add(ruta.getCodigo());
            fila.add(ruta.getTerminalOrigen().getCiudad() + " → " + ruta.getTerminalDestino().getCiudad());
            fila.add(ruta.getDistanciaKm() + " km");
            for (Tarifa tarifa : tarifasPorRuta.getOrDefault(ruta.getId(), List.of())) {
                fila.add(FormatoUtil.soles(tarifa.getPrecio()) + " · " + FormatoUtil.duracion(tarifa.getDuracionMinutos()));
            }
            fila.add(ruta.isActivo() ? "Activa" : "Inactiva");
            filas.add(fila);
        }
        return filas;
    }

    public Ruta buscar(Long id) {
        return rutaRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe esa ruta"));
    }

    public boolean tieneViajes(Long id) {
        return id != null && viajeRepositorio.existsByRutaId(id);
    }

    // Formulario vacío con una fila de tarifa por servicio
    public FormularioRuta formularioNuevo() {
        FormularioRuta formulario = new FormularioRuta();
        for (Servicio servicio : servicioRepositorio.findAllByOrderById()) {
            FormularioTarifa tarifa = new FormularioTarifa();
            tarifa.setServicioId(servicio.getId());
            formulario.getTarifas().add(tarifa);
        }
        return formulario;
    }

    public FormularioRuta formularioDe(Long id) {
        Ruta ruta = buscar(id);
        FormularioRuta formulario = new FormularioRuta();
        formulario.setId(ruta.getId());
        formulario.setOrigenId(ruta.getTerminalOrigen().getId());
        formulario.setDestinoId(ruta.getTerminalDestino().getId());
        formulario.setDistanciaKm(ruta.getDistanciaKm());
        Map<Long, Tarifa> existentes = new HashMap<>();
        for (Tarifa tarifa : tarifaRepositorio.findByRutaIdOrderByServicioId(id)) {
            existentes.put(tarifa.getServicio().getId(), tarifa);
        }
        for (Servicio servicio : servicioRepositorio.findAllByOrderById()) {
            FormularioTarifa fila = new FormularioTarifa();
            fila.setServicioId(servicio.getId());
            Tarifa tarifa = existentes.get(servicio.getId());
            if (tarifa != null) {
                fila.setPrecio(tarifa.getPrecio());
                fila.setHoras(tarifa.getDuracionMinutos() / 60);
                fila.setMinutos(tarifa.getDuracionMinutos() % 60);
            }
            formulario.getTarifas().add(fila);
        }
        return formulario;
    }

    // Una ruta nueva crea sus tarifas; al editar se actualizan precio y duración
    @Transactional
    public void guardar(FormularioRuta formulario) {
        if (formulario.getOrigenId().equals(formulario.getDestinoId())) {
            throw new ReglaNegocioExcepcion("El origen y el destino deben ser distintos");
        }
        Terminal origen = terminalRepositorio.findById(formulario.getOrigenId())
                .orElseThrow(() -> new ReglaNegocioExcepcion("Elige un origen válido"));
        Terminal destino = terminalRepositorio.findById(formulario.getDestinoId())
                .orElseThrow(() -> new ReglaNegocioExcepcion("Elige un destino válido"));

        Ruta ruta;
        if (formulario.getId() == null) {
            if (!origen.isActivo() || !destino.isActivo()) {
                throw new ReglaNegocioExcepcion("Elige terminales activos");
            }
            if (rutaRepositorio.existsByTerminalOrigenIdAndTerminalDestinoId(origen.getId(), destino.getId())) {
                throw new ReglaNegocioExcepcion("Ya existe la ruta " + origen.getCodigo() + "-" + destino.getCodigo());
            }
            ruta = new Ruta();
            ruta.setActivo(true);
        } else {
            ruta = buscar(formulario.getId());
            boolean cambioTerminales = !ruta.getTerminalOrigen().getId().equals(origen.getId())
                    || !ruta.getTerminalDestino().getId().equals(destino.getId());
            if (cambioTerminales && viajeRepositorio.existsByRutaId(ruta.getId())) {
                throw new ReglaNegocioExcepcion("Esta ruta ya tiene viajes: no se pueden cambiar el origen ni el destino");
            }
            if (cambioTerminales && rutaRepositorio.existsByTerminalOrigenIdAndTerminalDestinoIdAndIdNot(
                    origen.getId(), destino.getId(), ruta.getId())) {
                throw new ReglaNegocioExcepcion("Ya existe la ruta " + origen.getCodigo() + "-" + destino.getCodigo());
            }
        }
        ruta.setTerminalOrigen(origen);
        ruta.setTerminalDestino(destino);
        ruta.setCodigo(origen.getCodigo() + "-" + destino.getCodigo());
        ruta.setDistanciaKm(formulario.getDistanciaKm());
        ruta = rutaRepositorio.save(ruta);

        for (FormularioTarifa fila : formulario.getTarifas()) {
            if (fila.duracionMinutos() <= 0) {
                throw new ReglaNegocioExcepcion("La duración de cada servicio debe ser mayor que cero");
            }
            Servicio servicio = servicioRepositorio.findById(fila.getServicioId())
                    .orElseThrow(() -> new ReglaNegocioExcepcion("Servicio no válido"));
            Tarifa tarifa = tarifaRepositorio.findByRutaIdAndServicioId(ruta.getId(), servicio.getId()).orElseGet(Tarifa::new);
            tarifa.setRuta(ruta);
            tarifa.setServicio(servicio);
            tarifa.setPrecio(fila.getPrecio());
            tarifa.setDuracionMinutos(fila.duracionMinutos());
            tarifa.setActualizadoEn(LocalDateTime.now());
            tarifaRepositorio.save(tarifa);
        }
    }

    @Transactional
    public void desactivar(Long id) {
        Ruta ruta = buscar(id);
        ruta.setActivo(false);
        rutaRepositorio.save(ruta);
    }

    @Transactional
    public void activar(Long id) {
        Ruta ruta = buscar(id);
        ruta.setActivo(true);
        rutaRepositorio.save(ruta);
    }

    private Map<Long, List<Tarifa>> tarifasDe(List<Ruta> rutas) {
        if (rutas.isEmpty()) {
            return Map.of();
        }
        List<Long> ids = rutas.stream().map(Ruta::getId).toList();
        return tarifaRepositorio.findByRutaIdInOrderByServicioId(ids).stream()
                .collect(Collectors.groupingBy(t -> t.getRuta().getId()));
    }

    // 90.00 pasa a «90»; 90.50 queda «90.50»
    private String precioCorto(BigDecimal precio) {
        BigDecimal limpio = precio.stripTrailingZeros();
        return limpio.scale() <= 0 ? limpio.toPlainString() : precio.setScale(2).toPlainString();
    }
}
