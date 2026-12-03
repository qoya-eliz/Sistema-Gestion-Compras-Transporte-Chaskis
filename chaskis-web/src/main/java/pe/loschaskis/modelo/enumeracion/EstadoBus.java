package pe.loschaskis.modelo.enumeracion;

// Estado operativo de un bus
public enum EstadoBus {

    OPERATIVO("Operativo"),
    MANTENIMIENTO("Mantenimiento");

    // Texto que se muestra en pantalla
    private final String etiqueta;

    EstadoBus(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
