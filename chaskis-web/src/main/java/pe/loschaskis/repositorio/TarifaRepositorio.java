package pe.loschaskis.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.loschaskis.modelo.Tarifa;

public interface TarifaRepositorio extends JpaRepository<Tarifa, Long> {

    Optional<Tarifa> findByRutaIdAndServicioId(Long rutaId, Long servicioId);

    List<Tarifa> findByRutaIdInOrderByServicioId(List<Long> rutas);

    List<Tarifa> findByRutaIdOrderByServicioId(Long rutaId);

    // Precio más bajo de cada servicio para «desde S/ XX»
    @org.springframework.data.jpa.repository.Query("SELECT t.servicio.id, MIN(t.precio) FROM Tarifa t GROUP BY t.servicio.id")
    List<Object[]> precioDesdePorServicio();
}
