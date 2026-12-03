package pe.loschaskis.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.modelo.enumeracion.Rol;
import pe.loschaskis.modelo.enumeracion.TipoDocumento;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    // Para iniciar sesión con el correo
    Optional<Usuario> findByCorreo(String correo);

    boolean existsByIdAndActivoTrue(Long id);

    boolean existsByCorreo(String correo);

    boolean existsByCorreoAndIdNot(String correo, Long id);

    boolean existsByTipoDocumentoAndNumeroDocumento(TipoDocumento tipo, String numero);

    boolean existsByTipoDocumentoAndNumeroDocumentoAndIdNot(TipoDocumento tipo, String numero, Long id);

    // Pestañas de Usuarios y roles
    List<Usuario> findByRolInOrderByApellidosAscNombresAsc(List<Rol> roles);
}
