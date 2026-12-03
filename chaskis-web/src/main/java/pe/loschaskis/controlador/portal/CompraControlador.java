package pe.loschaskis.controlador.portal;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.http.HttpSession;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.loschaskis.configuracion.UsuarioSesion;
import pe.loschaskis.dto.CompraEnCurso;
import pe.loschaskis.dto.ConsultaDocumentoDto;
import pe.loschaskis.dto.FormularioPago;
import pe.loschaskis.dto.FormularioPasajeros;
import pe.loschaskis.dto.PasajeroCompra;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.excepcion.ReservaVencidaExcepcion;
import pe.loschaskis.modelo.Servicio;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.modelo.enumeracion.MetodoPago;
import pe.loschaskis.modelo.enumeracion.Rol;
import pe.loschaskis.modelo.enumeracion.TipoComprobante;
import pe.loschaskis.modelo.enumeracion.TipoDocumento;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.ComprobanteRepositorio;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import pe.loschaskis.repositorio.VentaRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;
import pe.loschaskis.servicio.CompraCorreoServicio;
import pe.loschaskis.servicio.CompraServicio;
import pe.loschaskis.servicio.ConsultaDocumentoServicio;
import pe.loschaskis.servicio.ReservaServicio;
import pe.loschaskis.servicio.ViajePublicoServicio;
import pe.loschaskis.util.ValidadorDocumento;

// A4 Pasajeros, A5 Pago y A6 Confirmación
@Controller
@RequestMapping("/compra")
public class CompraControlador {

    private final ReservaServicio reservaServicio;
    private final CompraServicio compraServicio;
    private final CompraCorreoServicio compraCorreoServicio;
    private final ViajePublicoServicio viajePublicoServicio;
    private final ConsultaDocumentoServicio consultaDocumentoServicio;
    private final ViajeRepositorio viajeRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final VentaRepositorio ventaRepositorio;
    private final BoletoRepositorio boletoRepositorio;
    private final ComprobanteRepositorio comprobanteRepositorio;

    public CompraControlador(ReservaServicio reservaServicio, CompraServicio compraServicio,
                             CompraCorreoServicio compraCorreoServicio, ViajePublicoServicio viajePublicoServicio,
                             ConsultaDocumentoServicio consultaDocumentoServicio, ViajeRepositorio viajeRepositorio,
                             UsuarioRepositorio usuarioRepositorio, VentaRepositorio ventaRepositorio,
                             BoletoRepositorio boletoRepositorio, ComprobanteRepositorio comprobanteRepositorio) {
        this.reservaServicio = reservaServicio;
        this.compraServicio = compraServicio;
        this.compraCorreoServicio = compraCorreoServicio;
        this.viajePublicoServicio = viajePublicoServicio;
        this.consultaDocumentoServicio = consultaDocumentoServicio;
        this.viajeRepositorio = viajeRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.ventaRepositorio = ventaRepositorio;
        this.boletoRepositorio = boletoRepositorio;
        this.comprobanteRepositorio = comprobanteRepositorio;
    }

    // Con la reserva vencida, cualquier paso vuelve a elegir asientos
    @ExceptionHandler(ReservaVencidaExcepcion.class)
    public String reservaVencida(ReservaVencidaExcepcion e, HttpSession sesion, RedirectAttributes redirigir) {
        CompraEnCurso compra = ComprasSesion.compra(sesion);
        redirigir.addFlashAttribute("mensajeError", e.getMessage());
        if (compra == null || compra.getViajeId() == null) {
            return "redirect:/";
        }
        return "redirect:/viajes/" + compra.getViajeId() + "/asientos";
    }

    // Una regla de negocio que falla fuera de los formularios: aviso y de vuelta a los asientos
    @ExceptionHandler(ReglaNegocioExcepcion.class)
    public String reglaIncumplida(ReglaNegocioExcepcion e, HttpSession sesion, RedirectAttributes redirigir) {
        return reservaVencida(new ReservaVencidaExcepcion(e.getMessage()), sesion, redirigir);
    }

    // ---------- A4 Pasajeros ----------

    @GetMapping("/pasajeros")
    public String mostrarPasajeros(HttpSession sesion, @AuthenticationPrincipal UsuarioSesion sesionUsuario, Model model) {
        CompraEnCurso compra = exigirCompra(sesion);
        reservaServicio.exigirVigente(compra);
        Usuario cliente = clienteDe(sesionUsuario);

        FormularioPasajeros formulario = new FormularioPasajeros();
        List<PasajeroCompra> pasajeros = new ArrayList<>();
        for (int i = 0; i < compra.getAsientos().size(); i++) {
            pasajeros.add(i < compra.getPasajeros().size() ? compra.getPasajeros().get(i) : new PasajeroCompra());
        }
        formulario.setPasajeros(pasajeros);
        // Los datos de contacto vienen de la compra o de la cuenta
        String correo = compra.getCorreo() != null ? compra.getCorreo() : cliente != null ? cliente.getCorreo() : null;
        formulario.setCorreo(correo);
        formulario.setConfirmarCorreo(correo);
        formulario.setCelular(compra.getCelular() != null ? compra.getCelular() : cliente != null ? cliente.getCelular() : null);
        model.addAttribute("formulario", formulario);
        prepararResumen(model, compra, cliente);
        return "portal/pasajeros";
    }

