package pe.loschaskis.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// La compra que vive en la sesión desde elegir asientos hasta pagar
public class CompraEnCurso implements Serializable {

    private Long viajeId;
    // Asientos en el orden en que se eligieron
    private List<Integer> asientos = new ArrayList<>();
    private List<PasajeroCompra> pasajeros = new ArrayList<>();
    private String correo;
    private String celular;
    // Identifica la reserva temporal; no cambia al iniciar sesión
    private String token;
    private LocalDateTime expiraEn;

    public Long getViajeId() {
        return viajeId;
    }

    public void setViajeId(Long viajeId) {
        this.viajeId = viajeId;
    }

    public List<Integer> getAsientos() {
        return asientos;
    }

    public void setAsientos(List<Integer> asientos) {
        this.asientos = asientos;
    }

    public List<PasajeroCompra> getPasajeros() {
        return pasajeros;
    }

    public void setPasajeros(List<PasajeroCompra> pasajeros) {
        this.pasajeros = pasajeros;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LocalDateTime getExpiraEn() {
        return expiraEn;
    }

    public void setExpiraEn(LocalDateTime expiraEn) {
        this.expiraEn = expiraEn;
    }
}
