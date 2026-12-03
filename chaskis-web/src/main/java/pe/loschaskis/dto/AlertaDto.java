package pe.loschaskis.dto;

// Aviso del dashboard
public class AlertaDto {

    private final String tipo;
    private final String icono;
    private final String texto;
    private final String enlace;

    public AlertaDto(String tipo, String icono, String texto, String enlace) {
        this.tipo = tipo;
        this.icono = icono;
        this.texto = texto;
        this.enlace = enlace;
    }

    public String getTipo() {
        return tipo;
    }

    public String getIcono() {
        return icono;
    }

    public String getTexto() {
        return texto;
    }

    public String getEnlace() {
        return enlace;
    }
}
