package pe.loschaskis.repositorio;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.loschaskis.dto.OcupacionServicioProyeccion;
import pe.loschaskis.dto.ViajeListadoDto;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.modelo.enumeracion.EstadoViaje;

public interface ViajeRepositorio extends JpaRepository<Viaje, Long> {

    // SELECT new: une viaje, ruta, terminales, servicio, bus, dos choferes y los pasajes vendidos
    String LISTADO = "SELECT new pe.loschaskis.dto.ViajeListadoDto(v.id, v.salida, v.llegada, r.codigo, o.ciudad, "
            + "d.ciudad, s.nombre, b.placa, p.nombres, p.apellidos, rl.nombres, rl.apellidos, v.estado, s.capacidad, "
            + "(SELECT COUNT(bo) FROM Boleto bo WHERE bo.viaje = v), "
            + "(SELECT COUNT(rt) FROM ReservaTemporal rt WHERE rt.viaje = v AND rt.expiraEn > :ahora)) "
            + "FROM Viaje v JOIN v.ruta r JOIN r.terminalOrigen o JOIN r.terminalDestino d JOIN v.servicio s "
            + "JOIN v.bus b JOIN v.choferPrincipal p JOIN v.choferRelevo rl ";

    @Query(value = LISTADO + "WHERE v.salida >= :desde AND v.salida < :hasta "
            + "AND (:rutaId IS NULL OR r.id = :rutaId) AND (:servicioId IS NULL OR s.id = :servicioId) "
            + "AND (:estado IS NULL OR v.estado = :estado) ORDER BY v.salida DESC",
            countQuery = "SELECT COUNT(v) FROM Viaje v WHERE v.salida >= :desde AND v.salida < :hasta "
                    + "AND (:rutaId IS NULL OR v.ruta.id = :rutaId) AND (:servicioId IS NULL OR v.servicio.id = :servicioId) "
                    + "AND (:estado IS NULL OR v.estado = :estado)")
    Page<ViajeListadoDto> listar(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta,
                                 @Param("rutaId") Long rutaId, @Param("servicioId") Long servicioId,
                                 @Param("estado") EstadoViaje estado, @Param("ahora") LocalDateTime ahora,
                                 Pageable pagina);

    // Las siguientes salidas (dashboard)
    @Query(LISTADO + "WHERE v.salida >= :ahora AND v.estado IN (:estados) ORDER BY v.salida")
    List<ViajeListadoDto> proximas(@Param("ahora") LocalDateTime ahora, @Param("estados") List<EstadoViaje> estados,
                                   Pageable pagina);

    // Viajes que se cruzan con un horario: el bus o cualquiera de los dos choferes (principal o relevo)
    @Query("SELECT v FROM Viaje v WHERE v.id <> :excluir AND v.salida < :llegada AND v.llegada > :salida "
            + "AND (v.bus.id = :busId OR v.choferPrincipal.id IN (:principalId, :relevoId) "
            + "OR v.choferRelevo.id IN (:principalId, :relevoId)) ORDER BY v.salida")
    List<Viaje> buscarChoques(@Param("excluir") Long excluir, @Param("salida") LocalDateTime salida,
                              @Param("llegada") LocalDateTime llegada, @Param("busId") Long busId,
                              @Param("principalId") Long principalId, @Param("relevoId") Long relevoId);

    // Viajes futuros que impiden desactivar un bus
    @Query("SELECT COUNT(v) FROM Viaje v WHERE v.bus.id = :busId AND v.salida >= :ahora AND v.estado IN (:estados)")
    long contarFuturosDeBus(@Param("busId") Long busId, @Param("ahora") LocalDateTime ahora,
                            @Param("estados") List<EstadoViaje> estados);

    // Viajes futuros de un chofer, como principal o como relevo
    @Query("SELECT COUNT(v) FROM Viaje v WHERE (v.choferPrincipal.id = :choferId OR v.choferRelevo.id = :choferId) "
            + "AND v.salida >= :ahora AND v.estado IN (:estados)")
    long contarFuturosDeChofer(@Param("choferId") Long choferId, @Param("ahora") LocalDateTime ahora,
                               @Param("estados") List<EstadoViaje> estados);

    boolean existsByBusId(Long busId);

    boolean existsByRutaId(Long rutaId);

    boolean existsByServicioId(Long servicioId);

    List<Viaje> findByReprogramadoEnGreaterThanEqualAndReprogramadoEnLessThan(LocalDateTime desde, LocalDateTime hasta);

