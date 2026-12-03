package pe.loschaskis.controlador.admin;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.data.domain.Page;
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
import pe.loschaskis.dto.FormularioRuta;
import pe.loschaskis.dto.RutaListadoDto;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.repositorio.ServicioRepositorio;
import pe.loschaskis.repositorio.TerminalRepositorio;
import pe.loschaskis.servicio.RutaServicio;
import pe.loschaskis.util.FormatoUtil;
import pe.loschaskis.util.GeneradorPdf;

// C5 Rutas y tarifas: cada ruta tiene un precio y una duración por servicio
@Controller
@RequestMapping("/admin/rutas")
public class RutaControlador {

    private final RutaServicio rutaServicio;
    private final TerminalRepositorio terminalRepositorio;
    private final ServicioRepositorio servicioRepositorio;

    public RutaControlador(RutaServicio rutaServicio, TerminalRepositorio terminalRepositorio,
                           ServicioRepositorio servicioRepositorio) {
        this.rutaServicio = rutaServicio;
        this.terminalRepositorio = terminalRepositorio;
        this.servicioRepositorio = servicioRepositorio;
    }

    @GetMapping({"", "/listar"})
    public String listar(@RequestParam(defaultValue = "activos") String activo, @RequestParam(defaultValue = "1") int pagina,
                         HttpServletRequest peticion, Model model) {
        Page<RutaListadoDto> rutas = rutaServicio.listar(FormatoUtil.filtroActivo(activo), FormatoUtil.pagina(pagina));
        model.addAttribute("pagina", rutas);
        model.addAttribute("rutaBase", "/admin/rutas/listar");
        model.addAttribute("consulta", FormatoUtil.consultaSinPagina(peticion));
        model.addAttribute("activo", activo);
        return "admin/rutas/listar";
    }

    // Tarifario: cada ruta con el precio y la duración de cada servicio
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPdf(@RequestParam(defaultValue = "activos") String activo,
                                              @AuthenticationPrincipal UsuarioSesion actual) {
        List<String> columnas = new ArrayList<>(List.of("Ruta", "Trayecto", "Distancia"));
        servicioRepositorio.findAllByOrderById().forEach(s -> columnas.add(FormatoUtil.nombreServicio(s.getNombre())));
        columnas.add("Estado");
        byte[] pdf = new GeneradorPdf("Tarifario de rutas", actual.getNombres() + " " + actual.getApellidos(),
                FormatoUtil.textoActivo(activo))
                .tabla(null, columnas, rutaServicio.tarifario(FormatoUtil.filtroActivo(activo)))
                .generar();
        return GeneradorPdf.respuesta(pdf, "tarifario.pdf");
    }

    // Ficha de la ruta con precio y duración por servicio
    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("ruta", rutaServicio.buscar(id));
        model.addAttribute("formulario", rutaServicio.formularioDe(id));
        model.addAttribute("servicios", servicioRepositorio.findAllByOrderById());
        return "admin/rutas/detalle";
    }

    @GetMapping("/new")
    public String nueva(Model model) {
        prepararFormulario(model, rutaServicio.formularioNuevo());
        return "admin/rutas/formulario";
    }

    @GetMapping("/edit/{id}")
    public String editar(@PathVariable Long id, Model model) {
        prepararFormulario(model, rutaServicio.formularioDe(id));
        return "admin/rutas/formulario";
    }

    @PostMapping("/save")
    public String guardar(@Validated @ModelAttribute("formulario") FormularioRuta formulario, BindingResult resultado,
                          Model model, RedirectAttributes redirigir) {
        if (!resultado.hasErrors()) {
            try {
                rutaServicio.guardar(formulario);
                redirigir.addFlashAttribute("mensajeExito", formulario.getId() == null
                        ? "Ruta creada con sus tarifas" : "Ruta actualizada");
                return "redirect:/admin/rutas";
            } catch (ReglaNegocioExcepcion e) {
                model.addAttribute("mensajeError", e.getMessage());
            }
        }
        prepararFormulario(model, formulario);
        return "admin/rutas/formulario";
    }

    @PostMapping("/borra/{id}")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirigir) {
        rutaServicio.desactivar(id);
        redirigir.addFlashAttribute("mensajeExito", "Ruta desactivada");
        return "redirect:/admin/rutas";
    }

    @PostMapping("/activa/{id}")
    public String activar(@PathVariable Long id, RedirectAttributes redirigir) {
        rutaServicio.activar(id);
        redirigir.addFlashAttribute("mensajeExito", "Ruta reactivada");
        return "redirect:/admin/rutas?activo=todos";
    }

    private void prepararFormulario(Model model, FormularioRuta formulario) {
        model.addAttribute("formulario", formulario);
        model.addAttribute("terminales", terminalRepositorio.findByActivoTrueOrderByCiudad());
        model.addAttribute("servicios", servicioRepositorio.findAllByOrderById());
        // Con viajes registrados el origen y el destino ya no se cambian
        model.addAttribute("conViajes", rutaServicio.tieneViajes(formulario.getId()));
    }
}