    @PostMapping("/pasajeros")
    public String guardarPasajeros(@Validated @ModelAttribute("formulario") FormularioPasajeros formulario,
                                   BindingResult resultado, HttpSession sesion,
                                   @AuthenticationPrincipal UsuarioSesion sesionUsuario, Model model) {
        CompraEnCurso compra = exigirCompra(sesion);
        reservaServicio.exigirVigente(compra);

        if (formulario.getPasajeros().size() != compra.getAsientos().size()) {
            throw new ReglaNegocioExcepcion("Los datos no coinciden con tus asientos");
        }
        validarPasajeros(formulario, resultado);
        if (resultado.hasErrors()) {
            prepararResumen(model, compra, clienteDe(sesionUsuario));
            return "portal/pasajeros";
        }
        compra.setPasajeros(new ArrayList<>(formulario.getPasajeros()));
        compra.setCorreo(formulario.getCorreo().trim().toLowerCase());
        compra.setCelular(formulario.getCelular());
        sesion.setAttribute(ComprasSesion.COMPRA, compra);
        return "redirect:/compra/pago";
    }

    // Documento válido, sin repetir y con nombres de RENIEC cuando es DNI
    private void validarPasajeros(FormularioPasajeros formulario, BindingResult resultado) {
        Set<String> vistos = new HashSet<>();
        List<PasajeroCompra> pasajeros = formulario.getPasajeros();
        for (int i = 0; i < pasajeros.size(); i++) {
            PasajeroCompra pasajero = pasajeros.get(i);
            String campo = "pasajeros[" + i + "].numeroDocumento";
            if (pasajero.getTipoDocumento() == null || pasajero.getNumeroDocumento() == null) {
                continue;
            }
            String numero = pasajero.getNumeroDocumento().trim();
            pasajero.setNumeroDocumento(numero);
            if (!ValidadorDocumento.esValido(pasajero.getTipoDocumento(), numero)) {
                resultado.rejectValue(campo, "documento", ValidadorDocumento.mensaje(pasajero.getTipoDocumento()));
            } else if (!vistos.add(pasajero.getTipoDocumento() + numero)) {
                resultado.rejectValue(campo, "repetido", "Este documento ya está en otro asiento de la compra");
            } else if (pasajero.getTipoDocumento() == TipoDocumento.DNI && !resultado.hasFieldErrors(campo)) {
                ConsultaDocumentoDto reniec = consultaDocumentoServicio.consultarDni(numero);
                if (reniec.getEstado() == ConsultaDocumentoDto.Estado.ENCONTRADO) {
                    pasajero.setNombres(reniec.getNombres());
                    pasajero.setApellidos(reniec.getApellidos());
                } else if (reniec.getEstado() == ConsultaDocumentoDto.Estado.NO_ENCONTRADO) {
                    resultado.rejectValue(campo, "reniec", "No encontramos ese DNI, revísalo");
                }
            }
        }
        String correo = formulario.getCorreo();
        if (correo != null && !correo.trim().equalsIgnoreCase(formulario.getConfirmarCorreo() == null ? "" : formulario.getConfirmarCorreo().trim())) {
            resultado.rejectValue("confirmarCorreo", "distinto", "Los correos no coinciden");
        }
    }

    // ---------- A5 Pago ----------

    @GetMapping("/pago")
    public String mostrarPago(HttpSession sesion, @AuthenticationPrincipal UsuarioSesion sesionUsuario, Model model) {
        CompraEnCurso compra = exigirCompra(sesion);
        reservaServicio.exigirVigente(compra);
        if (compra.getPasajeros().size() != compra.getAsientos().size()) {
            return "redirect:/compra/pasajeros";
        }
        FormularioPago formulario = new FormularioPago();
        // La boleta sale por defecto a nombre del primer pasajero
        PasajeroCompra primero = compra.getPasajeros().get(0);
        formulario.setTipoDocumento(primero.getTipoDocumento());
        formulario.setNumeroDocumento(primero.getNumeroDocumento());
        formulario.setNombreCliente(primero.getNombres() + " " + primero.getApellidos());
        model.addAttribute("formulario", formulario);
        prepararResumen(model, compra, clienteDe(sesionUsuario));
        return "portal/pago";
    }

