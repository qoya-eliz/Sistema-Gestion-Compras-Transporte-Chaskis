package pe.loschaskis.controlador.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.loschaskis.dto.LoginPeticionDto;
import pe.loschaskis.dto.LoginRespuestaDto;
import pe.loschaskis.excepcion.ManejadorErroresApi;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import pe.loschaskis.util.JwtUtil;

// Inicio de sesión de la API: devuelve el token
@RestController
@RequestMapping("/api/auth")
public class AutenticacionApiControlador {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AutenticacionApiControlador(UsuarioRepositorio usuarioRepositorio, PasswordEncoder passwordEncoder,
                                       JwtUtil jwtUtil) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> ingresar(@RequestBody @Validated LoginPeticionDto peticion, BindingResult resultado) {
        if (resultado.hasErrors()) {
            return ManejadorErroresApi.erroresDe(resultado);
        }
        Usuario usuario = usuarioRepositorio.findByCorreo(peticion.correo().trim().toLowerCase()).orElse(null);
        // Mismo mensaje para todo fallo: no se revela si el correo existe
        boolean correcto = usuario != null && usuario.isActivo() && usuario.getContrasena() != null
                && passwordEncoder.matches(peticion.contrasena(), usuario.getContrasena());
        if (!correcto) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", "Correo o contraseña incorrectos"));
        }
        String token = jwtUtil.generarToken(usuario.getCorreo(), List.of(usuario.getRol().name()));
        return ResponseEntity.ok(new LoginRespuestaDto(token, usuario.getNombres() + " " + usuario.getApellidos(),
                usuario.getRol().name(), JwtUtil.VIGENCIA_SEGUNDOS));
    }
}
