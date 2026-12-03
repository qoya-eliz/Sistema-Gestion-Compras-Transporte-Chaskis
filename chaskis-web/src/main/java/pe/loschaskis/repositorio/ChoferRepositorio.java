package pe.loschaskis.repositorio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.loschaskis.dto.ChoferListadoDto;
import pe.loschaskis.modelo.Chofer;
import pe.loschaskis.modelo.enumeracion.EstadoViaje;

public interface ChoferRepositorio extends JpaRepository<Chofer, Long> {

    // Solo los activos (combos y portal)
    List<Chofer> findByActivoTrue();

    // Para programar viajes: activos con la licencia al día
    List<Chofer> findByActivoTrueAndLicenciaVenceGreaterThanEqualOrderByApellidosAscNombresAsc(LocalDate hoy);

    // Licencia por vencer: la alerta del dashboard
    List<Chofer> findByActivoTrueAndLicenciaVenceLessThanOrderByLicenciaVence(LocalDate limite);

    boolean existsByDni(String dni);

    boolean existsByDniAndIdNot(String dni, Long id);

    // SELECT new con el próximo viaje de cada chofer (como principal o relevo)
    @Query(value = "SELECT new pe.loschaskis.dto.ChoferListadoDto(c.id, c.dni, c.nombres, c.apellidos, "
            + "c.licenciaCategoria, c.licenciaVence, c.celular, c.activo, "
            + "(SELECT MIN(v.salida) FROM Viaje v WHERE (v.choferPrincipal = c OR v.choferRelevo = c) "
            + "AND v.salida >= :ahora AND v.estado IN (:estados))) FROM Chofer c "
            + "WHERE c.licenciaVence BETWEEN :venceDesde AND :venceHasta AND (:activo IS NULL OR c.activo = :activo) "
            + "ORDER BY c.apellidos, c.nombres",
            countQuery = "SELECT COUNT(c) FROM Chofer c WHERE c.licenciaVence BETWEEN :venceDesde AND :venceHasta "
                    + "AND (:activo IS NULL OR c.activo = :activo)")
    Page<ChoferListadoDto> listar(@Param("venceDesde") LocalDate venceDesde, @Param("venceHasta") LocalDate venceHasta,
                                  @Param("activo") Boolean activo, @Param("ahora") LocalDateTime ahora,
                                  @Param("estados") List<EstadoViaje> estados, Pageable pagina);
}
