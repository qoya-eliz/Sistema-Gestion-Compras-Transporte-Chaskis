package pe.loschaskis.modelo.enumeracion;

// Estado de embarque de cada pasajero
public enum EstadoEmbarque {

    PENDIENTE("Pendiente"),
    ABORDO("Abordó"),
    AUSENTE("Ausente");

    // Texto que se muestra en pantalla
    private final String etiqueta;

    EstadoEmbarque(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
