package pe.loschaskis.servicio;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import pe.loschaskis.dto.ConsultaDocumentoDto;
import pe.loschaskis.dto.FormularioContrasena;
import pe.loschaskis.dto.FormularioRegistro;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.TokenUsuario;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.modelo.enumeracion.Rol;
import pe.loschaskis.modelo.enumeracion.TipoDocumento;
import pe.loschaskis.modelo.enumeracion.TipoToken;
import pe.loschaskis.repositorio.TokenUsuarioRepositorio;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import pe.loschaskis.util.ValidadorDocumento;

// Registro de clientes, recuperar contraseña y activar al personal
@Service
public class CuentaServicio {

    private static final Logger log = LoggerFactory.getLogger(CuentaServicio.class);

    private final UsuarioRepositorio usuarioRepositorio;
    private final TokenUsuarioRepositorio tokenRepositorio;
    private final PasswordEncoder passwordEncoder;
    private final CorreoServicio correoServicio;
    private final SpringTemplateEngine motorPlantillas;
    private final ConsultaDocumentoServicio consultaDocumentoServicio;
    private final pe.loschaskis.repositorio.VentaRepositorio ventaRepositorio;
    private final String urlPublica;

    public CuentaServicio(UsuarioRepositorio usuarioRepositorio, TokenUsuarioRepositorio tokenRepositorio,
                          PasswordEncoder passwordEncoder, CorreoServicio correoServicio,
                          SpringTemplateEngine motorPlantillas,
                          ConsultaDocumentoServicio consultaDocumentoServicio,
                          pe.loschaskis.repositorio.VentaRepositorio ventaRepositorio,
                          @Value("${chaskis.url-publica}") String urlPublica) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.tokenRepositorio = tokenRepositorio;
        this.passwordEncoder = passwordEncoder;
        this.correoServicio = correoServicio;
        this.motorPlantillas = motorPlantillas;
        this.consultaDocumentoServicio = consultaDocumentoServicio;
        this.ventaRepositorio = ventaRepositorio;
        this.urlPublica = urlPublica;
    }

    // Crea una cuenta de cliente (el rol siempre es CLIENTE)
    @Transactional
    public Usuario registrarCliente(FormularioRegistro formulario) {
        String correo = formulario.getCorreo().trim().toLowerCase();
        String numero = formulario.getNumeroDocumento().trim();
        TipoDocumento tipo = formulario.getTipoDocumento();

        if (!ValidadorDocumento.esValido(tipo, numero)) {
            throw new ReglaNegocioExcepcion(ValidadorDocumento.mensaje(tipo));
        }
        validarContrasena(formulario.getContrasena(), formulario.getConfirmarContrasena());
        if (usuarioRepositorio.existsByCorreo(correo)) {
            throw new ReglaNegocioExcepcion("Ya existe una cuenta con este correo. ¿Quieres iniciar sesión?");
        }
        if (usuarioRepositorio.existsByTipoDocumentoAndNumeroDocumento(tipo, numero)) {
            throw new ReglaNegocioExcepcion("Ya existe una cuenta con este documento. ¿Quieres iniciar sesión?");
        }

        // Con DNI los nombres salen de RENIEC, no de lo que envía el navegador
        String nombres = formulario.getNombres().trim();
        String apellidos = formulario.getApellidos().trim();
        if (tipo == TipoDocumento.DNI) {
            ConsultaDocumentoDto reniec = consultaDocumentoServicio.consultarDni(numero);
            if (reniec.getEstado() == ConsultaDocumentoDto.Estado.ENCONTRADO) {
                nombres = reniec.getNombres();
                apellidos = reniec.getApellidos();
            } else if (reniec.getEstado() == ConsultaDocumentoDto.Estado.NO_ENCONTRADO) {
                throw new ReglaNegocioExcepcion("No encontramos ese DNI, revísalo");
            }
            // Si la consulta no está disponible se aceptan los nombres escritos
        }

        Usuario usuario = new Usuario();
        usuario.setTipoDocumento(tipo);
        usuario.setNumeroDocumento(numero);
        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        usuario.setCelular(formulario.getCelular());
        usuario.setContrasena(passwordEncoder.encode(formulario.getContrasena()));
        usuario.setRol(Rol.CLIENTE);
        usuario.setActivo(true);
        usuario.setCreadoEn(LocalDateTime.now());
        return usuarioRepositorio.save(usuario);
    }

    // Envía el enlace de recuperación; nunca revela si el correo existe
    @Transactional
    public void solicitarRecuperacion(String correo) {
        Optional<Usuario> encontrado = usuarioRepositorio.findByCorreo(correo.trim().toLowerCase());
        if (encontrado.isEmpty() || !encontrado.get().isActivo()) {
            return;
        }
        Usuario usuario = encontrado.get();
        TokenUsuario token = crearToken(usuario, TipoToken.RECUPERACION, LocalDateTime.now().plusMinutes(30));
        try {
            enviarCorreoConEnlace(usuario, "correo/recuperar-contrasena",
                    "Restablece tu contraseña de Los Chaskis", "/restablecer?token=" + token.getToken());
        } catch (ReglaNegocioExcepcion e) {
            log.warn("No se envió el correo de recuperación a {}", usuario.getCorreo());
        }
    }

    // Envía al personal nuevo el enlace para crear su contraseña (48 horas)
    public void enviarActivacion(Usuario usuario) {
        TokenUsuario token = crearToken(usuario, TipoToken.ACTIVACION, LocalDateTime.now().plusHours(48));
        enviarCorreoConEnlace(usuario, "correo/activar-cuenta",
                "Activa tu cuenta de Los Chaskis", "/activar?token=" + token.getToken());
    }

    // El token existe, no venció y no se usó
    @Transactional(readOnly = true)
    public Optional<TokenUsuario> buscarTokenValido(String token, TipoToken tipo) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return tokenRepositorio.findByTokenAndTipo(token, tipo)
                .filter(t -> !t.isUsado() && t.getExpiraEn().isAfter(LocalDateTime.now()));
    }

    // Guarda la contraseña nueva y marca el token como usado
    @Transactional
    public void guardarContrasena(FormularioContrasena formulario, TipoToken tipo) {
        TokenUsuario token = buscarTokenValido(formulario.getToken(), tipo)
                .orElseThrow(() -> new ReglaNegocioExcepcion("El enlace venció o ya se usó"));
        validarContrasena(formulario.getContrasena(), formulario.getConfirmarContrasena());
        Usuario usuario = token.getUsuario();
        usuario.setContrasena(passwordEncoder.encode(formulario.getContrasena()));
        usuarioRepositorio.save(usuario);
        token.setUsado(true);
        tokenRepositorio.save(token);
    }

    // Cambio de contraseña desde Mi cuenta; avisa por correo
    @Transactional
    public void cambiarContrasena(Long usuarioId, String actual, String nueva, String confirmacion) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId)
                .orElseThrow(() -> new ReglaNegocioExcepcion("No encontramos tu cuenta"));
        if (!passwordEncoder.matches(actual == null ? "" : actual, usuario.getContrasena())) {
            throw new ReglaNegocioExcepcion("Tu contraseña actual no es correcta");
        }
        if (nueva == null || !nueva.matches("^(?=.*[A-Za-z])(?=.*\\d).{8,72}$")) {
            throw new ReglaNegocioExcepcion("La contraseña debe tener de 8 a 72 caracteres, con al menos una letra y un número");
        }
        validarContrasena(nueva, confirmacion);
        usuario.setContrasena(passwordEncoder.encode(nueva));
        usuarioRepositorio.save(usuario);
        try {
            enviarCorreoConEnlace(usuario, "correo/contrasena-cambiada",
                    "Tu contraseña de Los Chaskis se cambió", "/recuperar");
        } catch (ReglaNegocioExcepcion e) {
            log.warn("No se envió el aviso de cambio de contraseña a {}", usuario.getCorreo());
        }
    }

    // Mis datos: solo el celular; los nombres solo con carné o pasaporte
    @Transactional
    public void actualizarDatos(Long usuarioId, String celular, String nombres, String apellidos) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId)
                .orElseThrow(() -> new ReglaNegocioExcepcion("No encontramos tu cuenta"));
        if (celular == null || !celular.matches("9\\d{8}")) {
            throw new ReglaNegocioExcepcion("El celular debe tener 9 dígitos y empezar en 9");
        }
        usuario.setCelular(celular);
        if (usuario.getTipoDocumento() != TipoDocumento.DNI) {
            if (nombres == null || nombres.isBlank() || apellidos == null || apellidos.isBlank()) {
                throw new ReglaNegocioExcepcion("Escribe tus nombres y apellidos");
            }
            usuario.setNombres(nombres.trim());
            usuario.setApellidos(apellidos.trim());
        }
        usuarioRepositorio.save(usuario);
    }

    // Una cuenta nueva recibe solo la compra que acaba de hacer sin cuenta
    @Transactional
    public void vincularCompra(Usuario usuario, String codigoVenta) {
        ventaRepositorio.findByCodigo(codigoVenta).ifPresent(venta -> {
            if (venta.getUsuario() == null) {
                venta.setUsuario(usuario);
                ventaRepositorio.save(venta);
            }
        });
    }

    // BCrypt solo admite 72 bytes (una letra con tilde pesa 2)
    private void validarContrasena(String contrasena, String confirmacion) {
        if (!contrasena.equals(confirmacion)) {
            throw new ReglaNegocioExcepcion("Las contraseñas no coinciden");
        }
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ReglaNegocioExcepcion("La contraseña es demasiado larga (máximo 72 caracteres)");
        }
    }

    private TokenUsuario crearToken(Usuario usuario, TipoToken tipo, LocalDateTime expiraEn) {
        // Los enlaces anteriores del mismo tipo dejan de servir
        for (TokenUsuario anterior : tokenRepositorio.findByUsuarioAndTipoAndUsadoFalse(usuario, tipo)) {
            anterior.setUsado(true);
            tokenRepositorio.save(anterior);
        }
        TokenUsuario token = new TokenUsuario();
        token.setUsuario(usuario);
        token.setToken(UUID.randomUUID().toString());
        token.setTipo(tipo);
        token.setExpiraEn(expiraEn);
        token.setUsado(false);
        token.setCreadoEn(LocalDateTime.now());
        return tokenRepositorio.save(token);
    }

    private void enviarCorreoConEnlace(Usuario usuario, String plantilla, String asunto, String ruta) {
        Context contexto = new Context();
        contexto.setVariable("nombre", usuario.getNombres().trim().split("\\s+")[0]);
        contexto.setVariable("enlace", urlPublica + ruta);
        String html = motorPlantillas.process(plantilla, contexto);
        correoServicio.enviarHtml(usuario.getCorreo(), asunto, html);
    }
}
