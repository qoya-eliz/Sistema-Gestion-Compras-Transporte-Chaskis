package pe.loschaskis.controlador.admin;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.data.domain.Page;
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
import pe.loschaskis.dto.ChoferListadoDto;
import pe.loschaskis.dto.FormularioChofer;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.enumeracion.CategoriaLicencia;
import pe.loschaskis.servicio.ChoferServicio;
import pe.loschaskis.util.FormatoUtil;
import pe.loschaskis.util.GeneradorPdf;

// C4 Choferes
@Controller
@RequestMapping("/admin/choferes")
public class ChoferControlador {

    private final ChoferServicio choferServicio;

    public ChoferControlador(ChoferServicio choferServicio) {
        this.choferServicio = choferServicio;
    }

    @GetMapping({"", "/listar"})
    public String listar(@RequestParam(defaultValue = "TODAS") String licencia,
                         @RequestParam(defaultValue = "activos") String activo, @RequestParam(defaultValue = "1") int pagina,
                         HttpServletRequest peticion, Model model) {
        Page<ChoferListadoDto> choferes = choferServicio.listar(licencia, FormatoUtil.filtroActivo(activo), FormatoUtil.pagina(pagina));
        model.addAttribute("pagina", choferes);
        model.addAttribute("rutaBase", "/admin/choferes/listar");
        model.addAttribute("consulta", FormatoUtil.consultaSinPagina(peticion));
        model.addAttribute("licencia", licencia);
        model.addAttribute("activo", activo);
        return "admin/choferes/listar";
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPdf(@RequestParam(defaultValue = "TODAS") String licencia,
                                              @RequestParam(defaultValue = "activos") String activo,
                                              @AuthenticationPrincipal UsuarioSesion actual) {
        List<ChoferListadoDto> choferes = choferServicio.listar(licencia, FormatoUtil.filtroActivo(activo), Pageable.unpaged()).getContent();
        List<String> filtros = new ArrayList<>();
        filtros.add(FormatoUtil.textoActivo(activo));
        filtros.add("Licencia: " + switch (licencia) {
            case "VENCIDA" -> "vencida";
            case "POR_VENCER" -> "por vencer (menos de 30 días)";
            case "VIGENTE" -> "vigente";
            default -> "todas";
        });
        List<List<String>> filas = new ArrayList<>();
        for (ChoferListadoDto c : choferes) {
            filas.add(List.of(c.getNombreCompleto(), c.getDni(), c.getCategoria().getEtiqueta(),
                    FormatoUtil.fecha(c.getLicenciaVence()), c.getCelular(), c.isActivo() ? "Activo" : "Inactivo"));
        }
        byte[] pdf = new GeneradorPdf("Choferes", actual.getNombres() + " " + actual.getApellidos(), String.join(" · ", filtros))
                .tabla(null, List.of("Nombre", "DNI", "Licencia", "Vencimiento", "Celular", "Estado"), filas)
                .totales(List.<String[]>of(new String[] {"Choferes listados", String.valueOf(choferes.size())}))
                .generar();
        return GeneradorPdf.respuesta(pdf, "choferes.pdf");
    }

    @GetMapping("/new")
    public String nuevo(Model model) {
        prepararFormulario(model, new FormularioChofer());
        return "admin/choferes/formulario";
    }

    @GetMapping("/edit/{id}")
    public String editar(@PathVariable Long id, Model model) {
        prepararFormulario(model, choferServicio.formularioDe(id));
        return "admin/choferes/formulario";
    }

    @PostMapping("/save")
    public String guardar(@Validated @ModelAttribute("formulario") FormularioChofer formulario, BindingResult resultado,
                          Model model, RedirectAttributes redirigir) {
        if (!resultado.hasErrors()) {
            try {
                choferServicio.guardar(formulario);
                redirigir.addFlashAttribute("mensajeExito", formulario.getId() == null ? "Chofer registrado" : "Chofer actualizado");
                return "redirect:/admin/choferes";
            } catch (ReglaNegocioExcepcion e) {
                model.addAttribute("mensajeError", e.getMessage());
            }
        }
        prepararFormulario(model, formulario);
        return "admin/choferes/formulario";
    }

    @PostMapping("/borra/{id}")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirigir) {
        try {
            choferServicio.desactivar(id);
            redirigir.addFlashAttribute("mensajeExito", "Chofer desactivado");
        } catch (ReglaNegocioExcepcion e) {
            redirigir.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/admin/choferes";
    }

    @PostMapping("/activa/{id}")
    public String activar(@PathVariable Long id, RedirectAttributes redirigir) {
        choferServicio.activar(id);
        redirigir.addFlashAttribute("mensajeExito", "Chofer reactivado");
        return "redirect:/admin/choferes?activo=todos";
    }

    private void prepararFormulario(Model model, FormularioChofer formulario) {
        model.addAttribute("formulario", formulario);
        model.addAttribute("categorias", CategoriaLicencia.values());
    }
}
