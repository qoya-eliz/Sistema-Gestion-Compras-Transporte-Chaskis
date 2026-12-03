package pe.loschaskis.repositorio;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.loschaskis.modelo.Ruta;

public interface RutaRepositorio extends JpaRepository<Ruta, Long> {

    // Solo los activos (combos y portal)
    List<Ruta> findByActivoTrue();

    List<Ruta> findByActivoTrueOrderByCodigo();

    boolean existsByTerminalOrigenIdAndTerminalDestinoId(Long origenId, Long destinoId);

    boolean existsByTerminalOrigenIdAndTerminalDestinoIdAndIdNot(Long origenId, Long destinoId, Long id);

    @Query(value = "SELECT r FROM Ruta r JOIN FETCH r.terminalOrigen JOIN FETCH r.terminalDestino "
            + "WHERE (:activo IS NULL OR r.activo = :activo) ORDER BY r.codigo",
            countQuery = "SELECT COUNT(r) FROM Ruta r WHERE (:activo IS NULL OR r.activo = :activo)")
    Page<Ruta> listar(@Param("activo") Boolean activo, Pageable pagina);
}
