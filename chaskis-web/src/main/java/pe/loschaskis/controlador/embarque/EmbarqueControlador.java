package pe.loschaskis.controlador.embarque;

import java.time.LocalDate;
import java.util.List;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.Terminal;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.modelo.enumeracion.EstadoEmbarque;
import pe.loschaskis.repositorio.TerminalRepositorio;
import pe.loschaskis.configuracion.UsuarioSesion;
import pe.loschaskis.servicio.EmbarqueServicio;
import pe.loschaskis.util.GeneradorPdf;
import pe.loschaskis.util.ManifiestoPdf;

// Panel del supervisor de embarque
@Controller
public class EmbarqueControlador {

    private static final String TERMINAL_SESION = "terminalEmbarque";

    private final TerminalRepositorio terminalRepositorio;
    private final EmbarqueServicio embarqueServicio;

    public EmbarqueControlador(TerminalRepositorio terminalRepositorio, EmbarqueServicio embarqueServicio) {
        this.terminalRepositorio = terminalRepositorio;
        this.embarqueServicio = embarqueServicio;
    }

    // D1: salidas del día
    @GetMapping("/embarque")
    public String mostrarSalidas(@RequestParam(required = false) String terminal,
                                 @RequestParam(required = false) LocalDate fecha,
                                 HttpSession sesion, Model model) {
        String codigo = elegirTerminal(terminal, sesion);
        LocalDate dia = fecha == null ? LocalDate.now() : fecha;
        List<Viaje> salidas = embarqueServicio.salidas(codigo, dia);
        model.addAttribute("salidas", salidas);
        model.addAttribute("conteos", embarqueServicio.conteos(salidas));
        model.addAttribute("fecha", dia);
        model.addAttribute("esHoy", dia.equals(LocalDate.now()));
        datosBase(model, codigo, "salidas");
        return "embarque/salidas";
    }

    // D2: ficha de una salida
    @GetMapping("/embarque/salidas/{id}")
    public String mostrarFicha(@PathVariable Long id, @RequestParam(defaultValue = "todos") String filtro,
                               HttpSession sesion, Model model) {
        Viaje viaje = embarqueServicio.buscarViaje(id);
        List<Boleto> boletos = embarqueServicio.manifiesto(id);
        String codigo = viaje.getRuta().getTerminalOrigen().getCodigo();
        sesion.setAttribute(TERMINAL_SESION, codigo);
        long abordo = contar(boletos, EstadoEmbarque.ABORDO);
        long ausente = contar(boletos, EstadoEmbarque.AUSENTE);
        long pendiente = contar(boletos, EstadoEmbarque.PENDIENTE);
        // Pendientes primero
        List<Boleto> filas = boletos.stream()
                .filter(b -> filtro.equals("todos") || b.getEstadoEmbarque().name().equalsIgnoreCase(filtroEstado(filtro)))
                .sorted((a, b) -> Integer.compare(prioridad(a), prioridad(b)))
                .toList();
        model.addAttribute("viaje", viaje);
        model.addAttribute("boletos", filas);
        model.addAttribute("plano", embarqueServicio.plano(viaje, boletos));
        model.addAttribute("vendidos", boletos.size());
        model.addAttribute("abordo", abordo);
        model.addAttribute("ausente", ausente);
        model.addAttribute("pendiente", pendiente);
        model.addAttribute("filtro", filtro);
        model.addAttribute("estadoEmbarque", embarqueServicio.estadoEmbarque(viaje));
        model.addAttribute("abierto", embarqueServicio.estaAbierto(viaje));
        datosBase(model, codigo, "ficha");
        return "embarque/ficha";
    }

    @PostMapping("/embarque/salidas/{id}/marcar")
    public String marcar(@PathVariable Long id, @RequestParam Long boletoId, @RequestParam EstadoEmbarque estado,
                         @AuthenticationPrincipal UsuarioSesion usuario, RedirectAttributes mensajes) {
        try {
            embarqueServicio.marcar(id, boletoId, estado, usuario.getId());
        } catch (ReglaNegocioExcepcion e) {
            mensajes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/embarque/salidas/" + id;
    }

    @PostMapping("/embarque/salidas/{id}/codigo")
    public String marcarPorCodigo(@PathVariable Long id, @RequestParam(defaultValue = "") String codigo,
                                  @AuthenticationPrincipal UsuarioSesion usuario, RedirectAttributes mensajes) {
        var resultado = embarqueServicio.marcarPorCodigo(id, codigo, usuario.getId());
        mensajes.addFlashAttribute(resultado.correcto() ? "mensajeExito" : "mensajeError", resultado.mensaje());
        return "redirect:/embarque/salidas/" + id;
    }

    @PostMapping("/embarque/salidas/{id}/salida")
    public String registrarSalida(@PathVariable Long id, @AuthenticationPrincipal UsuarioSesion usuario,
                                  RedirectAttributes mensajes) {
        try {
            int ausentes = embarqueServicio.registrarSalida(id, usuario.getId());
            mensajes.addFlashAttribute("mensajeExito", "Salida registrada. " + ausentes + " pasajero(s) quedaron como Ausente.");
        } catch (ReglaNegocioExcepcion e) {
            mensajes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/embarque/salidas/" + id;
    }

    @GetMapping("/embarque/salidas/{id}/manifiesto")
    public ResponseEntity<byte[]> manifiesto(@PathVariable Long id) {
        Viaje viaje = embarqueServicio.buscarViaje(id);
        byte[] pdf = ManifiestoPdf.generar(viaje, embarqueServicio.manifiesto(id));
        return GeneradorPdf.respuesta(pdf, "manifiesto-" + id + ".pdf");
    }

    // La terminal elegida se recuerda en la sesión
    private String elegirTerminal(String pedida, HttpSession sesion) {
        List<Terminal> terminales = terminalRepositorio.findByActivoTrue();
        String candidato = pedida != null ? pedida : (String) sesion.getAttribute(TERMINAL_SESION);
        String codigo = "LIM";
        for (Terminal t : terminales) {
            if (t.getCodigo().equals(candidato)) {
                codigo = candidato;
            }
        }
        sesion.setAttribute(TERMINAL_SESION, codigo);
        return codigo;
    }

    private void datosBase(Model model, String codigo, String pestana) {
        model.addAttribute("terminales", terminalRepositorio.findByActivoTrue());
        model.addAttribute("terminalElegido", codigo);
        model.addAttribute("pestana", pestana);
    }

    private long contar(List<Boleto> boletos, EstadoEmbarque estado) {
        return boletos.stream().filter(b -> b.getEstadoEmbarque() == estado).count();
    }

    private int prioridad(Boleto b) {
        return b.getEstadoEmbarque() == EstadoEmbarque.PENDIENTE ? 0 : 1;
    }

    private String filtroEstado(String filtro) {
        return switch (filtro) {
            case "pendientes" -> "PENDIENTE";
            case "abordo" -> "ABORDO";
            case "ausentes" -> "AUSENTE";
            default -> "";
        };
    }
}
