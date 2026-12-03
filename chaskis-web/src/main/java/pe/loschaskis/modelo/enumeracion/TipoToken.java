package pe.loschaskis.modelo.enumeracion;

// Enlaces de un solo uso enviados por correo
public enum TipoToken {

    RECUPERACION("Recuperación de contraseña"),
    ACTIVACION("Activación de cuenta");

    // Texto que se muestra en pantalla
    private final String etiqueta;

    TipoToken(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
