package pe.loschaskis.controlador.portal;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.http.HttpSession;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.loschaskis.dto.CompraEnCurso;
import pe.loschaskis.dto.ViajeResultadoDto;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.repositorio.ServicioRepositorio;
import pe.loschaskis.repositorio.TerminalRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;
import pe.loschaskis.servicio.AsientoServicio;
import pe.loschaskis.servicio.ReservaServicio;
import pe.loschaskis.servicio.ViajePublicoServicio;

// A2 Resultados de búsqueda y A3 Selección de asientos
@Controller
public class ViajePortalControlador {

    private final ViajePublicoServicio viajePublicoServicio;
    private final ReservaServicio reservaServicio;
    private final AsientoServicio asientoServicio;
    private final ViajeRepositorio viajeRepositorio;
    private final TerminalRepositorio terminalRepositorio;
    private final ServicioRepositorio servicioRepositorio;

    public ViajePortalControlador(ViajePublicoServicio viajePublicoServicio, ReservaServicio reservaServicio,
                            AsientoServicio asientoServicio, ViajeRepositorio viajeRepositorio,
                            TerminalRepositorio terminalRepositorio, ServicioRepositorio servicioRepositorio) {
        this.viajePublicoServicio = viajePublicoServicio;
        this.reservaServicio = reservaServicio;
        this.asientoServicio = asientoServicio;
        this.viajeRepositorio = viajeRepositorio;
        this.terminalRepositorio = terminalRepositorio;
        this.servicioRepositorio = servicioRepositorio;
    }

    // ---------- A2 Resultados ----------

    @GetMapping("/viajes")
    public String buscar(@RequestParam(required = false) String origen, @RequestParam(required = false) String destino,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                         @RequestParam(required = false) List<Long> servicio,
                         @RequestParam(required = false) List<Integer> horario,
                         @RequestParam(required = false) String orden,
                         Model model, RedirectAttributes redirigir) {
        String error = viajePublicoServicio.validarBusqueda(origen, destino, fecha);
        if (error != null) {
            redirigir.addFlashAttribute("mensajeError", error);
            return "redirect:/?" + parametrosBusqueda(origen, destino, fecha) + "#inicio";
        }
        var terminalOrigen = terminalRepositorio.findByCodigo(origen.toUpperCase());
        var terminalDestino = terminalRepositorio.findByCodigo(destino.toUpperCase());
        if (terminalOrigen.isEmpty() || terminalDestino.isEmpty()) {
            redirigir.addFlashAttribute("mensajeError", "Elige un origen y un destino de la lista");
            return "redirect:/#inicio";
        }
        Set<Long> servicios = servicio == null ? new HashSet<>() : new HashSet<>(servicio);
        Set<Integer> franjas = horario == null ? new HashSet<>() : new HashSet<>(horario);
        List<ViajeResultadoDto> viajes = viajePublicoServicio.buscar(origen, destino, fecha, servicios, franjas, orden);

        model.addAttribute("viajes", viajes);
        model.addAttribute("terminalOrigen", terminalOrigen.get());
        model.addAttribute("terminalDestino", terminalDestino.get());
        model.addAttribute("origen", origen.toUpperCase());
        model.addAttribute("destino", destino.toUpperCase());
        model.addAttribute("fecha", fecha);
        model.addAttribute("fechaAnterior", fecha.isAfter(LocalDate.now()) ? fecha.minusDays(1) : null);
        model.addAttribute("fechaSiguiente", fecha.plusDays(1));
        model.addAttribute("orden", orden == null || orden.isBlank() ? "horario" : orden);
        model.addAttribute("serviciosElegidos", servicios);
        model.addAttribute("franjasElegidas", franjas);
        model.addAttribute("servicios", servicioRepositorio.findByActivoTrue());
        model.addAttribute("hayFiltros", !servicios.isEmpty() || !franjas.isEmpty());
        return "portal/resultados";
    }

    // Parámetros limpios para volver al buscador con lo que se escribió
    private String parametrosBusqueda(String origen, String destino, LocalDate fecha) {
        StringBuilder texto = new StringBuilder();
        if (origen != null && !origen.isBlank()) {
            texto.append("origen=").append(origen.replaceAll("[^A-Za-z]", "")).append('&');
        }
        if (destino != null && !destino.isBlank()) {
            texto.append("destino=").append(destino.replaceAll("[^A-Za-z]", "")).append('&');
        }
        if (fecha != null) {
            texto.append("fecha=").append(fecha);
        }
        return texto.toString();
    }

    // ---------- A3 Asientos ----------

    @GetMapping("/viajes/{id}/asientos")
    public String mostrarAsientos(@PathVariable Long id, HttpSession sesion, Model model, RedirectAttributes redirigir) {
        ViajeResultadoDto resumen;
        try {
            resumen = viajePublicoServicio.resumenParaComprar(id);
        } catch (ReglaNegocioExcepcion e) {
            redirigir.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/";
        }
        Viaje viaje = viajeRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese viaje"));
        // Volver a esta pantalla suelta los asientos que esta sesión tenía apartados
        reservaServicio.liberar(ComprasSesion.compra(sesion));

        model.addAttribute("viaje", viaje);
        model.addAttribute("resumen", resumen);
        model.addAttribute("plano", asientoServicio.plano(viaje));
        model.addAttribute("izquierda", viaje.getServicio().getAsientosIzquierda());
        model.addAttribute("volver", "/viajes?origen=" + resumen.getOrigen() + "&destino=" + resumen.getDestino()
                + "&fecha=" + viaje.getSalida().toLocalDate());
        return "portal/asientos";
    }

    // Aparta los asientos 9 minutos y sigue a los datos de pasajeros
    @PostMapping("/viajes/{id}/asientos")
    public String reservar(@PathVariable Long id, @RequestParam(required = false) List<Integer> asientos,
                           HttpSession sesion, RedirectAttributes redirigir) {
        CompraEnCurso anterior = ComprasSesion.compra(sesion);
        try {
            CompraEnCurso compra = reservaServicio.reservar(id, asientos, anterior);
            sesion.setAttribute(ComprasSesion.COMPRA, compra);
            return "redirect:/compra/pasajeros";
        } catch (ReglaNegocioExcepcion e) {
            redirigir.addFlashAttribute("mensajeError", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirigir.addFlashAttribute("mensajeError", "Uno de los asientos acaba de ser tomado, elige otro");
        }
        return "redirect:/viajes/" + id + "/asientos";
    }
}
