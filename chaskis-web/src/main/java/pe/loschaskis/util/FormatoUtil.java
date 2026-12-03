package pe.loschaskis.util;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

// Formatos comunes: soles, fechas y duración
public final class FormatoUtil {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private FormatoUtil() {
    }

    // S/ 1,250.50
    public static String soles(BigDecimal monto) {
        BigDecimal valor = monto == null ? BigDecimal.ZERO : monto;
        return String.format(Locale.US, "S/ %,.2f", valor);
    }

    public static String fechaHora(LocalDateTime fecha) {
        return fecha == null ? "" : FECHA_HORA.format(fecha);
    }

    // 24/01 17:00
    public static String fechaCorta(LocalDateTime fecha) {
        return fecha == null ? "" : FECHA_CORTA.format(fecha);
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : FECHA.format(fecha);
    }

    // 1380 minutos pasan a «23 h»; 1410, a «23 h 30 min»
    public static String duracion(int minutos) {
        int horas = minutos / 60;
        int resto = minutos % 60;
        return resto == 0 ? horas + " h" : horas + " h " + resto + " min";
    }

    // ECONOMICO pasa a «Económico»
    public static String nombreServicio(String nombre) {
        if (nombre == null) {
            return "";
        }
        return switch (nombre) {
            case "ECONOMICO" -> "Económico";
            case "EJECUTIVO" -> "Ejecutivo";
            case "VIP" -> "VIP";
            default -> nombre.substring(0, 1) + nombre.substring(1).toLowerCase();
        };
    }

    // ---------- Apoyo de los listados del panel ----------

    // Filtro Activos / Inactivos / Todos: por defecto solo los activos; null significa todos
    public static Boolean filtroActivo(String valor) {
        if ("todos".equals(valor)) {
            return null;
        }
        return !"inactivos".equals(valor);
    }

    // Páginas de 10 filas (el número llega desde 1)
    public static Pageable pagina(int numero) {
        return PageRequest.of(Math.max(numero, 1) - 1, 10);
    }

    // Parámetros de la consulta sin «pagina»: sirven para los enlaces de paginación y de PDF
    public static String consultaSinPagina(HttpServletRequest peticion) {
        StringBuilder consulta = new StringBuilder();
        for (Map.Entry<String, String[]> parametro : peticion.getParameterMap().entrySet()) {
            if (parametro.getKey().equals("pagina")) {
                continue;
            }
            for (String valor : parametro.getValue()) {
                if (valor != null && !valor.isBlank()) {
                    if (consulta.length() > 0) {
                        consulta.append('&');
                    }
                    consulta.append(URLEncoder.encode(parametro.getKey(), StandardCharsets.UTF_8)).append('=')
                            .append(URLEncoder.encode(valor, StandardCharsets.UTF_8));
                }
            }
        }
        return consulta.toString();
    }

    // «Activos», «Inactivos» o «Todos» para la línea de filtros del PDF
    public static String textoActivo(String valor) {
        return "todos".equals(valor) ? "Todos" : "inactivos".equals(valor) ? "Inactivos" : "Activos";
    }

    // «Juan Carlos» y «Quispe Huamán» pasan a «J. Quispe»
    public static String nombreCorto(String nombres, String apellidos) {
        String inicial = (nombres == null || nombres.isBlank()) ? "" : nombres.trim().substring(0, 1) + ". ";
        String apellido = (apellidos == null || apellidos.isBlank()) ? "" : apellidos.trim().split("\\s+")[0];
        return inicial + apellido;
    }

    // Icono de Bootstrap Icons para cada cosa que incluye un servicio
    public static String iconoIncluye(String texto) {
        String t = texto == null ? "" : texto.toLowerCase();
        if (t.contains("usb")) {
            return "bi-usb-plug";
        }
        if (t.contains("pantalla")) {
            return "bi-tv";
        }
        if (t.contains("refrigerio") || t.contains("cena") || t.contains("desayuno")) {
            return "bi-cup-hot";
        }
        if (t.contains("manta")) {
            return "bi-moon-stars";
        }
        if (t.contains("aire")) {
            return "bi-snow";
        }
        if (t.contains("baño")) {
            return "bi-droplet";
        }
        return "bi-check2-circle";
    }

    // «Sáb 24 ene 2026»
    public static String fechaLarga(java.time.temporal.TemporalAccessor fecha) {
        return mayuscula(DateTimeFormatter.ofPattern("EEE d MMM yyyy", LOCAL_ES).format(fecha).replace(".", ""));
    }

    // «Sáb 24 ene»
    public static String diaMes(java.time.temporal.TemporalAccessor fecha) {
        return mayuscula(DateTimeFormatter.ofPattern("EEE d MMM", LOCAL_ES).format(fecha).replace(".", ""));
    }

    // «17:00»
    public static String hora(LocalDateTime fecha) {
        return DateTimeFormatter.ofPattern("HH:mm").format(fecha);
    }

    private static final java.util.Locale LOCAL_ES = java.util.Locale.forLanguageTag("es-PE");

    private static String mayuscula(String texto) {
        return texto.isEmpty() ? texto : Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