    @PostMapping("/pago")
    public String pagar(@ModelAttribute("formulario") FormularioPago formulario, HttpSession sesion,
                        @AuthenticationPrincipal UsuarioSesion sesionUsuario, Model model,
                        RedirectAttributes redirigir) {
        CompraEnCurso compra = exigirCompra(sesion);
        reservaServicio.exigirVigente(compra);
        try {
            if (formulario.getMetodo() == null) {
                throw new ReglaNegocioExcepcion("Elige un método de pago");
            }
            if (!formulario.isAcepto()) {
                throw new ReglaNegocioExcepcion("Acepta los términos y la política de privacidad para continuar");
            }
            Usuario cliente = clienteDe(sesionUsuario);
            Venta venta = compraServicio.pagar(compra, formulario, cliente == null ? null : cliente.getId());
            return terminarCompra(sesion, venta, redirigir);
        } catch (ReservaVencidaExcepcion e) {
            throw e;
        } catch (ReglaNegocioExcepcion e) {
            model.addAttribute("mensajeError", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            // Otra persona pagó el mismo asiento un instante antes
            redirigir.addFlashAttribute("mensajeError", "Uno de los asientos acaba de ser tomado, elige otro");
            reservaServicio.liberar(compra);
            return "redirect:/viajes/" + compra.getViajeId() + "/asientos";
        }
        prepararResumen(model, compra, clienteDe(sesionUsuario));
        return "portal/pago";
    }

    // La compra pasa a ser de esta sesión y se envía el correo
    private String terminarCompra(HttpSession sesion, Venta venta, RedirectAttributes redirigir) {
        ComprasSesion.agregar(sesion, ComprasSesion.PROPIAS, venta.getCodigo());
        if (venta.getUsuario() == null) {
            sesion.setAttribute(ComprasSesion.VINCULABLE, venta.getCodigo());
        }
        sesion.removeAttribute(ComprasSesion.COMPRA);
        compraCorreoServicio.enviarSinFallar(venta.getId());
        return "redirect:/compra/confirmacion/" + venta.getCodigo();
    }

    // ---------- A6 Confirmación ----------

    @GetMapping("/confirmacion/{codigo}")
    public String mostrarConfirmacion(@PathVariable String codigo, HttpSession sesion,
                                      @AuthenticationPrincipal UsuarioSesion sesionUsuario, Model model,
                                      RedirectAttributes redirigir) {
        Venta venta = ventaRepositorio.findByCodigo(codigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe esa compra"));
        if (!ComprasSesion.puedeVer(sesion, venta, sesionUsuario)) {
            return "redirect:/mis-reservas";
        }
        if (venta.getUsuario() == null) {
            sesion.setAttribute(ComprasSesion.VINCULABLE, venta.getCodigo());
        }
        model.addAttribute("venta", venta);
        model.addAttribute("viaje", venta.getViaje());
        model.addAttribute("boletos", boletoRepositorio.findByVentaIdOrderByNumeroAsiento(venta.getId()));
        model.addAttribute("comprobante", comprobanteRepositorio.findByVentaId(venta.getId()).orElse(null));
        model.addAttribute("correoEnmascarado", ComprasSesion.enmascararCorreo(venta.getCorreoContacto()));
        model.addAttribute("correoEnviado", venta.getCorreoEnviadoEn() != null);
        model.addAttribute("ofrecerCuenta", venta.getUsuario() == null && sesionUsuario == null);
        return "portal/confirmacion";
    }

    // ---------- Apoyo ----------

    private CompraEnCurso exigirCompra(HttpSession sesion) {
        CompraEnCurso compra = ComprasSesion.compra(sesion);
        if (compra == null || compra.getToken() == null) {
            throw new ReservaVencidaExcepcion("No hay una compra en curso. Elige tu viaje y tus asientos");
        }
        return compra;
    }

    // El cliente con sesión, o nulo si no hay sesión o es personal
    private Usuario clienteDe(UsuarioSesion sesionUsuario) {
        if (sesionUsuario == null) {
            return null;
        }
        return usuarioRepositorio.findById(sesionUsuario.getId()).filter(u -> u.getRol() == Rol.CLIENTE).orElse(null);
    }

    // Datos que muestran A4 y A5: viaje, asientos con su posición, total y segundos que quedan
    private void prepararResumen(Model model, CompraEnCurso compra, Usuario cliente) {
        Viaje viaje = viajeRepositorio.findById(compra.getViajeId())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese viaje"));
        var resumen = viajePublicoServicio.resumen(compra.getViajeId());
        List<String> posiciones = new ArrayList<>();
        for (Integer asiento : compra.getAsientos()) {
            posiciones.add(posicion(viaje.getServicio(), asiento));
        }
        long segundos = Math.max(0, Duration.between(LocalDateTime.now(), compra.getExpiraEn()).getSeconds());
        model.addAttribute("compra", compra);
        model.addAttribute("viaje", viaje);
        model.addAttribute("resumen", resumen);
        model.addAttribute("posiciones", posiciones);
        model.addAttribute("total", resumen.getPrecio().multiply(java.math.BigDecimal.valueOf(compra.getAsientos().size())));
        model.addAttribute("segundosRestantes", segundos);
        model.addAttribute("cliente", cliente);
        model.addAttribute("tiposDocumento", TipoDocumento.values());
        model.addAttribute("metodos", MetodoPago.values());
        model.addAttribute("tiposComprobante", TipoComprobante.values());
    }

    // Ventana en los extremos de la fila; el resto da al pasillo
    public static String posicion(Servicio servicio, int numero) {
        int porFila = servicio.getAsientosIzquierda() + servicio.getAsientosDerecha();
        int lugar = (numero - 1) % porFila;
        return lugar == 0 || lugar == porFila - 1 ? "Ventana" : "Pasillo";
    }
}
