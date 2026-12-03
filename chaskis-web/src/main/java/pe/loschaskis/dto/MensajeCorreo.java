package pe.loschaskis.dto;

import java.util.ArrayList;
import java.util.List;

// Un correo HTML con respuesta y adjuntos opcionales
public class MensajeCorreo {

    // Archivo adjunto en memoria
    public record Adjunto(String nombre, byte[] contenido, String tipo) {
    }

    private final String para;
    private final String asunto;
    private final String html;
    private String responderA;
    private final List<Adjunto> adjuntos = new ArrayList<>();

    public MensajeCorreo(String para, String asunto, String html) {
        this.para = para;
        this.asunto = asunto;
        this.html = html;
    }

    public MensajeCorreo responderA(String correo) {
        this.responderA = correo;
        return this;
    }

    public MensajeCorreo adjuntar(String nombre, byte[] contenido, String tipo) {
        adjuntos.add(new Adjunto(nombre, contenido, tipo));
        return this;
    }

    public String getPara() {
        return para;
    }

    public String getAsunto() {
        return asunto;
    }

    public String getHtml() {
        return html;
    }

    public String getResponderA() {
        return responderA;
    }

    public List<Adjunto> getAdjuntos() {
        return adjuntos;
    }
}
