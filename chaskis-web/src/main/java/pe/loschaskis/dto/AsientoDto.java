package pe.loschaskis.dto;

// Un asiento del plano: LIBRE, OCUPADO (boleto) o RESERVADO (reserva temporal vigente)
public class AsientoDto {

    private final int numero;
    private final String estado;
    private final String pasajero;

    public AsientoDto(int numero, String estado, String pasajero) {
        this.numero = numero;
        this.estado = estado;
        this.pasajero = pasajero;
    }

    public int getNumero() {
        return numero;
    }

    public String getEstado() {
        return estado;
    }

    // Nombre del pasajero (vacío si está libre)
    public String getPasajero() {
        return pasajero;
    }
}
