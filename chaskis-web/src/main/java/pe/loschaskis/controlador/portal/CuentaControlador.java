package pe.loschaskis.controlador.portal;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.loschaskis.configuracion.UsuarioSesion;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import pe.loschaskis.repositorio.VentaRepositorio;
import pe.loschaskis.servicio.CuentaServicio;

// A8 Mi cuenta: reservas, datos y contraseña (solo CLIENTE)
@Controller
public class CuentaControlador {

    private final VentaRepositorio ventaRepositorio;
    private final BoletoRepositorio boletoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final CuentaServicio cuentaServicio;

    public CuentaControlador(VentaRepositorio ventaRepositorio, BoletoRepositorio boletoRepositorio,
                             UsuarioRepositorio usuarioRepositorio, CuentaServicio cuentaServicio) {
        this.ventaRepositorio = ventaRepositorio;
        this.boletoRepositorio = boletoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.cuentaServicio = cuentaServicio;
    }

    // Una compra para su tarjeta: estado calculado y asientos en texto
    public record TarjetaCompra(Venta venta, String estado, String asientos) {
    }

    // ---------- Mis reservas ----------

    @GetMapping("/mi-cuenta")
    public String mostrarReservas(@AuthenticationPrincipal UsuarioSesion sesion,
                                  @RequestParam(defaultValue = "proximos") String pestana,
                                  @RequestParam(defaultValue = "1") int pagina, Model model) {
        LocalDateTime ahora = LocalDateTime.now();
        boolean realizados = "realizados".equals(pestana);
        List<Venta> ventas;
        Page<Venta> paginaVentas = null;
        if (realizados) {
            paginaVentas = ventaRepositorio.realizadasDe(sesion.getId(), ahora, PageRequest.of(Math.max(pagina, 1) - 1, 10));
            ventas = paginaVentas.getContent();
        } else {
            ventas = ventaRepositorio.proximasDe(sesion.getId(), ahora);
        }
        List<TarjetaCompra> tarjetas = new ArrayList<>();
        for (Venta venta : ventas) {
            tarjetas.add(new TarjetaCompra(venta, ComprasSesion.estado(venta), textoAsientos(venta)));
        }
        model.addAttribute("tarjetas", tarjetas);
        model.addAttribute("pagina", paginaVentas);
        model.addAttribute("pestana", realizados ? "realizados" : "proximos");
        model.addAttribute("seccion", "reservas");
        model.addAttribute("usuario", usuarioDe(sesion));
        return "portal/mi-cuenta";
    }

    // «7 y 8» o «7, 8 y 9»
    private String textoAsientos(Venta venta) {
        List<String> numeros = boletoRepositorio.findByVentaIdOrderByNumeroAsiento(venta.getId()).stream()
                .map(Boleto::getNumeroAsiento).map(String::valueOf).toList();
        if (numeros.size() == 1) {
            return numeros.get(0);
        }
        return String.join(", ", numeros.subList(0, numeros.size() - 1)) + " y " + numeros.get(numeros.size() - 1);
    }

    // ---------- Mis datos ----------

    @GetMapping("/mi-cuenta/datos")
    public String mostrarDatos(@AuthenticationPrincipal UsuarioSesion sesion, Model model) {
        model.addAttribute("usuario", usuarioDe(sesion));
        model.addAttribute("seccion", "datos");
        return "portal/mis-datos";
    }

    @PostMapping("/mi-cuenta/datos")
    public String guardarDatos(@AuthenticationPrincipal UsuarioSesion sesion, @RequestParam String celular,
                               @RequestParam(required = false) String nombres,
                               @RequestParam(required = false) String apellidos, Model model,
                               RedirectAttributes redirigir) {
        try {
            cuentaServicio.actualizarDatos(sesion.getId(), celular, nombres, apellidos);
        } catch (ReglaNegocioExcepcion e) {
            model.addAttribute("mensajeError", e.getMessage());
            model.addAttribute("usuario", usuarioDe(sesion));
            model.addAttribute("seccion", "datos");
            return "portal/mis-datos";
        }
        redirigir.addFlashAttribute("mensajeExito", "Tus datos se actualizaron");
        return "redirect:/mi-cuenta/datos";
    }

    // ---------- Cambiar contraseña ----------

    @GetMapping("/mi-cuenta/contrasena")
    public String mostrarContrasena(Model model) {
        model.addAttribute("seccion", "contrasena");
        return "portal/cambiar-contrasena";
    }

    @PostMapping("/mi-cuenta/contrasena")
    public String cambiarContrasena(@AuthenticationPrincipal UsuarioSesion sesion, @RequestParam String actual,
                                    @RequestParam String nueva, @RequestParam String confirmar, Model model,
                                    RedirectAttributes redirigir) {
        try {
            cuentaServicio.cambiarContrasena(sesion.getId(), actual, nueva, confirmar);
        } catch (ReglaNegocioExcepcion e) {
            model.addAttribute("mensajeError", e.getMessage());
            model.addAttribute("seccion", "contrasena");
            return "portal/cambiar-contrasena";
        }
        redirigir.addFlashAttribute("mensajeExito", "Tu contraseña se cambió");
        return "redirect:/mi-cuenta/contrasena";
    }

    private Usuario usuarioDe(UsuarioSesion sesion) {
        return usuarioRepositorio.findById(sesion.getId())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe esa cuenta"));
    }
}
