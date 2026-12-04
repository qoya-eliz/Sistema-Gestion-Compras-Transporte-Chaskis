package pe.loschaskis.controlador.admin;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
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
import pe.loschaskis.dto.FormularioReprogramacion;
import pe.loschaskis.dto.FormularioViaje;
import pe.loschaskis.dto.ResultadoLoteDto;
import pe.loschaskis.dto.ViajeListadoDto;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.Ruta;
import pe.loschaskis.modelo.Servicio;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.modelo.enumeracion.EstadoBus;
import pe.loschaskis.modelo.enumeracion.EstadoViaje;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.BusRepositorio;
import pe.loschaskis.repositorio.ChoferRepositorio;
import pe.loschaskis.repositorio.RutaRepositorio;
import pe.loschaskis.repositorio.ServicioRepositorio;
import pe.loschaskis.servicio.AsientoServicio;
import pe.loschaskis.servicio.ViajeServicio;
import pe.loschaskis.util.FormatoUtil;
import pe.loschaskis.util.GeneradorPdf;

// C2 Viajes: listado, programar (uno o en lote), editar, eliminar, reprogramar y detalle
@Controller
@RequestMapping("/admin/viajes")
public class ViajeControlador {

    private final ViajeServicio viajeServicio;
    private final AsientoServicio asientoServicio;
    private final RutaRepositorio rutaRepositorio;
    private final ServicioRepositorio servicioRepositorio;
    private final BusRepositorio busRepositorio;
    private final ChoferRepositorio choferRepositorio;
    private final BoletoRepositorio boletoRepositorio;

    public ViajeControlador(ViajeServicio viajeServicio, AsientoServicio asientoServicio,
                            RutaRepositorio rutaRepositorio, ServicioRepositorio servicioRepositorio,
                            BusRepositorio busRepositorio, ChoferRepositorio choferRepositorio,
                            BoletoRepositorio boletoRepositorio) {
        this.viajeServicio = viajeServicio;
        this.asientoServicio = asientoServicio;
        this.rutaRepositorio = rutaRepositorio;
        this.servicioRepositorio = servicioRepositorio;
        this.busRepositorio = busRepositorio;
        this.choferRepositorio = choferRepositorio;
        this.boletoRepositorio = boletoRepositorio;
    }

    // ---------- Listado y PDF ----------

