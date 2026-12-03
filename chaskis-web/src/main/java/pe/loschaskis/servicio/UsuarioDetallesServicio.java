package pe.loschaskis.servicio;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pe.loschaskis.configuracion.UsuarioSesion;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.repositorio.UsuarioRepositorio;

// Busca al usuario por correo para Spring Security
@Service
public class UsuarioDetallesServicio implements UserDetailsService {

    private final UsuarioRepositorio usuarioRepositorio;

    public UsuarioDetallesServicio(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepositorio.findByCorreo(correo.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Correo no registrado"));
        // El personal sin activar todavía no tiene contraseña
        if (usuario.getContrasena() == null) {
            throw new UsernameNotFoundException("Cuenta sin activar");
        }
        return new UsuarioSesion(usuario.getId(), usuario.getCorreo(), usuario.getContrasena(),
                usuario.isActivo(), usuario.getNombres(), usuario.getApellidos(),
                AuthorityUtils.createAuthorityList("ROLE_" + usuario.getRol().name()));
    }
}
