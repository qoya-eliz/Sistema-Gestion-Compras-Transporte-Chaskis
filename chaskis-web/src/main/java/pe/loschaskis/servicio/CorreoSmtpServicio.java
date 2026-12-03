package pe.loschaskis.servicio;

import jakarta.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import pe.loschaskis.dto.MensajeCorreo;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;

// Correo por Gmail SMTP (perfil local)
@Service
@Profile("local")
public class CorreoSmtpServicio implements CorreoServicio {

    private static final Logger log = LoggerFactory.getLogger(CorreoSmtpServicio.class);

    private final JavaMailSender enviador;
    private final String remitente;

    public CorreoSmtpServicio(JavaMailSender enviador, @Value("${spring.mail.username:}") String usuario) {
        this.enviador = enviador;
        this.remitente = usuario.isBlank() ? "no-responder@loschaskis.pe" : usuario;
    }

    @Override
    public void enviar(MensajeCorreo mensaje) {
        try {
            MimeMessage correo = enviador.createMimeMessage();
            MimeMessageHelper ayuda = new MimeMessageHelper(correo, true, "UTF-8");
            ayuda.setFrom(remitente, "Los Chaskis");
            ayuda.setTo(mensaje.getPara());
            ayuda.setSubject(mensaje.getAsunto());
            ayuda.setText(mensaje.getHtml(), true);
            if (mensaje.getResponderA() != null) {
                ayuda.setReplyTo(mensaje.getResponderA());
            }
            for (MensajeCorreo.Adjunto adjunto : mensaje.getAdjuntos()) {
                ayuda.addAttachment(adjunto.nombre(), new ByteArrayResource(adjunto.contenido()), adjunto.tipo());
            }
            enviador.send(correo);
        } catch (Exception e) {
            log.error("No se pudo enviar el correo a {}", mensaje.getPara(), e);
            throw new ReglaNegocioExcepcion("No se pudo enviar el correo. Revisa la configuración del correo.");
        }
    }
}
