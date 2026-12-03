package pe.loschaskis.servicio;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.dto.FormularioPersonal;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.modelo.enumeracion.Rol;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import pe.loschaskis.util.ValidadorDocumento;

// Usuarios y roles: personal (crear y editar) y clientes (solo activar o desactivar)
@Service
public class UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final CuentaServicio cuentaServicio;

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio, CuentaServicio cuentaServicio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.cuentaServicio = cuentaServicio;
    }

    public List<Usuario> listarPersonal() {
        return usuarioRepositorio.findByRolInOrderByApellidosAscNombresAsc(List.of(Rol.ADMIN, Rol.EMBARQUE));
    }

    public List<Usuario> listarClientes() {
        return usuarioRepositorio.findByRolInOrderByApellidosAscNombresAsc(List.of(Rol.CLIENTE));
    }

    // Devuelve el formulario con los datos de un miembro del personal
    public FormularioPersonal buscarPersonal(Long id) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .filter(u -> u.getRol() != Rol.CLIENTE)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese usuario"));
        FormularioPersonal formulario = new FormularioPersonal();
        formulario.setId(usuario.getId());
        formulario.setTipoDocumento(usuario.getTipoDocumento());
        formulario.setNumeroDocumento(usuario.getNumeroDocumento());
        formulario.setNombres(usuario.getNombres());
        formulario.setApellidos(usuario.getApellidos());
        formulario.setCorreo(usuario.getCorreo());
        formulario.setCelular(usuario.getCelular());
        formulario.setRol(usuario.getRol());
        return formulario;
    }

    // Crea al personal y le envía el correo para crear su contraseña
    @Transactional
    public void crearPersonal(FormularioPersonal formulario) {
        validar(formulario, null);
        Usuario usuario = new Usuario();
        copiarDatos(formulario, usuario);
        usuario.setActivo(true);
        usuario.setCreadoEn(LocalDateTime.now());
        usuarioRepositorio.save(usuario);
        // Si el correo falla, se deshace todo y se avisa
        cuentaServicio.enviarActivacion(usuario);
    }

    @Transactional
    public void editarPersonal(FormularioPersonal formulario, Long idActual) {
        Usuario usuario = usuarioRepositorio.findById(formulario.getId())
                .filter(u -> u.getRol() != Rol.CLIENTE)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese usuario"));
        validar(formulario, usuario.getId());
        // Nadie cambia su propio rol
        if (usuario.getId().equals(idActual) && formulario.getRol() != usuario.getRol()) {
            throw new ReglaNegocioExcepcion("No puedes cambiar tu propio rol");
        }
        copiarDatos(formulario, usuario);
        usuarioRepositorio.save(usuario);
    }

    // Eliminación lógica: desactivar o reactivar (nadie desactiva su propia cuenta)
    @Transactional
    public void cambiarEstado(Long id, boolean activo, Long idActual) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese usuario"));
        if (!activo && usuario.getId().equals(idActual)) {
            throw new ReglaNegocioExcepcion("No puedes desactivar tu propia cuenta");
        }
        usuario.setActivo(activo);
        usuarioRepositorio.save(usuario);
    }

    private void validar(FormularioPersonal formulario, Long id) {
        String correo = formulario.getCorreo().trim().toLowerCase();
        String numero = formulario.getNumeroDocumento().trim();
        if (formulario.getRol() == Rol.CLIENTE) {
            throw new ReglaNegocioExcepcion("El personal solo puede ser Administrador o Supervisor de embarque");
        }
        if (!ValidadorDocumento.esValido(formulario.getTipoDocumento(), numero)) {
            throw new ReglaNegocioExcepcion(ValidadorDocumento.mensaje(formulario.getTipoDocumento()));
        }
        boolean correoRepetido = (id == null)
                ? usuarioRepositorio.existsByCorreo(correo)
                : usuarioRepositorio.existsByCorreoAndIdNot(correo, id);
        if (correoRepetido) {
            throw new ReglaNegocioExcepcion("Ya existe una cuenta con ese correo");
        }
        boolean documentoRepetido = (id == null)
                ? usuarioRepositorio.existsByTipoDocumentoAndNumeroDocumento(formulario.getTipoDocumento(), numero)
                : usuarioRepositorio.existsByTipoDocumentoAndNumeroDocumentoAndIdNot(
                        formulario.getTipoDocumento(), numero, id);
        if (documentoRepetido) {
            throw new ReglaNegocioExcepcion("Ya existe una cuenta con ese documento");
        }
    }

    private void copiarDatos(FormularioPersonal formulario, Usuario usuario) {
        usuario.setTipoDocumento(formulario.getTipoDocumento());
        usuario.setNumeroDocumento(formulario.getNumeroDocumento().trim());
        usuario.setNombres(formulario.getNombres().trim());
        usuario.setApellidos(formulario.getApellidos().trim());
        usuario.setCorreo(formulario.getCorreo().trim().toLowerCase());
        usuario.setCelular(formulario.getCelular() == null || formulario.getCelular().isBlank()
                ? null : formulario.getCelular());
        usuario.setRol(formulario.getRol());
    }
}
