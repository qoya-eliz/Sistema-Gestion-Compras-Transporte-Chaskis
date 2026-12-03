package pe.loschaskis.servicio;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import pe.loschaskis.configuracion.PropiedadesEmpresa;
import pe.loschaskis.dto.MensajeCorreo;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.Comprobante;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.ComprobanteRepositorio;
import pe.loschaskis.repositorio.VentaRepositorio;
import pe.loschaskis.util.GeneradorComprobantePdf;
import pe.loschaskis.util.PasajesPdf;
import org.springframework.beans.factory.annotation.Value;

// Correo de la compra: pasajes y comprobante en PDF
@Service
public class CompraCorreoServicio {

    private static final Logger log = LoggerFactory.getLogger(CompraCorreoServicio.class);
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es-PE"));

    private final VentaRepositorio ventaRepositorio;
    private final BoletoRepositorio boletoRepositorio;
    private final ComprobanteRepositorio comprobanteRepositorio;
    private final CorreoServicio correoServicio;
    private final SpringTemplateEngine motorPlantillas;
    private final PropiedadesEmpresa empresa;
    private final String urlPublica;

    public CompraCorreoServicio(VentaRepositorio ventaRepositorio, BoletoRepositorio boletoRepositorio,
                                ComprobanteRepositorio comprobanteRepositorio, CorreoServicio correoServicio,
                                SpringTemplateEngine motorPlantillas, PropiedadesEmpresa empresa,
                                @Value("${chaskis.url-publica}") String urlPublica) {
        this.ventaRepositorio = ventaRepositorio;
        this.boletoRepositorio = boletoRepositorio;
        this.comprobanteRepositorio = comprobanteRepositorio;
        this.correoServicio = correoServicio;
        this.motorPlantillas = motorPlantillas;
        this.empresa = empresa;
        this.urlPublica = urlPublica;
    }

    // Envía la compra recién pagada; si falla, la compra sigue válida
    @Transactional
    public boolean enviarSinFallar(Long ventaId) {
        try {
            enviar(ventaId);
            return true;
        } catch (RuntimeException e) {
            log.warn("No se pudo enviar el correo de la compra {}: {}", ventaId, e.getMessage());
            return false;
        }
    }

    // Reenvío pedido por el cliente: como máximo una vez por minuto
    @Transactional
    public void reenviar(String codigo) {
        Venta venta = ventaRepositorio.findByCodigo(codigo)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe esa compra"));
        if (venta.getCorreoEnviadoEn() != null
                && Duration.between(venta.getCorreoEnviadoEn(), LocalDateTime.now()).getSeconds() < 60) {
            throw new ReglaNegocioExcepcion("El correo se envió hace menos de un minuto. Espera un momento");
        }
        enviar(venta.getId());
    }

    private void enviar(Long ventaId) {
        Venta venta = ventaRepositorio.findById(ventaId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe esa compra"));
        // Las compras de demostración usan correos ficticios
        if (venta.getCorreoContacto().toLowerCase().endsWith("@correo-demo.pe")) {
            throw new ReglaNegocioExcepcion("Es una compra de demostración: no se envían correos a cuentas ficticias");
        }
        List<Boleto> boletos = boletoRepositorio.findByVentaIdOrderByNumeroAsiento(ventaId);
        Comprobante comprobante = comprobanteRepositorio.findByVentaId(ventaId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Esta compra no tiene comprobante"));

        Context contexto = new Context();
        contexto.setVariable("venta", venta);
        contexto.setVariable("boletos", boletos);
        contexto.setVariable("comprobante", comprobante);
        contexto.setVariable("enlace", urlPublica + "/mis-reservas/" + venta.getCodigo());
        String ruta = venta.getViaje().getRuta().getTerminalOrigen().getCiudad() + " → "
                + venta.getViaje().getRuta().getTerminalDestino().getCiudad();
        String asunto = "Tus pasajes Los Chaskis · " + venta.getCodigo() + " · " + ruta + ", "
                + DIA_MES.format(venta.getViaje().getSalida()).replace(".", "");
        MensajeCorreo mensaje = new MensajeCorreo(venta.getCorreoContacto(), asunto,
                motorPlantillas.process("correo/compra", contexto))
                .adjuntar("pasajes-" + venta.getCodigo() + ".pdf", PasajesPdf.generar(venta, boletos), "application/pdf")
                .adjuntar(comprobante.getSerie() + "-" + String.format("%06d", comprobante.getNumero()) + ".pdf",
                        GeneradorComprobantePdf.generar(venta, comprobante, boletos, empresa), "application/pdf");
        correoServicio.enviar(mensaje);
        venta.setCorreoEnviadoEn(LocalDateTime.now());
        ventaRepositorio.save(venta);
    }
}
