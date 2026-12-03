package pe.loschaskis.controlador.acceso;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.loschaskis.dto.FormularioContrasena;
import pe.loschaskis.dto.FormularioRegistro;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.modelo.enumeracion.TipoToken;
import pe.loschaskis.servicio.CuentaServicio;
import pe.loschaskis.servicio.UsuarioDetallesServicio;
import pe.loschaskis.util.ValidadorDocumento;

// Ingreso, registro, recuperar contraseña, activar cuenta y acceso denegado
@Controller
public class AccesoControlador {

    private final CuentaServicio cuentaServicio;
    private final UsuarioDetallesServicio usuarioDetallesServicio;
    private final HttpSessionSecurityContextRepository repositorioContexto = new HttpSessionSecurityContextRepository();
    private final HttpSessionRequestCache cacheSolicitud = new HttpSessionRequestCache();

    public AccesoControlador(CuentaServicio cuentaServicio, UsuarioDetallesServicio usuarioDetallesServicio) {
        this.cuentaServicio = cuentaServicio;
        this.usuarioDetallesServicio = usuarioDetallesServicio;
    }

    // ---------- B1 Iniciar sesión ----------

    @GetMapping("/login")
    public String mostrarIngreso(@RequestParam(required = false) String destino, Model model) {
        model.addAttribute("destino", rutaSegura(destino));
        return "acceso/ingreso";
    }

    // ---------- B5 Crear cuenta ----------

    @GetMapping("/registro")
    public String mostrarRegistro(@RequestParam(required = false) String correo,
                                  @RequestParam(required = false) String destino, Model model) {
        FormularioRegistro formulario = new FormularioRegistro();
        formulario.setCorreo(correo);
        model.addAttribute("formulario", formulario);
        model.addAttribute("destino", rutaSegura(destino));
        return "acceso/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Validated @ModelAttribute("formulario") FormularioRegistro formulario,
                            BindingResult resultado, @RequestParam(required = false) String destino,
                            HttpServletRequest peticion, HttpServletResponse respuesta, Model model,
                            RedirectAttributes redirigir) throws IOException {
        model.addAttribute("destino", rutaSegura(destino));
        if (resultado.hasErrors()) {
            return "acceso/registro";
        }
        Usuario usuario;
        try {
            usuario = cuentaServicio.registrarCliente(formulario);
        } catch (ReglaNegocioExcepcion e) {
            model.addAttribute("mensajeError", e.getMessage());
            return "acceso/registro";
        }

        // Si acaba de comprar sin cuenta, esa compra pasa a la cuenta nueva
        jakarta.servlet.http.HttpSession sesionActual = peticion.getSession(false);
        if (sesionActual != null && sesionActual.getAttribute("compraVinculable") != null) {
            cuentaServicio.vincularCompra(usuario, (String) sesionActual.getAttribute("compraVinculable"));
            sesionActual.removeAttribute("compraVinculable");
        }
        iniciarSesion(usuario, peticion, respuesta);
        redirigir.addFlashAttribute("mensajeExito",
                "¡Te damos la bienvenida, " + usuario.getNombres().trim().split("\\s+")[0] + "! Tu cuenta está lista");
        return "redirect:" + destinoTrasRegistro(destino, peticion, respuesta);
    }

    // ---------- B2 Recuperar contraseña ----------

    @GetMapping("/recuperar")
    public String mostrarRecuperar() {
        return "acceso/recuperar";
    }

    @PostMapping("/recuperar")
    public String recuperar(@RequestParam String correo, Model model) {
        cuentaServicio.solicitarRecuperacion(correo);
        // La respuesta es siempre la misma, exista o no el correo
        model.addAttribute("enviado", true);
        return "acceso/recuperar";
    }

    // ---------- B3 Nueva contraseña ----------

    @GetMapping("/restablecer")
    public String mostrarRestablecer(@RequestParam(required = false) String token, Model model) {
        return mostrarNuevaContrasena(token, TipoToken.RECUPERACION, "acceso/restablecer", model);
    }

