package pe.loschaskis.controlador.admin;

import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.loschaskis.configuracion.PropiedadesEmpresa;
import pe.loschaskis.configuracion.UsuarioSesion;
import pe.loschaskis.dto.VentaListadoDto;
import pe.loschaskis.dto.VentaTotalesDto;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.modelo.enumeracion.MetodoPago;
import pe.loschaskis.modelo.enumeracion.TipoComprobante;
import pe.loschaskis.repositorio.RutaRepositorio;
import pe.loschaskis.servicio.VentaServicio;
import pe.loschaskis.util.FormatoUtil;
import pe.loschaskis.util.GeneradorComprobantePdf;
import pe.loschaskis.util.GeneradorPdf;

// C6 Ventas: solo consulta
@Controller
@RequestMapping("/admin/ventas")
public class VentaControlador {

    private final VentaServicio ventaServicio;
    private final RutaRepositorio rutaRepositorio;
    private final PropiedadesEmpresa empresa;

    public VentaControlador(VentaServicio ventaServicio, RutaRepositorio rutaRepositorio, PropiedadesEmpresa empresa) {
        this.ventaServicio = ventaServicio;
        this.rutaRepositorio = rutaRepositorio;
        this.empresa = empresa;
    }

    @GetMapping({"", "/listar"})
    public String listar(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                         @RequestParam(required = false) Long ruta, @RequestParam(required = false) MetodoPago metodo,
                         @RequestParam(required = false) TipoComprobante tipo, @RequestParam(required = false) String documento,
                         @RequestParam(defaultValue = "1") int pagina, HttpServletRequest peticion, Model model) {
        Page<VentaListadoDto> ventas = ventaServicio.listar(desde, hasta, ruta, metodo, tipo, documento, FormatoUtil.pagina(pagina));
        model.addAttribute("pagina", ventas);
        model.addAttribute("totales", ventaServicio.totales(desde, hasta, ruta, metodo, tipo, documento));
        model.addAttribute("rutaBase", "/admin/ventas/listar");
        model.addAttribute("consulta", FormatoUtil.consultaSinPagina(peticion));
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("rutaId", ruta);
        model.addAttribute("metodoElegido", metodo);
        model.addAttribute("tipoElegido", tipo);
        model.addAttribute("documento", documento);
        model.addAttribute("rutas", rutaRepositorio.findAll());
        model.addAttribute("metodos", MetodoPago.values());
        model.addAttribute("tipos", TipoComprobante.values());
        return "admin/ventas/listar";
    }

    // Ventas del filtro, con cantidad, total vendido, subtotal sin IGV e IGV
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPdf(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                              @RequestParam(required = false) Long ruta, @RequestParam(required = false) MetodoPago metodo,
                                              @RequestParam(required = false) TipoComprobante tipo,
                                              @RequestParam(required = false) String documento,
                                              @AuthenticationPrincipal UsuarioSesion actual) {
        List<VentaListadoDto> ventas = ventaServicio.listar(desde, hasta, ruta, metodo, tipo, documento, Pageable.unpaged()).getContent();
        VentaTotalesDto totales = ventaServicio.totales(desde, hasta, ruta, metodo, tipo, documento);
        List<String> filtros = new ArrayList<>();
        filtros.add(desde == null && hasta == null ? "Todas las fechas"
                : "Del " + (desde == null ? "inicio" : FormatoUtil.fecha(desde)) + " al " + (hasta == null ? "hoy" : FormatoUtil.fecha(hasta)));
        if (ruta != null) {
            filtros.add("Ruta: " + rutaRepositorio.findById(ruta).map(r -> r.getCodigo()).orElse(""));
        }
        if (metodo != null) {
            filtros.add("Método: " + metodo.getEtiqueta());
        }
        if (tipo != null) {
            filtros.add("Comprobante: " + tipo.getEtiqueta());
        }
        if (documento != null && !documento.isBlank()) {
            filtros.add("Documento del pasajero: " + documento.trim());
        }
        List<List<String>> filas = new ArrayList<>();
        for (VentaListadoDto v : ventas) {
            filas.add(List.of(v.getCodigo(), FormatoUtil.fechaHora(v.getFecha()), v.getComprador(),
                    v.getRutaCodigo() + " · " + FormatoUtil.fechaCorta(v.getSalida()), String.valueOf(v.getPasajes()),
                    v.getMetodo().getEtiqueta(), v.getComprobante(), FormatoUtil.soles(v.getTotal())));
        }
        byte[] pdf = new GeneradorPdf("Ventas", actual.getNombres() + " " + actual.getApellidos(), String.join(" · ", filtros))
                .tabla(null, List.of("Código", "Fecha", "Comprador", "Viaje", "Pasajes", "Método", "Comprobante", "Total"), filas)
                .totales(List.<String[]>of(new String[] {"Cantidad de ventas", String.valueOf(totales.getCantidad())},
                        new String[] {"Total vendido", FormatoUtil.soles(totales.getTotal())},
                        new String[] {"Subtotal sin IGV", FormatoUtil.soles(totales.getSubtotal())},
                        new String[] {"IGV", FormatoUtil.soles(totales.getIgv())}))
                .generar();
        return GeneradorPdf.respuesta(pdf, "ventas.pdf");
    }

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        Venta venta = ventaServicio.buscar(id);
        model.addAttribute("venta", venta);
        model.addAttribute("boletos", ventaServicio.boletos(id));
        model.addAttribute("comprobante", ventaServicio.comprobante(id));
        return "admin/ventas/detalle";
    }

    // La misma boleta o factura que recibe el cliente
    @GetMapping("/comprobante/{id}")
    public ResponseEntity<byte[]> comprobante(@PathVariable Long id) {
        Venta venta = ventaServicio.buscar(id);
        var comprobante = ventaServicio.comprobante(id);
        byte[] pdf = GeneradorComprobantePdf.generar(venta, comprobante, ventaServicio.boletos(id), empresa);
        return GeneradorPdf.respuesta(pdf, comprobante.getSerie() + "-" + String.format("%06d", comprobante.getNumero()) + ".pdf");
    }

    // Máximo un envío por minuto
    @PostMapping("/reenviar/{id}")
    public String reenviar(@PathVariable Long id, @RequestParam(defaultValue = "listar") String volver,
                           RedirectAttributes redirigir) {
        try {
            ventaServicio.reenviarCorreo(id);
            redirigir.addFlashAttribute("mensajeExito", "Correo reenviado");
        } catch (ReglaNegocioExcepcion e) {
            redirigir.addFlashAttribute("mensajeError", e.getMessage());
        }
        return volver.equals("detalle") ? "redirect:/admin/ventas/ver/" + id : "redirect:/admin/ventas";
    }
}
