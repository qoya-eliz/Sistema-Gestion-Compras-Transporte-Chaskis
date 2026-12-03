package pe.loschaskis.controlador.portal;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import pe.loschaskis.dto.ConsultaDocumentoDto;
import pe.loschaskis.servicio.ConsultaDocumentoServicio;

// JSON para llenar nombres (DNI) y razón social (RUC); el token nunca sale del servidor
@RestController
public class ConsultaDocumentoControlador {

    private static final int MAXIMO_POR_MINUTO = 30;

    private final ConsultaDocumentoServicio consultaDocumentoServicio;
    // Consultas por dirección en el minuto actual: {minuto, cantidad}
    private final Map<String, long[]> consultas = new ConcurrentHashMap<>();

    public ConsultaDocumentoControlador(ConsultaDocumentoServicio consultaDocumentoServicio) {
        this.consultaDocumentoServicio = consultaDocumentoServicio;
    }

    @GetMapping("/consulta-dni/{numero}")
    public ResponseEntity<ConsultaDocumentoDto> consultarDni(@PathVariable String numero, HttpServletRequest peticion) {
        if (superaLimite(peticion.getRemoteAddr())) {
            return ResponseEntity.ok(new ConsultaDocumentoDto(ConsultaDocumentoDto.Estado.NO_DISPONIBLE));
        }
        return ResponseEntity.ok(consultaDocumentoServicio.consultarDni(numero));
    }

    @GetMapping("/consulta-ruc/{numero}")
    public ResponseEntity<ConsultaDocumentoDto> consultarRuc(@PathVariable String numero, HttpServletRequest peticion) {
        if (superaLimite(peticion.getRemoteAddr())) {
            return ResponseEntity.ok(new ConsultaDocumentoDto(ConsultaDocumentoDto.Estado.NO_DISPONIBLE));
        }
        return ResponseEntity.ok(consultaDocumentoServicio.consultarRuc(numero));
    }

    // Evita que alguien gaste la cuota de apiperu.dev
    private boolean superaLimite(String direccion) {
        long minuto = System.currentTimeMillis() / 60000;
        if (consultas.size() > 5000) {
            consultas.clear();
        }
        long[] dato = consultas.compute(direccion, (clave, actual) ->
                (actual == null || actual[0] != minuto) ? new long[] {minuto, 1} : new long[] {minuto, actual[1] + 1});
        return dato[1] > MAXIMO_POR_MINUTO;
    }
}
