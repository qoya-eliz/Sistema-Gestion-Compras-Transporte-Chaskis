package pe.loschaskis.servicio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import pe.loschaskis.dto.MensajeCorreo;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;

// Formulario de contacto: solo envía correos, no guarda nada
@Service
public class ContactoServicio {

    private final CorreoServicio correoServicio;
    private final SpringTemplateEngine motorPlantillas;
    private final String correoContacto;

    public ContactoServicio(CorreoServicio correoServicio, SpringTemplateEngine motorPlantillas,
                            @Value("${chaskis.correo-contacto}") String correoContacto) {
        this.correoServicio = correoServicio;
        this.motorPlantillas = motorPlantillas;
        this.correoContacto = correoContacto;
    }

    // Mensaje de error de los campos, o nulo si están bien
    public String validar(String nombre, String correo, String asunto, String mensaje) {
        if (vacio(nombre) || vacio(asunto) || vacio(mensaje)) {
            return "Completa todos los campos";
        }
        if (correo == null || !correo.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "Escribe un correo válido";
        }
        if (nombre.length() > 80 || asunto.length() > 120 || mensaje.length() > 2000) {
            return "El mensaje es demasiado largo";
        }
        return null;
    }

    public void enviar(String nombre, String correo, String asunto, String mensaje) {
        if (correoContacto == null || correoContacto.isBlank()) {
            throw new ReglaNegocioExcepcion("Por ahora no podemos recibir mensajes por aquí. Llámanos al (01) 615 4444");
        }
        Context contexto = new Context();
        contexto.setVariable("nombre", nombre.trim());
        contexto.setVariable("correo", correo.trim());
        contexto.setVariable("asunto", asunto.trim());
        contexto.setVariable("mensaje", mensaje.trim());
        // Para la empresa: al responder, escribe al cliente
        correoServicio.enviar(new MensajeCorreo(correoContacto, "Contacto web: " + asunto.trim(),
                motorPlantillas.process("correo/contacto", contexto)).responderA(correo.trim()));
        // Para el cliente: acuse de recibo
        correoServicio.enviarHtml(correo.trim(), "Recibimos tu mensaje · Los Chaskis",
                motorPlantillas.process("correo/contacto-recibido", contexto));
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
