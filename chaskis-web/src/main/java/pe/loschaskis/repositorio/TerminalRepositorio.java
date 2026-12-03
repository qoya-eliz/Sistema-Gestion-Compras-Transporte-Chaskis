package pe.loschaskis.repositorio;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.loschaskis.modelo.Terminal;

public interface TerminalRepositorio extends JpaRepository<Terminal, Long> {

    // Solo los activos (combos y portal)
    List<Terminal> findByActivoTrue();

    List<Terminal> findByActivoTrueOrderByCiudad();

    java.util.Optional<Terminal> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    @Query(value = "SELECT t FROM Terminal t WHERE (:activo IS NULL OR t.activo = :activo) ORDER BY t.ciudad",
            countQuery = "SELECT COUNT(t) FROM Terminal t WHERE (:activo IS NULL OR t.activo = :activo)")
    Page<Terminal> listar(@Param("activo") Boolean activo, Pageable pagina);
}
