package pe.loschaskis.repositorio;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.loschaskis.dto.BusListadoDto;
import pe.loschaskis.modelo.Bus;
import pe.loschaskis.modelo.enumeracion.EstadoBus;

public interface BusRepositorio extends JpaRepository<Bus, Long> {

    // Solo los activos (combos y portal)
    List<Bus> findByActivoTrue();

    // Para programar viajes: activos y operativos
    List<Bus> findByActivoTrueAndEstadoOrderByPlaca(EstadoBus estado);

    java.util.Optional<Bus> findByPlaca(String placa);

    boolean existsByPlaca(String placa);

    boolean existsByPlacaAndIdNot(String placa, Long id);

    boolean existsByServicioId(Long servicioId);

    // SELECT new con filtros por servicio, estado y activo
    @Query(value = "SELECT new pe.loschaskis.dto.BusListadoDto(b.id, b.placa, s.nombre, b.marca, b.modelo, b.anio, "
            + "s.capacidad, b.estado, b.activo) FROM Bus b JOIN b.servicio s "
            + "WHERE (:servicioId IS NULL OR s.id = :servicioId) AND (:estado IS NULL OR b.estado = :estado) "
            + "AND (:activo IS NULL OR b.activo = :activo) ORDER BY b.placa",
            countQuery = "SELECT COUNT(b) FROM Bus b WHERE (:servicioId IS NULL OR b.servicio.id = :servicioId) "
                    + "AND (:estado IS NULL OR b.estado = :estado) AND (:activo IS NULL OR b.activo = :activo)")
    Page<BusListadoDto> listar(@Param("servicioId") Long servicioId, @Param("estado") EstadoBus estado,
                               @Param("activo") Boolean activo, Pageable pagina);
}
