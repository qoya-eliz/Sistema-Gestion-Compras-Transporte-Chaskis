package pe.loschaskis.controlador.portal;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.loschaskis.configuracion.PropiedadesEmpresa;
import pe.loschaskis.configuracion.UsuarioSesion;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Comprobante;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.modelo.enumeracion.TipoDocumento;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.ComprobanteRepositorio;
import pe.loschaskis.repositorio.VentaRepositorio;
import pe.loschaskis.servicio.CompraCorreoServicio;
import pe.loschaskis.util.GeneradorComprobantePdf;
import pe.loschaskis.util.PasajesPdf;

// A7 Mis reservas sin cuenta, detalle de la compra y descargas
@Controller
public class ReservaControlador {

    private final VentaRepositorio ventaRepositorio;
    private final BoletoRepositorio boletoRepositorio;
    private final ComprobanteRepositorio comprobanteRepositorio;
    private final CompraCorreoServicio compraCorreoServicio;
    private final PropiedadesEmpresa empresa;

    public ReservaControlador(VentaRepositorio ventaRepositorio, BoletoRepositorio boletoRepositorio,
                              ComprobanteRepositorio comprobanteRepositorio, CompraCorreoServicio compraCorreoServicio,
                              PropiedadesEmpresa empresa) {
        this.ventaRepositorio = ventaRepositorio;
        this.boletoRepositorio = boletoRepositorio;
        this.comprobanteRepositorio = comprobanteRepositorio;
        this.compraCorreoServicio = compraCorreoServicio;
        this.empresa = empresa;
    }

    // ---------- A7a Consulta ----------

    @GetMapping("/mis-reservas")
    public String mostrarConsulta(Model model) {
        model.addAttribute("tiposDocumento", TipoDocumento.values());
        return "portal/mis-reservas";
    }

    @PostMapping("/mis-reservas")
    public String buscar(@RequestParam String codigo, @RequestParam TipoDocumento tipoDocumento,
                         @RequestParam String numeroDocumento, HttpSession sesion, Model model) {
        model.addAttribute("tiposDocumento", TipoDocumento.values());
        model.addAttribute("codigo", codigo);
        model.addAttribute("tipoElegido", tipoDocumento);
        model.addAttribute("numeroDocumento", numeroDocumento);
        if (ComprasSesion.bloqueado(sesion)) {
            model.addAttribute("mensajeError", "Hiciste demasiados intentos. Espera 10 minutos y vuelve a intentarlo");
            return "portal/mis-reservas";
        }
        String codigoLimpio = codigo.replaceAll("\\s", "").toUpperCase();
        var venta = ventaRepositorio.findByCodigo(codigoLimpio);
        // Un solo mensaje: no dice si falló el código o el documento
        if (venta.isEmpty() || boletoRepositorio.contarPasajero(venta.get().getId(), tipoDocumento, numeroDocumento.trim()) == 0) {
            ComprasSesion.registrarFallo(sesion);
            model.addAttribute("noEncontrado", true);
            return "portal/mis-reservas";
        }
        ComprasSesion.agregar(sesion, ComprasSesion.VERIFICADAS, codigoLimpio);
        return "redirect:/mis-reservas/" + codigoLimpio;
    }

    // ---------- A7b Detalle ----------

    @GetMapping("/mis-reservas/{codigo}")
    public String mostrarDetalle(@PathVariable String codigo, HttpSession sesion,
                                 @AuthenticationPrincipal UsuarioSesion sesionUsuario, Model model) {
        Venta venta = buscarVenta(codigo);
        if (!ComprasSesion.puedeVer(sesion, venta, sesionUsuario)) {
            return "redirect:/mis-reservas";
        }
        model.addAttribute("venta", venta);
        model.addAttribute("viaje", venta.getViaje());
        model.addAttribute("boletos", boletoRepositorio.findByVentaIdOrderByNumeroAsiento(venta.getId()));
        model.addAttribute("comprobante", comprobanteRepositorio.findByVentaId(venta.getId()).orElse(null));
        model.addAttribute("estado", ComprasSesion.estado(venta));
        model.addAttribute("yaSalio", ComprasSesion.yaSalio(venta));
        model.addAttribute("correoEnmascarado", ComprasSesion.enmascararCorreo(venta.getCorreoContacto()));
        boolean esDueno = sesionUsuario != null && venta.getUsuario() != null
                && venta.getUsuario().getId().equals(sesionUsuario.getId());
        model.addAttribute("rutaVolver", esDueno ? "/mi-cuenta" : "/mis-reservas");
        return "portal/detalle-compra";
    }

