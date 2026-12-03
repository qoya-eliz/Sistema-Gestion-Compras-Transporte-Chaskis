package pe.loschaskis.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.loschaskis.modelo.Comprobante;

public interface ComprobanteRepositorio extends JpaRepository<Comprobante, Long> {

    Optional<Comprobante> findByVentaId(Long ventaId);
}
