package pe.loschaskis.servicio;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.dto.FormularioServicio;
import pe.loschaskis.dto.FormularioTerminal;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Servicio;
import pe.loschaskis.modelo.Terminal;
import pe.loschaskis.repositorio.BusRepositorio;
import pe.loschaskis.repositorio.ServicioRepositorio;
import pe.loschaskis.repositorio.TerminalRepositorio;

// Configuración: terminales y servicios
@Service
public class ConfiguracionServicio {

    private final TerminalRepositorio terminalRepositorio;
    private final ServicioRepositorio servicioRepositorio;
    private final BusRepositorio busRepositorio;

    public ConfiguracionServicio(TerminalRepositorio terminalRepositorio, ServicioRepositorio servicioRepositorio,
                                 BusRepositorio busRepositorio) {
        this.terminalRepositorio = terminalRepositorio;
        this.servicioRepositorio = servicioRepositorio;
        this.busRepositorio = busRepositorio;
    }

    // ---------- Terminales ----------

    public Page<Terminal> listarTerminales(Boolean activo, Pageable pagina) {
        return terminalRepositorio.listar(activo, pagina);
    }

    public Terminal buscarTerminal(Long id) {
        return terminalRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese terminal"));
    }

    public FormularioTerminal formularioTerminal(Long id) {
        Terminal terminal = buscarTerminal(id);
        FormularioTerminal formulario = new FormularioTerminal();
        formulario.setId(terminal.getId());
        formulario.setCodigo(terminal.getCodigo());
        formulario.setNombre(terminal.getNombre());
        formulario.setCiudad(terminal.getCiudad());
        formulario.setDireccion(terminal.getDireccion());
        formulario.setHorario(terminal.getHorario());
        formulario.setTelefono(terminal.getTelefono());
        formulario.setFoto(terminal.getFoto());
        return formulario;
    }

    @Transactional
    public void guardarTerminal(FormularioTerminal formulario) {
        boolean repetido = formulario.getId() == null
                ? terminalRepositorio.existsByCodigo(formulario.getCodigo())
                : terminalRepositorio.existsByCodigoAndIdNot(formulario.getCodigo(), formulario.getId());
        if (repetido) {
            throw new ReglaNegocioExcepcion("Ya existe un terminal con el código " + formulario.getCodigo());
        }
        Terminal terminal = formulario.getId() == null ? new Terminal() : buscarTerminal(formulario.getId());
        terminal.setCodigo(formulario.getCodigo());
        terminal.setNombre(formulario.getNombre().trim());
        terminal.setCiudad(formulario.getCiudad().trim());
        terminal.setDireccion(formulario.getDireccion().trim());
        terminal.setHorario(formulario.getHorario().trim());
        terminal.setTelefono(formulario.getTelefono().trim());
        terminal.setFoto(formulario.getFoto() == null || formulario.getFoto().isBlank() ? null : formulario.getFoto().trim());
        if (terminal.getId() == null) {
            terminal.setActivo(true);
        }
        terminalRepositorio.save(terminal);
    }

    @Transactional
    public void cambiarEstadoTerminal(Long id, boolean activo) {
        Terminal terminal = buscarTerminal(id);
        terminal.setActivo(activo);
        terminalRepositorio.save(terminal);
    }

    // ---------- Servicios ----------

    public Page<Servicio> listarServicios(Boolean activo, Pageable pagina) {
        return servicioRepositorio.listar(activo, pagina);
    }

    public Servicio buscarServicio(Long id) {
        return servicioRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese servicio"));
    }

    public boolean tieneBuses(Long id) {
        return id != null && busRepositorio.existsByServicioId(id);
    }

    public FormularioServicio formularioServicio(Long id) {
        Servicio servicio = buscarServicio(id);
        FormularioServicio formulario = new FormularioServicio();
        formulario.setId(servicio.getId());
        formulario.setNombre(servicio.getNombre());
        formulario.setAnguloAsiento(servicio.getAnguloAsiento());
        formulario.setTipoAsiento(servicio.getTipoAsiento());
        formulario.setFilas(servicio.getFilas());
        formulario.setAsientosIzquierda(servicio.getAsientosIzquierda());
        formulario.setAsientosDerecha(servicio.getAsientosDerecha());
        formulario.setIncluye(servicio.getIncluye());
        formulario.setDescripcion(servicio.getDescripcion());
        formulario.setFoto(servicio.getFoto());
        return formulario;
    }

    // La capacidad se calcula; filas y asientos no cambian si ya hay buses de este servicio
    @Transactional
    public void guardarServicio(FormularioServicio formulario) {
        Servicio servicio = buscarServicio(formulario.getId());
        boolean cambiaPlano = !servicio.getFilas().equals(formulario.getFilas())
                || !servicio.getAsientosIzquierda().equals(formulario.getAsientosIzquierda())
                || !servicio.getAsientosDerecha().equals(formulario.getAsientosDerecha());
        if (cambiaPlano && busRepositorio.existsByServicioId(servicio.getId())) {
            throw new ReglaNegocioExcepcion("Ya hay buses de este servicio: las filas y los asientos no se pueden cambiar");
        }
        servicio.setAnguloAsiento(formulario.getAnguloAsiento());
        servicio.setTipoAsiento(formulario.getTipoAsiento().trim());
        servicio.setFilas(formulario.getFilas());
        servicio.setAsientosIzquierda(formulario.getAsientosIzquierda());
        servicio.setAsientosDerecha(formulario.getAsientosDerecha());
        servicio.setCapacidad(formulario.capacidadCalculada());
        servicio.setIncluye(formulario.getIncluye().trim());
        servicio.setDescripcion(formulario.getDescripcion() == null || formulario.getDescripcion().isBlank()
                ? null : formulario.getDescripcion().trim());
        servicio.setFoto(formulario.getFoto() == null || formulario.getFoto().isBlank() ? null : formulario.getFoto().trim());
        servicioRepositorio.save(servicio);
    }

    @Transactional
    public void cambiarEstadoServicio(Long id, boolean activo) {
        Servicio servicio = buscarServicio(id);
        servicio.setActivo(activo);
        servicioRepositorio.save(servicio);
    }
}