    // ---------- Descargas y reenvío ----------

    @GetMapping("/mis-reservas/{codigo}/pasajes")
    public Object descargarPasajes(@PathVariable String codigo, HttpSession sesion,
                                   @AuthenticationPrincipal UsuarioSesion sesionUsuario, RedirectAttributes redirigir) {
        Venta venta = buscarVenta(codigo);
        if (!ComprasSesion.puedeVer(sesion, venta, sesionUsuario)) {
            return "redirect:/mis-reservas";
        }
        if (ComprasSesion.yaSalio(venta)) {
            redirigir.addFlashAttribute("mensajeError", "Este viaje ya salió: los pasajes ya no se pueden descargar");
            return "redirect:/mis-reservas/" + venta.getCodigo();
        }
        // El PDF se arma ahora, con la hora vigente del viaje
        byte[] pdf = PasajesPdf.generar(venta, boletoRepositorio.findByVentaIdOrderByNumeroAsiento(venta.getId()));
        return adjuntoPdf(pdf, "pasajes-" + venta.getCodigo() + ".pdf");
    }

    @GetMapping("/mis-reservas/{codigo}/comprobante")
    public Object descargarComprobante(@PathVariable String codigo, HttpSession sesion,
                                       @AuthenticationPrincipal UsuarioSesion sesionUsuario) {
        Venta venta = buscarVenta(codigo);
        if (!ComprasSesion.puedeVer(sesion, venta, sesionUsuario)) {
            return "redirect:/mis-reservas";
        }
        Comprobante comprobante = comprobanteRepositorio.findByVentaId(venta.getId())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Esta compra no tiene comprobante"));
        byte[] pdf = GeneradorComprobantePdf.generar(venta, comprobante,
                boletoRepositorio.findByVentaIdOrderByNumeroAsiento(venta.getId()), empresa);
        return adjuntoPdf(pdf, comprobante.getSerie() + "-" + String.format("%06d", comprobante.getNumero()) + ".pdf");
    }

    @PostMapping("/mis-reservas/{codigo}/reenviar")
    public String reenviarCorreo(@PathVariable String codigo, HttpSession sesion,
                                 @AuthenticationPrincipal UsuarioSesion sesionUsuario, RedirectAttributes redirigir,
                                 @RequestParam(required = false) String volver) {
        Venta venta = buscarVenta(codigo);
        if (!ComprasSesion.puedeVer(sesion, venta, sesionUsuario)) {
            return "redirect:/mis-reservas";
        }
        try {
            compraCorreoServicio.reenviar(venta.getCodigo());
            redirigir.addFlashAttribute("mensajeExito", "Reenviamos el correo a " + ComprasSesion.enmascararCorreo(venta.getCorreoContacto()));
        } catch (ReglaNegocioExcepcion e) {
            redirigir.addFlashAttribute("mensajeError", e.getMessage());
        } catch (RuntimeException e) {
            redirigir.addFlashAttribute("mensajeError", "No pudimos enviar el correo. Descarga tus pasajes desde esta página");
        }
        // Se vuelve a la pantalla de donde se pidió
        if ("confirmacion".equals(volver)) {
            return "redirect:/compra/confirmacion/" + venta.getCodigo();
        }
        return "redirect:/mis-reservas/" + venta.getCodigo();
    }

    private Venta buscarVenta(String codigo) {
        return ventaRepositorio.findByCodigo(codigo.replaceAll("\\s", "").toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe esa compra"));
    }

    private ResponseEntity<byte[]> adjuntoPdf(byte[] pdf, String nombre) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
