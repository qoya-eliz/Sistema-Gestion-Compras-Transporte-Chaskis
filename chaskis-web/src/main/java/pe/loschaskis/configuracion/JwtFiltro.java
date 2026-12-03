package pe.loschaskis.configuracion;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import pe.loschaskis.util.JwtUtil;

// Lee «Authorization: Bearer» y llena el contexto de seguridad
// (no es un @Component: solo debe correr dentro de la cadena de la API)
public class JwtFiltro extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UsuarioRepositorio usuarioRepositorio;

    public JwtFiltro(JwtUtil jwtUtil, UsuarioRepositorio usuarioRepositorio) {
        this.jwtUtil = jwtUtil;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta,
                                    FilterChain cadena) throws ServletException, IOException {
        String cabecera = peticion.getHeader("Authorization");
        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            String token = cabecera.substring(7).trim();
            if (jwtUtil.esTokenValido(token)) {
                String correo = jwtUtil.extraerCorreo(token);
                // Una cuenta desactivada pierde el acceso aunque el token siga vigente
                if (usuarioRepositorio.findByCorreo(correo).map(u -> u.isActivo()).orElse(false)) {
                    List<GrantedAuthority> permisos = jwtUtil.extraerRoles(token).stream()
                            .<GrantedAuthority>map(rol -> new SimpleGrantedAuthority("ROLE_" + rol)).toList();
                    SecurityContextHolder.getContext()
                            .setAuthentication(new UsernamePasswordAuthenticationToken(correo, null, permisos));
                }
            }
        }
        cadena.doFilter(peticion, respuesta);
    }
}
