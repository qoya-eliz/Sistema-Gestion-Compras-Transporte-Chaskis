package pe.loschaskis.repositorio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.dto.MedioPagoDto;
import pe.loschaskis.dto.RutaIngresoDto;
import pe.loschaskis.dto.VentaDiariaDto;
import pe.loschaskis.dto.VentaListadoDto;
import pe.loschaskis.dto.VentaTotalesDto;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.modelo.enumeracion.MetodoPago;
import pe.loschaskis.modelo.enumeracion.TipoComprobante;

public interface VentaRepositorio extends JpaRepository<Venta, Long> {

    // Condiciones comunes del listado y de los totales de ventas
    String FILTRO = "WHERE ve.fecha >= :desde AND ve.fecha < :hasta "
            + "AND (:rutaId IS NULL OR r.id = :rutaId) AND (:metodo IS NULL OR ve.metodoPago = :metodo) "
            + "AND (:tipo IS NULL OR c.tipo = :tipo) "
            + "AND (:documento IS NULL OR EXISTS (SELECT 1 FROM Boleto bo WHERE bo.venta = ve AND bo.numeroDocumento = :documento)) ";

    String UNIONES = "FROM Venta ve JOIN ve.viaje vj JOIN vj.ruta r LEFT JOIN Comprobante c ON c.venta = ve ";

    @Query(value = "SELECT new pe.loschaskis.dto.VentaListadoDto(ve.id, ve.codigo, ve.fecha, "
            + "COALESCE(c.nombreCliente, ve.correoContacto), r.codigo, vj.salida, ve.cantidadPasajes, ve.metodoPago, "
            + "c.tipo, c.serie, c.numero, ve.total) " + UNIONES + FILTRO + "ORDER BY ve.fecha DESC",
            countQuery = "SELECT COUNT(ve) " + UNIONES + FILTRO)
    Page<VentaListadoDto> listar(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta,
                                 @Param("rutaId") Long rutaId, @Param("metodo") MetodoPago metodo,
                                 @Param("tipo") TipoComprobante tipo, @Param("documento") String documento,
                                 Pageable pagina);

    @Query("SELECT new pe.loschaskis.dto.VentaTotalesDto(COUNT(ve), SUM(ve.total), SUM(c.subtotal), SUM(c.igv)) "
            + UNIONES + FILTRO)
    VentaTotalesDto totales(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta,
                            @Param("rutaId") Long rutaId, @Param("metodo") MetodoPago metodo,
                            @Param("tipo") TipoComprobante tipo, @Param("documento") String documento);

    List<Venta> findByViajeId(Long viajeId);

    // ---------- Dashboard y reportes ----------

    @Query("SELECT SUM(ve.total) FROM Venta ve WHERE ve.fecha >= :desde AND ve.fecha < :hasta")
    BigDecimal sumarTotal(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Query("SELECT COUNT(ve) FROM Venta ve WHERE ve.fecha >= :desde AND ve.fecha < :hasta")
    long contarVentas(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Query("SELECT COALESCE(SUM(ve.cantidadPasajes), 0) FROM Venta ve WHERE ve.fecha >= :desde AND ve.fecha < :hasta")
    long contarPasajes(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    // SELECT new: ventas e ingresos por día
    @Query("SELECT new pe.loschaskis.dto.VentaDiariaDto(CAST(ve.fecha AS LocalDate), COUNT(ve), SUM(ve.total)) "
            + "FROM Venta ve WHERE ve.fecha >= :desde AND ve.fecha < :hasta "
            + "GROUP BY CAST(ve.fecha AS LocalDate) ORDER BY CAST(ve.fecha AS LocalDate)")
    List<VentaDiariaDto> ventasPorDia(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    // SELECT new: pasajes e ingresos por ruta (los más altos primero)
    @Query("SELECT new pe.loschaskis.dto.RutaIngresoDto(CONCAT(o.ciudad, ' → ', d.ciudad), COUNT(bo), SUM(bo.precio)) "
            + "FROM Boleto bo JOIN bo.venta ve JOIN ve.viaje vj JOIN vj.ruta r JOIN r.terminalOrigen o JOIN r.terminalDestino d "
            + "WHERE ve.fecha >= :desde AND ve.fecha < :hasta GROUP BY r.id, o.ciudad, d.ciudad ORDER BY SUM(bo.precio) DESC")
    List<RutaIngresoDto> ingresosPorRuta(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    // SELECT new: las rutas con más pasajes vendidos
    @Query("SELECT new pe.loschaskis.dto.RutaIngresoDto(CONCAT(o.ciudad, ' → ', d.ciudad), COUNT(bo), SUM(bo.precio)) "
            + "FROM Boleto bo JOIN bo.venta ve JOIN ve.viaje vj JOIN vj.ruta r JOIN r.terminalOrigen o JOIN r.terminalDestino d "
            + "WHERE ve.fecha >= :desde AND ve.fecha < :hasta GROUP BY r.id, o.ciudad, d.ciudad ORDER BY COUNT(bo) DESC")
    List<RutaIngresoDto> rutasMasVendidas(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta,
                                          Pageable limite);

    // SELECT new: ventas por medio de pago
    @Query("SELECT new pe.loschaskis.dto.MedioPagoDto(ve.metodoPago, COUNT(ve), SUM(ve.total)) "
            + "FROM Venta ve WHERE ve.fecha >= :desde AND ve.fecha < :hasta GROUP BY ve.metodoPago ORDER BY SUM(ve.total) DESC")
    List<MedioPagoDto> ventasPorMedioPago(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    // Procedimiento almacenado: cada fila trae {fecha, pasajes, total}
    @Procedure(procedureName = "sp_pasajes_vendidos")
    @Transactional
    List<Object[]> pasajesVendidos(LocalDate desde, LocalDate hasta);

    java.util.Optional<Venta> findByCodigo(String codigo);

    // Compras de un cliente con viaje por realizar, la salida más cercana primero
    @Query("SELECT ve FROM Venta ve WHERE ve.usuario.id = :usuarioId AND ve.viaje.salida > :ahora ORDER BY ve.viaje.salida")
    List<Venta> proximasDe(@Param("usuarioId") Long usuarioId, @Param("ahora") LocalDateTime ahora);

    // Compras de viajes ya realizados, el más reciente primero
    @Query(value = "SELECT ve FROM Venta ve WHERE ve.usuario.id = :usuarioId AND ve.viaje.salida <= :ahora ORDER BY ve.viaje.salida DESC",
            countQuery = "SELECT COUNT(ve) FROM Venta ve WHERE ve.usuario.id = :usuarioId AND ve.viaje.salida <= :ahora")
    Page<Venta> realizadasDe(@Param("usuarioId") Long usuarioId, @Param("ahora") LocalDateTime ahora, Pageable pagina);
}
