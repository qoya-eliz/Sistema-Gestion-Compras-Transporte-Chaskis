package pe.loschaskis.controlador.admin;

import java.time.LocalDate;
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
import pe.loschaskis.dto.BusListadoDto;
import pe.loschaskis.dto.FormularioBus;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.enumeracion.EstadoBus;
import pe.loschaskis.repositorio.ServicioRepositorio;
import pe.loschaskis.servicio.BusServicio;
import pe.loschaskis.util.FormatoUtil;
import pe.loschaskis.util.GeneradorPdf;

// C3 Buses: patrón /listar, /new, /save, /edit/{id}, /borra/{id} (desactiva) y /activa/{id}
@Controller
@RequestMapping("/admin/buses")
public class BusControlador {

    private final BusServicio busServicio;
    private final ServicioRepositorio servicioRepositorio;

    public BusControlador(BusServicio busServicio, ServicioRepositorio servicioRepositorio) {
        this.busServicio = busServicio;
        this.servicioRepositorio = servicioRepositorio;
    }

    @GetMapping({"", "/listar"})
    public String listar(@RequestParam(required = false) Long servicio, @RequestParam(required = false) EstadoBus estado,
                         @RequestParam(defaultValue = "activos") String activo, @RequestParam(defaultValue = "1") int pagina,
                         HttpServletRequest peticion, Model model) {
        Page<BusListadoDto> buses = busServicio.listar(servicio, estado, FormatoUtil.filtroActivo(activo), FormatoUtil.pagina(pagina));
        model.addAttribute("pagina", buses);
        model.addAttribute("rutaBase", "/admin/buses/listar");
        model.addAttribute("consulta", FormatoUtil.consultaSinPagina(peticion));
        model.addAttribute("servicioId", servicio);
        model.addAttribute("estadoElegido", estado);
        model.addAttribute("activo", activo);
        model.addAttribute("servicios", servicioRepositorio.findAllByOrderById());
        model.addAttribute("estados", EstadoBus.values());
        return "admin/buses/listar";
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPdf(@RequestParam(required = false) Long servicio,
                                              @RequestParam(required = false) EstadoBus estado,
                                              @RequestParam(defaultValue = "activos") String activo,
                                              @AuthenticationPrincipal UsuarioSesion actual) {
        List<BusListadoDto> buses = busServicio.listar(servicio, estado, FormatoUtil.filtroActivo(activo), Pageable.unpaged()).getContent();
        List<String> filtros = new ArrayList<>();
        filtros.add(FormatoUtil.textoActivo(activo));
        if (servicio != null) {
            filtros.add("Servicio: " + servicioRepositorio.findById(servicio)
                    .map(s -> FormatoUtil.nombreServicio(s.getNombre())).orElse(""));
        }
        if (estado != null) {
            filtros.add("Estado: " + estado.getEtiqueta());
        }
        List<List<String>> filas = new ArrayList<>();
        for (BusListadoDto b : buses) {
            filas.add(List.of(b.getPlaca(), FormatoUtil.nombreServicio(b.getServicio()), b.getMarca() + " " + b.getModelo(),
                    String.valueOf(b.getAnio()), String.valueOf(b.getCapacidad()),
                    b.isActivo() ? b.getEstado().getEtiqueta() : "Inactivo"));
        }
        byte[] pdf = new GeneradorPdf("Flota de buses", actual.getNombres() + " " + actual.getApellidos(),
                String.join(" · ", filtros))
                .tabla(null, List.of("Placa", "Servicio", "Marca y modelo", "Año", "Asientos", "Estado"), filas)
                .totales(List.<String[]>of(new String[] {"Buses listados", String.valueOf(buses.size())}))
                .generar();
        return GeneradorPdf.respuesta(pdf, "buses.pdf");
    }

    @GetMapping("/new")
    public String nuevo(Model model) {
        prepararFormulario(model, new FormularioBus());
        return "admin/buses/formulario";
    }

    @GetMapping("/edit/{id}")
    public String editar(@PathVariable Long id, Model model) {
        prepararFormulario(model, busServicio.formularioDe(id));
        return "admin/buses/formulario";
    }

    @PostMapping("/save")
    public String guardar(@Validated @ModelAttribute("formulario") FormularioBus formulario, BindingResult resultado,
                          Model model, RedirectAttributes redirigir) {
        if (!resultado.hasErrors()) {
            try {
                busServicio.guardar(formulario);
                redirigir.addFlashAttribute("mensajeExito", formulario.getId() == null ? "Bus registrado" : "Bus actualizado");
                return "redirect:/admin/buses";
            } catch (ReglaNegocioExcepcion e) {
                model.addAttribute("mensajeError", e.getMessage());
            }
        }
        prepararFormulario(model, formulario);
        return "admin/buses/formulario";
    }

    // Eliminación lógica: el bus queda inactivo
    @PostMapping("/borra/{id}")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirigir) {
        try {
            busServicio.desactivar(id);
            redirigir.addFlashAttribute("mensajeExito", "Bus desactivado");
        } catch (ReglaNegocioExcepcion e) {
            redirigir.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/admin/buses";
    }

    @PostMapping("/activa/{id}")
    public String activar(@PathVariable Long id, RedirectAttributes redirigir) {
        busServicio.activar(id);
        redirigir.addFlashAttribute("mensajeExito", "Bus reactivado");
        return "redirect:/admin/buses?activo=todos";
    }

    private void prepararFormulario(Model model, FormularioBus formulario) {
        model.addAttribute("formulario", formulario);
        model.addAttribute("servicios", servicioRepositorio.findByActivoTrue());
        model.addAttribute("estados", EstadoBus.values());
        model.addAttribute("anioMaximo", LocalDate.now().getYear() + 1);
    }
}
