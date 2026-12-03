package pe.loschaskis.controlador.portal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.repositorio.ServicioRepositorio;
import pe.loschaskis.repositorio.TarifaRepositorio;
import pe.loschaskis.repositorio.TerminalRepositorio;
import pe.loschaskis.servicio.ContactoServicio;

// A1 Inicio, contacto y páginas informativas (A10)
@Controller
public class InicioControlador {

    private final TerminalRepositorio terminalRepositorio;
    private final ServicioRepositorio servicioRepositorio;
    private final TarifaRepositorio tarifaRepositorio;
    private final ContactoServicio contactoServicio;

    public InicioControlador(TerminalRepositorio terminalRepositorio, ServicioRepositorio servicioRepositorio,
                             TarifaRepositorio tarifaRepositorio, ContactoServicio contactoServicio) {
        this.terminalRepositorio = terminalRepositorio;
        this.servicioRepositorio = servicioRepositorio;
        this.tarifaRepositorio = tarifaRepositorio;
        this.contactoServicio = contactoServicio;
    }

    @GetMapping("/")
    public String mostrarInicio(@RequestParam(required = false) String origen,
                                @RequestParam(required = false) String destino,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                jakarta.servlet.http.HttpSession sesion, Model model) {
        // La sesión se crea antes de dibujar: el formulario de contacto lleva token CSRF
        sesion.getId();
        model.addAttribute("terminales", terminalRepositorio.findByActivoTrueOrderByCiudad());
        model.addAttribute("servicios", servicioRepositorio.findByActivoTrue());
        // Precio «desde» de cada servicio
        Map<Long, BigDecimal> desde = new HashMap<>();
        for (Object[] fila : tarifaRepositorio.precioDesdePorServicio()) {
            desde.put((Long) fila[0], (BigDecimal) fila[1]);
        }
        model.addAttribute("desde", desde);
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("origenElegido", origen);
        model.addAttribute("destinoElegido", destino);
        model.addAttribute("fechaElegida", fecha);
        return "portal/inicio";
    }

    // Reenvía el mensaje por correo; no se guarda en la base de datos
    @PostMapping("/contacto")
    public String enviarContacto(@RequestParam String nombre, @RequestParam String correo,
                                 @RequestParam String asunto, @RequestParam String mensaje,
                                 RedirectAttributes redirigir) {
        String error = contactoServicio.validar(nombre, correo, asunto, mensaje);
        try {
            if (error != null) {
                throw new ReglaNegocioExcepcion(error);
            }
            contactoServicio.enviar(nombre, correo, asunto, mensaje);
        } catch (RuntimeException e) {
            String texto = e instanceof ReglaNegocioExcepcion ? e.getMessage()
                    : "No pudimos enviar tu mensaje. Inténtalo de nuevo en unos minutos";
            redirigir.addFlashAttribute("mensajeContactoError", texto);
            redirigir.addFlashAttribute("contactoNombre", nombre);
            redirigir.addFlashAttribute("contactoCorreo", correo);
            redirigir.addFlashAttribute("contactoAsunto", asunto);
            redirigir.addFlashAttribute("contactoMensaje", mensaje);
            return "redirect:/#contacto";
        }
        redirigir.addFlashAttribute("mensajeContactoExito", "¡Gracias! Recibimos tu mensaje y te responderemos pronto");
        return "redirect:/#contacto";
    }

    @GetMapping("/terminos")
    public String mostrarTerminos() {
        return "portal/terminos";
    }

    @GetMapping("/privacidad")
    public String mostrarPrivacidad() {
        return "portal/privacidad";
    }

    @GetMapping("/preguntas-frecuentes")
    public String mostrarPreguntas() {
        return "portal/preguntas-frecuentes";
    }

    @GetMapping("/libro-reclamaciones")
    public String mostrarLibro(Model model) {
        model.addAttribute("terminales", terminalRepositorio.findByActivoTrueOrderByCiudad());
        return "portal/libro-reclamaciones";
    }
}
