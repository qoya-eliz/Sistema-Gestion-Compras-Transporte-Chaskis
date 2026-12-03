package pe.loschaskis.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.loschaskis.modelo.TokenUsuario;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.modelo.enumeracion.TipoToken;

public interface TokenUsuarioRepositorio extends JpaRepository<TokenUsuario, Long> {

    Optional<TokenUsuario> findByTokenAndTipo(String token, TipoToken tipo);

    List<TokenUsuario> findByUsuarioAndTipoAndUsadoFalse(Usuario usuario, TipoToken tipo);
}