    @GetMapping({"", "/listar"})
    public String listar(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                         @RequestParam(required = false) Long ruta, @RequestParam(required = false) Long servicio,
                         @RequestParam(required = false) EstadoViaje estado,
                         @RequestParam(defaultValue = "1") int pagina, HttpServletRequest peticion, Model model) {
        Page<ViajeListadoDto> viajes = viajeServicio.listar(fecha, ruta, servicio, estado, FormatoUtil.pagina(pagina));
        model.addAttribute("pagina", viajes);
        model.addAttribute("rutaBase", "/admin/viajes/listar");
        model.addAttribute("consulta", FormatoUtil.consultaSinPagina(peticion));
        model.addAttribute("fecha", fecha);
        model.addAttribute("rutaId", ruta);
        model.addAttribute("servicioId", servicio);
        model.addAttribute("estadoElegido", estado);
        model.addAttribute("rutas", rutaRepositorio.findAll());
        model.addAttribute("servicios", servicioRepositorio.findAllByOrderById());
        model.addAttribute("estados", EstadoViaje.values());
        return "admin/viajes/listar";
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPdf(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                              @RequestParam(required = false) Long ruta, @RequestParam(required = false) Long servicio,
                                              @RequestParam(required = false) EstadoViaje estado,
                                              @AuthenticationPrincipal UsuarioSesion actual) {
        List<ViajeListadoDto> viajes = viajeServicio.listar(fecha, ruta, servicio, estado, Pageable.unpaged()).getContent();
        List<String> filtros = new ArrayList<>();
        filtros.add(fecha == null ? "Todas las fechas" : "Fecha: " + FormatoUtil.fecha(fecha));
        if (ruta != null) {
            filtros.add("Ruta: " + rutaRepositorio.findById(ruta).map(Ruta::getCodigo).orElse(""));
        }
        if (servicio != null) {
            filtros.add("Servicio: " + servicioRepositorio.findById(servicio)
                    .map(s -> FormatoUtil.nombreServicio(s.getNombre())).orElse(""));
        }
        if (estado != null) {
            filtros.add("Estado: " + estado.getEtiqueta());
        }
        List<List<String>> filas = new ArrayList<>();
        for (ViajeListadoDto v : viajes) {
            filas.add(List.of(FormatoUtil.fechaHora(v.getSalida()), v.getRutaTexto(), v.getServicio(), v.getPlaca(),
                    v.getChoferes(), v.getOcupacion(), v.getEstado().getEtiqueta()));
        }
        byte[] pdf = new GeneradorPdf("Viajes", nombreDe(actual), String.join(" · ", filtros))
                .tabla(null, List.of("Salida", "Ruta", "Servicio", "Bus", "Choferes", "Ocupación", "Estado"), filas)
                .totales(List.<String[]>of(new String[] {"Viajes listados", String.valueOf(viajes.size())}))
                .generar();
        return GeneradorPdf.respuesta(pdf, "viajes.pdf");
    }

    // ---------- Programar y editar ----------

    @GetMapping("/new")
    public String nuevo(Model model) {
        FormularioViaje formulario = new FormularioViaje();
        formulario.setSalida(LocalDateTime.now().plusDays(1).withHour(8).withMinute(0).withSecond(0).withNano(0));
        prepararFormulario(model, formulario);
        return "admin/viajes/formulario";
    }

    @GetMapping("/edit/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirigir) {
        try {
            prepararFormulario(model, viajeServicio.formularioDe(id));
            return "admin/viajes/formulario";
        } catch (ReglaNegocioExcepcion e) {
            redirigir.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/admin/viajes";
        }
    }

    @PostMapping("/save")
    public String guardar(@Validated @ModelAttribute("formulario") FormularioViaje formulario, BindingResult resultado,
                          @AuthenticationPrincipal UsuarioSesion actual, Model model, RedirectAttributes redirigir) {
        if (!resultado.hasErrors()) {
            try {
                if (formulario.getId() == null) {
                    ResultadoLoteDto lote = viajeServicio.programar(formulario, actual.getId());
                    if (lote.getCreados() > 0) {
                        redirigir.addFlashAttribute("mensajeExito", lote.getCreados() == 1
                                ? "Viaje programado" : "Se programaron " + lote.getCreados() + " viajes");
                    }
                    if (!lote.getOmitidos().isEmpty()) {
                        redirigir.addFlashAttribute("mensajeError", "No se crearon " + lote.getOmitidos().size()
                                + " día(s) por choques o datos no válidos → " + String.join(" | ", lote.getOmitidos()));
                    }
                } else {
                    viajeServicio.editar(formulario);
                    redirigir.addFlashAttribute("mensajeExito", "Viaje actualizado");
                }
                return "redirect:/admin/viajes";
            } catch (ReglaNegocioExcepcion e) {
                model.addAttribute("mensajeError", e.getMessage());
            }
        }
        prepararFormulario(model, formulario);
        return "admin/viajes/formulario";
    }

    // Eliminación física: solo sin pasajes ni reservas vigentes
    @PostMapping("/borra/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirigir) {
        try {
            viajeServicio.eliminar(id);
            redirigir.addFlashAttribute("mensajeExito", "Viaje eliminado");
        } catch (ReglaNegocioExcepcion e) {
            redirigir.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/admin/viajes";
    }

    // ---------- Reprogramar ----------

    @GetMapping("/reprogramar/{id}")
    public String reprogramar(@PathVariable Long id, Model model, RedirectAttributes redirigir) {
        Viaje viaje = viajeServicio.buscar(id);
        if (viaje.getSalidaReal() != null || !viaje.getSalida().isAfter(LocalDateTime.now())
                || (viaje.getEstado() != EstadoViaje.PROGRAMADO && viaje.getEstado() != EstadoViaje.REPROGRAMADO)) {
            redirigir.addFlashAttribute("mensajeError", "Solo se reprograma un viaje que no ha salido");
            return "redirect:/admin/viajes/ver/" + id;
        }
        FormularioReprogramacion formulario = new FormularioReprogramacion();
        formulario.setNuevaSalida(viaje.getSalida().plusHours(1));
        formulario.setBusId(viaje.getBus().getId());
        formulario.setChoferPrincipalId(viaje.getChoferPrincipal().getId());
        formulario.setChoferRelevoId(viaje.getChoferRelevo().getId());
        prepararReprogramacion(model, viaje, formulario);
        return "admin/viajes/reprogramar";
    }

    @PostMapping("/reprogramar/{id}")
    public String guardarReprogramacion(@PathVariable Long id,
                                        @Validated @ModelAttribute("formulario") FormularioReprogramacion formulario,
                                        BindingResult resultado, @AuthenticationPrincipal UsuarioSesion actual,
                                        Model model, RedirectAttributes redirigir) {
        if (!resultado.hasErrors()) {
            try {
                viajeServicio.reprogramar(id, formulario, actual.getId());
                int avisados = viajeServicio.avisarReprogramacion(id);
                redirigir.addFlashAttribute("mensajeExito", "Viaje reprogramado. "
                        + (avisados == 0 ? "No hubo correos que enviar" : "Se avisó por correo a " + avisados + " comprador(es)"));
                return "redirect:/admin/viajes/ver/" + id;
            } catch (ReglaNegocioExcepcion e) {
                model.addAttribute("mensajeError", e.getMessage());
            }
        }
        // Se carga después del posible rollback
        prepararReprogramacion(model, viajeServicio.buscar(id), formulario);
        return "admin/viajes/reprogramar";
    }

    // ---------- Detalle y ficha ----------

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        Viaje viaje = viajeServicio.buscar(id);
        model.addAttribute("viaje", viaje);
        model.addAttribute("boletos", boletoRepositorio.findByViajeIdOrderByNumeroAsiento(id));
        model.addAttribute("plano", asientoServicio.plano(viaje));
        model.addAttribute("izquierda", viaje.getServicio().getAsientosIzquierda());
        model.addAttribute("conPasajes", viajeServicio.tienePasajesOReservas(id));
        return "admin/viajes/detalle";
    }

    @GetMapping("/ficha/{id}")
    public ResponseEntity<byte[]> ficha(@PathVariable Long id, @AuthenticationPrincipal UsuarioSesion actual) {
        Viaje viaje = viajeServicio.buscar(id);
        List<Boleto> boletos = boletoRepositorio.findByViajeIdOrderByNumeroAsiento(id);
        List<List<String>> filas = new ArrayList<>();
        for (Boleto b : boletos) {
            filas.add(List.of(b.getCodigo(), String.valueOf(b.getNumeroAsiento()), b.getNombres() + " " + b.getApellidos(),
                    b.getTipoDocumento().getEtiqueta() + " " + b.getNumeroDocumento(), b.getEstadoEmbarque().getEtiqueta()));
        }
        String ruta = viaje.getRuta().getTerminalOrigen().getCiudad() + " → " + viaje.getRuta().getTerminalDestino().getCiudad();
        GeneradorPdf pdf = new GeneradorPdf("Ficha del viaje " + viaje.getRuta().getCodigo(), nombreDe(actual),
                ruta + " · Salida " + FormatoUtil.fechaHora(viaje.getSalida()));
        List<List<String>> datos = new ArrayList<>();
        datos.add(List.of("Servicio", FormatoUtil.nombreServicio(viaje.getServicio().getNombre())));
        datos.add(List.of("Salida / llegada", FormatoUtil.fechaHora(viaje.getSalida()) + " / " + FormatoUtil.fechaHora(viaje.getLlegada())));
        datos.add(List.of("Estado", viaje.getEstado().getEtiqueta()));
        datos.add(List.of("Bus", viaje.getBus().getPlaca() + " · " + viaje.getBus().getMarca() + " " + viaje.getBus().getModelo()));
        datos.add(List.of("Chofer principal", viaje.getChoferPrincipal().getNombres() + " " + viaje.getChoferPrincipal().getApellidos()));
        datos.add(List.of("Chofer de relevo", viaje.getChoferRelevo().getNombres() + " " + viaje.getChoferRelevo().getApellidos()));
        if (viaje.getSalidaOriginal() != null) {
            datos.add(List.of("Salida original", FormatoUtil.fechaHora(viaje.getSalidaOriginal())));
            datos.add(List.of("Motivo", viaje.getMotivoReprogramacion()));
            datos.add(List.of("Reprogramó", viaje.getReprogramadoPor().getNombres() + " " + viaje.getReprogramadoPor().getApellidos()
                    + " · " + FormatoUtil.fechaHora(viaje.getReprogramadoEn())));
        }
        pdf.tabla("Datos del viaje", List.of("Dato", "Valor"), datos);
        pdf.tabla("Pasajeros (" + boletos.size() + " de " + viaje.getServicio().getCapacidad() + " asientos)",
                List.of("Boleto", "Asiento", "Pasajero", "Documento", "Embarque"), filas);
        return GeneradorPdf.respuesta(pdf.generar(), "ficha-viaje-" + id + ".pdf");
    }

    // ---------- Apoyo ----------

    private void prepararFormulario(Model model, FormularioViaje formulario) {
        model.addAttribute("formulario", formulario);
        model.addAttribute("rutas", rutaRepositorio.findByActivoTrueOrderByCodigo());
        model.addAttribute("servicios", servicioRepositorio.findByActivoTrue());
        model.addAttribute("buses", busRepositorio.findByActivoTrueAndEstadoOrderByPlaca(EstadoBus.OPERATIVO));
        model.addAttribute("choferes", choferRepositorio
                .findByActivoTrueAndLicenciaVenceGreaterThanEqualOrderByApellidosAscNombresAsc(LocalDate.now()));
    }

    private void prepararReprogramacion(Model model, Viaje viaje, FormularioReprogramacion formulario) {
        Servicio servicio = viaje.getServicio();
        model.addAttribute("viaje", viaje);
        model.addAttribute("formulario", formulario);
        // Solo buses del mismo servicio
        model.addAttribute("buses", busRepositorio.findByActivoTrueAndEstadoOrderByPlaca(EstadoBus.OPERATIVO).stream()
                .filter(b -> b.getServicio().getId().equals(servicio.getId())).toList());
        model.addAttribute("choferes", choferRepositorio
                .findByActivoTrueAndLicenciaVenceGreaterThanEqualOrderByApellidosAscNombresAsc(LocalDate.now()));
    }

    private String nombreDe(UsuarioSesion actual) {
        return actual.getNombres() + " " + actual.getApellidos();
    }
}
