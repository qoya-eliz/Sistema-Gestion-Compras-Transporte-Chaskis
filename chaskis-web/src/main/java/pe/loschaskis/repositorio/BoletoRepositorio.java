package pe.loschaskis.repositorio;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.loschaskis.modelo.Boleto;

public interface BoletoRepositorio extends JpaRepository<Boleto, Long> {

    List<Boleto> findByViajeIdOrderByNumeroAsiento(Long viajeId);

    List<Boleto> findByVentaIdOrderByNumeroAsiento(Long ventaId);

    long countByViajeId(Long viajeId);

    @Query("SELECT COUNT(bo) FROM Boleto bo WHERE bo.venta.fecha >= :desde AND bo.venta.fecha < :hasta")
    long contarVendidos(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    boolean existsByViajeIdAndNumeroAsiento(Long viajeId, Integer numeroAsiento);

    @Query("SELECT bo.numeroAsiento FROM Boleto bo WHERE bo.viaje.id = :viajeId")
    List<Integer> asientosVendidos(@Param("viajeId") Long viajeId);

    // Compra que contiene a un pasajero con ese documento
    @Query("SELECT COUNT(bo) FROM Boleto bo WHERE bo.venta.id = :ventaId AND bo.numeroDocumento = :documento AND bo.tipoDocumento = :tipo")
    long contarPasajero(@Param("ventaId") Long ventaId, @Param("tipo") pe.loschaskis.modelo.enumeracion.TipoDocumento tipo,
                        @Param("documento") String documento);

    // Boleto de un viaje por su código (lector)
    java.util.Optional<Boleto> findByViajeIdAndCodigo(Long viajeId, String codigo);

    // Cantidad de boletos por viaje y estado de embarque
    @Query("SELECT bo.viaje.id, bo.estadoEmbarque, COUNT(bo) FROM Boleto bo WHERE bo.viaje.id IN :ids GROUP BY bo.viaje.id, bo.estadoEmbarque")
    List<Object[]> contarPorEstado(@Param("ids") List<Long> ids);
}