    // Consulta nativa con proyección por interfaz: asientos ofrecidos y vendidos por servicio
    @Query(value = "SELECT s.nombre AS servicio, COUNT(vj.id) AS viajes, CAST(SUM(s.capacidad) AS SIGNED) AS ofrecidos, "
            + "(SELECT COUNT(b.id) FROM boleto b INNER JOIN viaje v2 ON v2.id = b.viaje_id "
            + "  WHERE v2.servicio_id = s.id AND v2.salida >= :desde AND v2.salida < :hasta) AS vendidos "
            + "FROM viaje vj INNER JOIN servicio s ON s.id = vj.servicio_id "
            + "WHERE vj.salida >= :desde AND vj.salida < :hasta "
            + "GROUP BY s.id, s.nombre ORDER BY s.id", nativeQuery = true)
    List<OcupacionServicioProyeccion> ocupacionPorServicio(@Param("desde") LocalDateTime desde,
                                                           @Param("hasta") LocalDateTime hasta);

    // Búsqueda del portal: viajes que no han salido, con su tarifa y asientos tomados
    @Query("SELECT new pe.loschaskis.dto.ViajeResultadoDto(v.id, s.id, s.nombre, s.anguloAsiento, s.tipoAsiento, s.incluye, "
            + "o.codigo, d.codigo, v.salida, v.llegada, t.duracionMinutos, t.precio, s.capacidad, "
            + "(SELECT COUNT(bo) FROM Boleto bo WHERE bo.viaje = v), "
            + "(SELECT COUNT(rt) FROM ReservaTemporal rt WHERE rt.viaje = v AND rt.expiraEn > :ahora), v.estado) "
            + "FROM Viaje v JOIN v.ruta r JOIN r.terminalOrigen o JOIN r.terminalDestino d JOIN v.servicio s "
            + "JOIN Tarifa t ON t.ruta = r AND t.servicio = s "
            + "WHERE o.codigo = :origen AND d.codigo = :destino AND v.salida >= :desde AND v.salida < :hasta "
            + "AND v.salida > :ahora AND v.salidaReal IS NULL AND v.estado IN (:estados) ORDER BY v.salida")
    List<pe.loschaskis.dto.ViajeResultadoDto> buscarParaPortal(@Param("origen") String origen, @Param("destino") String destino,
            @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta, @Param("ahora") LocalDateTime ahora,
            @Param("estados") List<EstadoViaje> estados);

    // Resultado de un solo viaje (misma estructura que la búsqueda)
    @Query("SELECT new pe.loschaskis.dto.ViajeResultadoDto(v.id, s.id, s.nombre, s.anguloAsiento, s.tipoAsiento, s.incluye, "
            + "o.codigo, d.codigo, v.salida, v.llegada, t.duracionMinutos, t.precio, s.capacidad, "
            + "(SELECT COUNT(bo) FROM Boleto bo WHERE bo.viaje = v), "
            + "(SELECT COUNT(rt) FROM ReservaTemporal rt WHERE rt.viaje = v AND rt.expiraEn > :ahora), v.estado) "
            + "FROM Viaje v JOIN v.ruta r JOIN r.terminalOrigen o JOIN r.terminalDestino d JOIN v.servicio s "
            + "JOIN Tarifa t ON t.ruta = r AND t.servicio = s WHERE v.id = :id")
    java.util.Optional<pe.loschaskis.dto.ViajeResultadoDto> resumenPorId(@Param("id") Long id, @Param("ahora") LocalDateTime ahora);

    // Bloquea la fila del viaje para que reservar y pagar no se crucen
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Viaje v WHERE v.id = :id")
    java.util.Optional<Viaje> bloquearPorId(@Param("id") Long id);

    // ---------- Embarque ----------

    // Salidas de un terminal en un día
    @Query("SELECT v FROM Viaje v WHERE v.ruta.terminalOrigen.codigo = :terminal AND v.salida >= :desde AND v.salida < :hasta ORDER BY v.salida")
    List<Viaje> salidasDeTerminal(@Param("terminal") String terminal, @Param("desde") LocalDateTime desde,
                                  @Param("hasta") LocalDateTime hasta);

    // Viajes cuya llegada ya pasó y siguen sin finalizar
    @Query("SELECT v FROM Viaje v WHERE v.llegada < :ahora AND v.estado IN (:estados)")
    List<Viaje> vencidosSinFinalizar(@Param("ahora") LocalDateTime ahora, @Param("estados") List<EstadoViaje> estados);
}
