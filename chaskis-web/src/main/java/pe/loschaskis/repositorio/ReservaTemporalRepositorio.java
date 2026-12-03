package pe.loschaskis.repositorio;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.loschaskis.modelo.ReservaTemporal;

public interface ReservaTemporalRepositorio extends JpaRepository<ReservaTemporal, Long> {

    long countByViajeIdAndExpiraEnAfter(Long viajeId, LocalDateTime ahora);

    List<ReservaTemporal> findByViajeIdAndExpiraEnAfter(Long viajeId, LocalDateTime ahora);

    void deleteByViajeId(Long viajeId);

    List<ReservaTemporal> findByViajeId(Long viajeId);

    List<ReservaTemporal> findByTokenSesion(String tokenSesion);

    // Reservas de una sesión en un viaje, bloqueadas hasta terminar el pago
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT r FROM ReservaTemporal r WHERE r.viaje.id = :viajeId AND r.tokenSesion = :token")
    List<ReservaTemporal> bloquearDeSesion(@org.springframework.data.repository.query.Param("viajeId") Long viajeId,
                                           @org.springframework.data.repository.query.Param("token") String token);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("DELETE FROM ReservaTemporal r WHERE r.tokenSesion = :token")
    int borrarDeSesion(@org.springframework.data.repository.query.Param("token") String token);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("DELETE FROM ReservaTemporal r WHERE r.expiraEn <= :ahora")
    int borrarVencidas(@org.springframework.data.repository.query.Param("ahora") LocalDateTime ahora);
}
