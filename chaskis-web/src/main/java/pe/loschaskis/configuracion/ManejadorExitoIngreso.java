package pe.loschaskis.configuracion;

import java.io.IOException;
import java.time.LocalDateTime;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import pe.loschaskis.util.ValidadorDocumento;

// Después de ingresar: ADMIN a /admin, EMBARQUE a /embarque, CLIENTE a donde estaba
@Component
public class ManejadorExitoIngreso extends SavedRequestAwareAuthenticationSuccessHandler {

    private final UsuarioRepositorio usuarioRepositorio;

    public ManejadorExitoIngreso(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        setDefaultTargetUrl("/mi-cuenta");
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication autenticacion) throws IOException, ServletException {
        // Guarda la fecha del último acceso
        usuarioRepositorio.findByCorreo(autenticacion.getName()).ifPresent(usuario -> {
            usuario.setUltimoAcceso(LocalDateTime.now());
            usuarioRepositorio.save(usuario);
        });

        boolean esAdmin = autenticacion.getAuthorities().stream()
                .anyMatch(permiso -> permiso.getAuthority().equals("ROLE_ADMIN"));
        boolean esEmbarque = autenticacion.getAuthorities().stream()
                .anyMatch(permiso -> permiso.getAuthority().equals("ROLE_EMBARQUE"));

        if (esAdmin) {
            getRedirectStrategy().sendRedirect(request, response, "/admin");
        } else if (esEmbarque) {
            getRedirectStrategy().sendRedirect(request, response, "/embarque");
        } else {
            // Cliente: página de la que venía, o su cuenta
            String destino = request.getParameter("destino");
            if (ValidadorDocumento.esRutaInterna(destino)) {
                getRedirectStrategy().sendRedirect(request, response, destino);
            } else {
                super.onAuthenticationSuccess(request, response, autenticacion);
            }
        }
    }
}