    @PostMapping("/restablecer")
    public String restablecer(@Validated @ModelAttribute("formulario") FormularioContrasena formulario,
                              BindingResult resultado, Model model) {
        if (resultado.hasErrors()) {
            model.addAttribute("tokenValido", true);
            return "acceso/restablecer";
        }
        try {
            cuentaServicio.guardarContrasena(formulario, TipoToken.RECUPERACION);
        } catch (ReglaNegocioExcepcion e) {
            return invalidarOMostrar(e, formulario, TipoToken.RECUPERACION, "acceso/restablecer", model);
        }
        return "redirect:/login?restablecida";
    }

    // ---------- Activar cuenta del personal (misma vista de B3) ----------

    @GetMapping("/activar")
    public String mostrarActivar(@RequestParam(required = false) String token, Model model) {
        return mostrarNuevaContrasena(token, TipoToken.ACTIVACION, "acceso/activar-cuenta", model);
    }

    @PostMapping("/activar")
    public String activar(@Validated @ModelAttribute("formulario") FormularioContrasena formulario,
                          BindingResult resultado, Model model) {
        if (resultado.hasErrors()) {
            model.addAttribute("tokenValido", true);
            return "acceso/activar-cuenta";
        }
        try {
            cuentaServicio.guardarContrasena(formulario, TipoToken.ACTIVACION);
        } catch (ReglaNegocioExcepcion e) {
            return invalidarOMostrar(e, formulario, TipoToken.ACTIVACION, "acceso/activar-cuenta", model);
        }
        return "redirect:/login?activada";
    }

    // ---------- B4 / A9 Acceso denegado ----------

    // Acepta cualquier método: un POST rechazado también llega aquí
    @RequestMapping("/acceso-denegado")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String mostrarAccesoDenegado() {
        return "acceso/acceso-denegado";
    }

    // ---------- Apoyo ----------

    private String mostrarNuevaContrasena(String token, TipoToken tipo, String vista, Model model) {
        FormularioContrasena formulario = new FormularioContrasena();
        formulario.setToken(token);
        model.addAttribute("formulario", formulario);
        model.addAttribute("tokenValido", cuentaServicio.buscarTokenValido(token, tipo).isPresent());
        return vista;
    }

    // Si el token ya no sirve lo avisa; si no, muestra el error de la regla
    private String invalidarOMostrar(ReglaNegocioExcepcion e, FormularioContrasena formulario, TipoToken tipo,
                                     String vista, Model model) {
        boolean sigueValido = cuentaServicio.buscarTokenValido(formulario.getToken(), tipo).isPresent();
        model.addAttribute("tokenValido", sigueValido);
        if (sigueValido) {
            model.addAttribute("mensajeError", e.getMessage());
        }
        return vista;
    }

    private String rutaSegura(String destino) {
        return ValidadorDocumento.esRutaInterna(destino) ? destino : null;
    }

    // El cliente nuevo entra a la sesión sin escribir otra vez su contraseña
    private void iniciarSesion(Usuario usuario, HttpServletRequest peticion, HttpServletResponse respuesta) {
        UserDetails detalles = usuarioDetallesServicio.loadUserByUsername(usuario.getCorreo());
        UsernamePasswordAuthenticationToken autenticacion =
                UsernamePasswordAuthenticationToken.authenticated(detalles, null, detalles.getAuthorities());
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(autenticacion);
        SecurityContextHolder.setContext(contexto);
        // Cambia el id de la sesión y conserva lo que ya tenía (la compra en curso)
        if (peticion.getSession(false) != null) {
            peticion.changeSessionId();
        }
        repositorioContexto.saveContext(contexto, peticion, respuesta);
    }

    private String destinoTrasRegistro(String destino, HttpServletRequest peticion, HttpServletResponse respuesta) {
        if (ValidadorDocumento.esRutaInterna(destino)) {
            return destino;
        }
        SavedRequest guardada = cacheSolicitud.getRequest(peticion, respuesta);
        if (guardada != null) {
            return guardada.getRedirectUrl();
        }
        return "/mi-cuenta";
    }
}

