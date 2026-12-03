package pe.loschaskis.servicio;

import pe.loschaskis.dto.MensajeCorreo;

// Envío de correos: Gmail en local y Brevo en producción
public interface CorreoServicio {

    // Lanza ReglaNegocioExcepcion si no se pudo enviar
    void enviar(MensajeCorreo mensaje);

    // Correo simple sin adjuntos
    default void enviarHtml(String para, String asunto, String html) {
        enviar(new MensajeCorreo(para, asunto, html));
    }
}
