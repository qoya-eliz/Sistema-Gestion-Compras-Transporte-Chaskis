package pe.loschaskis.modelo.enumeracion;

// Estados de un viaje (no existe «Cancelado»)
public enum EstadoViaje {

    PROGRAMADO("Programado"),
    REPROGRAMADO("Reprogramado"),
    EN_RUTA("En ruta"),
    FINALIZADO("Finalizado");

    // Texto que se muestra en pantalla
    private final String etiqueta;

    EstadoViaje(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
