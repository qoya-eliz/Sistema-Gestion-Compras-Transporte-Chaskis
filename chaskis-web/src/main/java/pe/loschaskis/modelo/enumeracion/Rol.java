package pe.loschaskis.modelo.enumeracion;

// Roles de las cuentas
public enum Rol {

    ADMIN("Administrador"),
    EMBARQUE("Supervisor de embarque"),
    CLIENTE("Cliente");

    // Texto que se muestra en pantalla
    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
