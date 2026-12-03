package pe.loschaskis.repositorio;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.loschaskis.modelo.Servicio;

public interface ServicioRepositorio extends JpaRepository<Servicio, Long> {

    // Solo los activos (combos y portal)
    List<Servicio> findByActivoTrue();

    List<Servicio> findAllByOrderById();

    java.util.Optional<Servicio> findByNombreIgnoreCase(String nombre);

    @Query(value = "SELECT s FROM Servicio s WHERE (:activo IS NULL OR s.activo = :activo) ORDER BY s.id",
            countQuery = "SELECT COUNT(s) FROM Servicio s WHERE (:activo IS NULL OR s.activo = :activo)")
    Page<Servicio> listar(@Param("activo") Boolean activo, Pageable pagina);
}
