package pe.loschaskis.modelo.enumeracion;

// Categorías de licencia permitidas
public enum CategoriaLicencia {

    A_IIIA("A-IIIa"),
    A_IIIC("A-IIIc");

    // Texto que se muestra en pantalla
    private final String etiqueta;

    CategoriaLicencia(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
