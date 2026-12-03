package pe.loschaskis.modelo.enumeracion;

// Medios de pago (pago simulado)
public enum MetodoPago {

    TARJETA("Tarjeta"),
    YAPE("Yape"),
    PLIN("Plin"),
    TRANSFERENCIA("Transferencia");

    // Texto que se muestra en pantalla
    private final String etiqueta;

    MetodoPago(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
