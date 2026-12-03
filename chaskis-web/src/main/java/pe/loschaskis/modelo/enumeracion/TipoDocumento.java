package pe.loschaskis.modelo.enumeracion;

// Documentos de identidad
public enum TipoDocumento {

    DNI("DNI"),
    CARNE_EXTRANJERIA("Carné de extranjería"),
    PASAPORTE("Pasaporte");

    // Texto que se muestra en pantalla
    private final String etiqueta;

    TipoDocumento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
