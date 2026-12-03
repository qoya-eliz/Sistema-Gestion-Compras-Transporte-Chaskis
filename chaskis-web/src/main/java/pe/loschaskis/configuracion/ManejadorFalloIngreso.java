package pe.loschaskis.configuracion;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import pe.loschaskis.util.ValidadorDocumento;

// Si falla el ingreso vuelve al login con el motivo
@Component
public class ManejadorFalloIngreso implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException excepcion) throws IOException, ServletException {
        String ruta = (excepcion instanceof DisabledException) ? "/login?desactivada" : "/login?error";
        String destino = request.getParameter("destino");
        if (ValidadorDocumento.esRutaInterna(destino)) {
            ruta += "&destino=" + URLEncoder.encode(destino, StandardCharsets.UTF_8);
        }
        response.sendRedirect(request.getContextPath() + ruta);
    }
}
