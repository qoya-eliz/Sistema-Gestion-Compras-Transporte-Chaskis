package pe.loschaskis.servicio;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import pe.loschaskis.dto.MensajeCorreo;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;

// Correo por la API HTTP de Brevo (perfil produccion)
@Service
@Profile("produccion")
public class CorreoBrevoServicio implements CorreoServicio {

    private static final Logger log = LoggerFactory.getLogger(CorreoBrevoServicio.class);
    private static final String URL_BREVO = "https://api.brevo.com/v3/smtp/email";

    private final RestTemplate restTemplate;
    private final String clave;
    private final String remitente;

    public CorreoBrevoServicio(RestTemplate restTemplate, @Value("${brevo.clave:}") String clave,
                               @Value("${brevo.remitente:}") String remitente) {
        this.restTemplate = restTemplate;
        this.clave = clave;
        this.remitente = remitente;
        if (clave.isBlank() || remitente.isBlank()) {
            log.warn("BREVO_CLAVE o BREVO_REMITENTE no están definidas: no se enviarán correos");
        }
    }

    @Override
    public void enviar(MensajeCorreo mensaje) {
        try {
            HttpHeaders cabecera = new HttpHeaders();
            cabecera.setContentType(MediaType.APPLICATION_JSON);
            cabecera.set("api-key", clave);
            Map<String, Object> cuerpo = new HashMap<>();
            cuerpo.put("sender", Map.of("name", "Los Chaskis", "email", remitente));
            cuerpo.put("to", List.of(Map.of("email", mensaje.getPara())));
            cuerpo.put("subject", mensaje.getAsunto());
            cuerpo.put("htmlContent", mensaje.getHtml());
            if (mensaje.getResponderA() != null) {
                cuerpo.put("replyTo", Map.of("email", mensaje.getResponderA()));
            }
            if (!mensaje.getAdjuntos().isEmpty()) {
                List<Map<String, String>> archivos = new ArrayList<>();
                for (MensajeCorreo.Adjunto adjunto : mensaje.getAdjuntos()) {
                    archivos.add(Map.of("name", adjunto.nombre(),
                            "content", Base64.getEncoder().encodeToString(adjunto.contenido())));
                }
                cuerpo.put("attachment", archivos);
            }
            restTemplate.exchange(URL_BREVO, HttpMethod.POST, new HttpEntity<>(cuerpo, cabecera), String.class);
        } catch (Exception e) {
            log.error("No se pudo enviar el correo a {}", mensaje.getPara(), e);
            throw new ReglaNegocioExcepcion("No se pudo enviar el correo. Intenta de nuevo más tarde.");
        }
    }
}
