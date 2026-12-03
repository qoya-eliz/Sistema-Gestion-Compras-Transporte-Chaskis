package pe.loschaskis.servicio;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import pe.loschaskis.dto.ConsultaDocumentoDto;
import pe.loschaskis.dto.ConsultaDocumentoDto.Estado;

// Consulta de DNI y RUC en apiperu.dev con token Bearer
@Service
public class ConsultaDocumentoServicio {

    private static final Logger log = LoggerFactory.getLogger(ConsultaDocumentoServicio.class);
    private static final int TOPE_CACHE = 500;

    private final RestTemplate restTemplate;
    private final String token;
    private final String urlBase;

    // Respuestas guardadas en memoria para no repetir la misma consulta
    private final Map<String, ConsultaDocumentoDto> cache = new ConcurrentHashMap<>();

    public ConsultaDocumentoServicio(RestTemplate restTemplate, @Value("${apiperu.token:}") String token,
                                     @Value("${apiperu.url}") String urlBase) {
        this.restTemplate = restTemplate;
        this.token = token;
        this.urlBase = urlBase;
    }

    public ConsultaDocumentoDto consultarDni(String numero) {
        if (numero == null || !numero.matches("\\d{8}")) {
            return new ConsultaDocumentoDto(Estado.NO_ENCONTRADO);
        }
        return consultar("DNI:" + numero, urlBase + "/dni", Map.of("dni", numero), true);
    }

    public ConsultaDocumentoDto consultarRuc(String numero) {
        if (numero == null || !numero.matches("\\d{11}")) {
            return new ConsultaDocumentoDto(Estado.NO_ENCONTRADO);
        }
        return consultar("RUC:" + numero, urlBase + "/ruc", Map.of("ruc", numero), false);
    }

    private ConsultaDocumentoDto consultar(String clave, String url, Map<String, String> cuerpo, boolean esDni) {
        ConsultaDocumentoDto guardada = cache.get(clave);
        if (guardada != null) {
            return guardada;
        }
        if (token == null || token.isBlank()) {
            log.warn("Falta APIPERU_TOKEN: la consulta de documentos no está disponible");
            return new ConsultaDocumentoDto(Estado.NO_DISPONIBLE);
        }

        try {
            HttpHeaders cabecera = new HttpHeaders();
            cabecera.setBearerAuth(token);
            cabecera.setContentType(MediaType.APPLICATION_JSON);
            cabecera.setAccept(List.of(MediaType.APPLICATION_JSON));
            ResponseEntity<Map> respuesta = restTemplate.exchange(url, HttpMethod.POST,
                    new HttpEntity<>(cuerpo, cabecera), Map.class);

            ConsultaDocumentoDto resultado = leerRespuesta(respuesta.getBody(), esDni);
            guardar(clave, resultado);
            return resultado;
        } catch (HttpClientErrorException e) {
            HttpStatusCode codigo = e.getStatusCode();
            // 404: el número no existe y se guarda. 422 puede ser otro problema, no se guarda
            if (codigo.value() == 404) {
                ConsultaDocumentoDto noExiste = new ConsultaDocumentoDto(Estado.NO_ENCONTRADO);
                guardar(clave, noExiste);
                return noExiste;
            }
            if (codigo.value() == 422) {
                return new ConsultaDocumentoDto(Estado.NO_ENCONTRADO);
            }
            log.error("apiperu.dev respondió {} (revisa el token o la cuota)", codigo.value());
            return new ConsultaDocumentoDto(Estado.NO_DISPONIBLE);
        } catch (Exception e) {
            log.error("No se pudo consultar apiperu.dev: {}", e.getMessage());
            return new ConsultaDocumentoDto(Estado.NO_DISPONIBLE);
        }
    }

    // Interpreta el JSON: { "success": true, "data": { ... } }
    private ConsultaDocumentoDto leerRespuesta(Map<?, ?> cuerpo, boolean esDni) {
        if (cuerpo == null || !(cuerpo.get("data") instanceof Map<?, ?> datos) || Boolean.FALSE.equals(cuerpo.get("success"))) {
            return new ConsultaDocumentoDto(Estado.NO_ENCONTRADO);
        }
        if (esDni) {
            String nombres = texto(datos, "nombres");
            String apellidos = (texto(datos, "apellido_paterno") + " " + texto(datos, "apellido_materno")).trim();
            if (nombres.isEmpty()) {
                return new ConsultaDocumentoDto(Estado.NO_ENCONTRADO);
            }
            return ConsultaDocumentoDto.persona(mayusculaInicial(nombres), mayusculaInicial(apellidos));
        }
        String razon = texto(datos, "nombre_o_razon_social");
        String direccion = texto(datos, "direccion_completa");
        if (direccion.isEmpty()) {
            direccion = texto(datos, "direccion");
        }
        if (razon.isEmpty()) {
            return new ConsultaDocumentoDto(Estado.NO_ENCONTRADO);
        }
        return ConsultaDocumentoDto.empresa(razon, direccion);
    }

    private String texto(Map<?, ?> datos, String clave) {
        Object valor = datos.get(clave);
        return valor == null ? "" : valor.toString().trim();
    }

    // «JUAN CARLOS» pasa a «Juan Carlos»
    private String mayusculaInicial(String texto) {
        StringBuilder resultado = new StringBuilder();
        for (String palabra : texto.toLowerCase().split("\\s+")) {
            if (palabra.isEmpty()) {
                continue;
            }
            if (resultado.length() > 0) {
                resultado.append(' ');
            }
            resultado.append(Character.toUpperCase(palabra.charAt(0))).append(palabra.substring(1));
        }
        return resultado.toString();
    }

    private void guardar(String clave, ConsultaDocumentoDto resultado) {
        if (cache.size() >= TOPE_CACHE) {
            cache.clear();
        }
        cache.put(clave, resultado);
    }
}
