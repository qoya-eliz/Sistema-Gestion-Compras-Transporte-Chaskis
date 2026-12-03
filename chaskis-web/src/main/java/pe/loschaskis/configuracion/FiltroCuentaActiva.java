package pe.loschaskis.configuracion;

import java.io.IOException;
import java.time.LocalDateTime;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.RememberMeAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import pe.loschaskis.repositorio.UsuarioRepositorio;

// Cierra la sesión de quien fue desactivado y registra el acceso por «Recordarme»
// (no es un @Component: solo debe correr dentro de la cadena de seguridad)
public class FiltroCuentaActiva extends OncePerRequestFilter {

    private static final String ACCESO_REGISTRADO = "accesoRegistrado";

    private final UsuarioRepositorio usuarioRepositorio;

    public FiltroCuentaActiva(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest peticion) {
        String ruta = peticion.getServletPath();
        return ruta.startsWith("/css/") || ruta.startsWith("/js/") || ruta.startsWith("/img/")
                || ruta.startsWith("/vendor/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta,
                                    FilterChain cadena) throws ServletException, IOException {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion != null && autenticacion.isAuthenticated()
                && !(autenticacion instanceof AnonymousAuthenticationToken)
                && autenticacion.getPrincipal() instanceof UsuarioSesion usuario) {
            if (!usuarioRepositorio.existsByIdAndActivoTrue(usuario.getId())) {
                SecurityContextHolder.clearContext();
                HttpSession sesion = peticion.getSession(false);
                if (sesion != null) {
                    sesion.invalidate();
                }
                respuesta.sendRedirect(peticion.getContextPath() + "/login?desactivada");
                return;
            }
            // Entró con la cookie «Recordarme»: guarda su último acceso una sola vez por sesión
            if (autenticacion instanceof RememberMeAuthenticationToken) {
                HttpSession sesion = peticion.getSession();
                if (sesion.getAttribute(ACCESO_REGISTRADO) == null) {
                    sesion.setAttribute(ACCESO_REGISTRADO, true);
                    usuarioRepositorio.findById(usuario.getId()).ifPresent(u -> {
                        u.setUltimoAcceso(LocalDateTime.now());
                        usuarioRepositorio.save(u);
                    });
                }
            }
        }
        cadena.doFilter(peticion, respuesta);
    }
}
