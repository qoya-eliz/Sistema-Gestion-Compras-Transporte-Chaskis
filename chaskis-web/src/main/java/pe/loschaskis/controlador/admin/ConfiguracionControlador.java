package pe.loschaskis.controlador.admin;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.loschaskis.configuracion.UsuarioSesion;
import pe.loschaskis.dto.FormularioServicio;
import pe.loschaskis.dto.FormularioTerminal;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Servicio;
import pe.loschaskis.modelo.Terminal;
import pe.loschaskis.servicio.ConfiguracionServicio;
import pe.loschaskis.util.FormatoUtil;
import pe.loschaskis.util.GeneradorPdf;

// C9 Configuración: pestañas Terminales y Servicios
@Controller
@RequestMapping("/admin/configuracion")
public class ConfiguracionControlador {

    private final ConfiguracionServicio configuracionServicio;

    public ConfiguracionControlador(ConfiguracionServicio configuracionServicio) {
        this.configuracionServicio = configuracionServicio;
    }

    @GetMapping({"", "/listar"})
    public String listar(@RequestParam(defaultValue = "terminales") String pestana,
                         @RequestParam(defaultValue = "activos") String activo, @RequestParam(defaultValue = "1") int pagina,
                         HttpServletRequest peticion, Model model) {
        boolean enServicios = pestana.equals("servicios");
        model.addAttribute("pestana", enServicios ? "servicios" : "terminales");
        model.addAttribute("activo", activo);
        model.addAttribute("rutaBase", "/admin/configuracion/listar");
        model.addAttribute("consulta", FormatoUtil.consultaSinPagina(peticion));
        if (enServicios) {
            model.addAttribute("pagina", configuracionServicio.listarServicios(FormatoUtil.filtroActivo(activo), FormatoUtil.pagina(pagina)));
        } else {
            model.addAttribute("pagina", configuracionServicio.listarTerminales(FormatoUtil.filtroActivo(activo), FormatoUtil.pagina(pagina)));
        }
        return "admin/configuracion/listar";
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPdf(@RequestParam(defaultValue = "terminales") String pestana,
                                              @RequestParam(defaultValue = "activos") String activo,
                                              @AuthenticationPrincipal UsuarioSesion actual) {
        String quien = actual.getNombres() + " " + actual.getApellidos();
        List<List<String>> filas = new ArrayList<>();
        if (pestana.equals("servicios")) {
            for (Servicio s : configuracionServicio.listarServicios(FormatoUtil.filtroActivo(activo), Pageable.unpaged()).getContent()) {
                filas.add(List.of(FormatoUtil.nombreServicio(s.getNombre()), s.getTipoAsiento() + " " + s.getAnguloAsiento() + "°",
                        s.getFilas() + " filas · " + s.getAsientosIzquierda() + "+" + s.getAsientosDerecha(),
                        String.valueOf(s.getCapacidad()), s.getIncluye(), s.isActivo() ? "Activo" : "Inactivo"));
            }
            byte[] pdf = new GeneradorPdf("Servicios", quien, FormatoUtil.textoActivo(activo))
                    .tabla(null, List.of("Servicio", "Asiento", "Plano", "Capacidad", "Incluye", "Estado"), filas).generar();
            return GeneradorPdf.respuesta(pdf, "servicios.pdf");
        }
        for (Terminal t : configuracionServicio.listarTerminales(FormatoUtil.filtroActivo(activo), Pageable.unpaged()).getContent()) {
            filas.add(List.of(t.getCodigo(), t.getNombre(), t.getCiudad(), t.getDireccion(), t.getHorario(), t.getTelefono(),
                    t.isActivo() ? "Activo" : "Inactivo"));
        }
        byte[] pdf = new GeneradorPdf("Terminales", quien, FormatoUtil.textoActivo(activo))
                .tabla(null, List.of("Código", "Nombre", "Ciudad", "Dirección", "Horario", "Teléfono", "Estado"), filas).generar();
        return GeneradorPdf.respuesta(pdf, "terminales.pdf");
    }

    // ---------- Terminales ----------

    @GetMapping("/terminal/new")
    public String nuevoTerminal(Model model) {
        model.addAttribute("formulario", new FormularioTerminal());
        return "admin/configuracion/formulario-terminal";
    }

    @GetMapping("/terminal/edit/{id}")
    public String editarTerminal(@PathVariable Long id, Model model) {
        model.addAttribute("formulario", configuracionServicio.formularioTerminal(id));
        return "admin/configuracion/formulario-terminal";
    }

    @PostMapping("/terminal/save")
    public String guardarTerminal(@Validated @ModelAttribute("formulario") FormularioTerminal formulario,
                                  BindingResult resultado, Model model, RedirectAttributes redirigir) {
        if (!resultado.hasErrors()) {
            try {
                configuracionServicio.guardarTerminal(formulario);
                redirigir.addFlashAttribute("mensajeExito", formulario.getId() == null ? "Terminal registrado" : "Terminal actualizado");
                return "redirect:/admin/configuracion?pestana=terminales";
            } catch (ReglaNegocioExcepcion e) {
                model.addAttribute("mensajeError", e.getMessage());
            }
        }
        return "admin/configuracion/formulario-terminal";
    }

    @PostMapping("/terminal/borra/{id}")
    public String desactivarTerminal(@PathVariable Long id, RedirectAttributes redirigir) {
        configuracionServicio.cambiarEstadoTerminal(id, false);
        redirigir.addFlashAttribute("mensajeExito", "Terminal desactivado");
        return "redirect:/admin/configuracion?pestana=terminales";
    }

    @PostMapping("/terminal/activa/{id}")
    public String activarTerminal(@PathVariable Long id, RedirectAttributes redirigir) {
        configuracionServicio.cambiarEstadoTerminal(id, true);
        redirigir.addFlashAttribute("mensajeExito", "Terminal reactivado");
        return "redirect:/admin/configuracion?pestana=terminales&activo=todos";
    }

    // ---------- Servicios ----------

    @GetMapping("/servicio/edit/{id}")
    public String editarServicio(@PathVariable Long id, Model model) {
        prepararServicio(model, configuracionServicio.formularioServicio(id));
        return "admin/configuracion/formulario-servicio";
    }

    @PostMapping("/servicio/save")
    public String guardarServicio(@Validated @ModelAttribute("formulario") FormularioServicio formulario,
                                  BindingResult resultado, Model model, RedirectAttributes redirigir) {
        if (!resultado.hasErrors()) {
            try {
                configuracionServicio.guardarServicio(formulario);
                redirigir.addFlashAttribute("mensajeExito", "Servicio actualizado");
                return "redirect:/admin/configuracion?pestana=servicios";
            } catch (ReglaNegocioExcepcion e) {
                model.addAttribute("mensajeError", e.getMessage());
            }
        }
        prepararServicio(model, formulario);
        return "admin/configuracion/formulario-servicio";
    }

    @PostMapping("/servicio/borra/{id}")
    public String desactivarServicio(@PathVariable Long id, RedirectAttributes redirigir) {
        configuracionServicio.cambiarEstadoServicio(id, false);
        redirigir.addFlashAttribute("mensajeExito", "Servicio desactivado");
        return "redirect:/admin/configuracion?pestana=servicios";
    }

    @PostMapping("/servicio/activa/{id}")
    public String activarServicio(@PathVariable Long id, RedirectAttributes redirigir) {
        configuracionServicio.cambiarEstadoServicio(id, true);
        redirigir.addFlashAttribute("mensajeExito", "Servicio reactivado");
        return "redirect:/admin/configuracion?pestana=servicios&activo=todos";
    }

    // Los asientos no se editan si ya hay buses de ese servicio
    private void prepararServicio(Model model, FormularioServicio formulario) {
        model.addAttribute("formulario", formulario);
        model.addAttribute("conBuses", configuracionServicio.tieneBuses(formulario.getId()));
    }
}
