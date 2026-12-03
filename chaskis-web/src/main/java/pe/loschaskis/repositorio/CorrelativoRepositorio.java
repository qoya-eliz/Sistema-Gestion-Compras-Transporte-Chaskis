package pe.loschaskis.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.modelo.Correlativo;

public interface CorrelativoRepositorio extends JpaRepository<Correlativo, String> {

    // Siguiente número de una serie, calculado en la base de datos
    @Transactional
    @Procedure(procedureName = "sp_siguiente_correlativo", outputParameterName = "p_valor")
    Integer siguienteCorrelativo(@Param("p_clave") String clave);
}
