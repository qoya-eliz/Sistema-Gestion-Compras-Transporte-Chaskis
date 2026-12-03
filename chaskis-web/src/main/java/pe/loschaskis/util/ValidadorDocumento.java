package pe.loschaskis.util;

import pe.loschaskis.modelo.enumeracion.TipoDocumento;

// Reglas del número según el tipo de documento
public final class ValidadorDocumento {

    private ValidadorDocumento() {
    }

    // DNI: 8 dígitos. Carné: 9 dígitos. Pasaporte: 6 a 12 letras o números
    public static boolean esValido(TipoDocumento tipo, String numero) {
        if (tipo == null || numero == null) {
            return false;
        }
        return switch (tipo) {
            case DNI -> numero.matches("\\d{8}");
            case CARNE_EXTRANJERIA -> numero.matches("\\d{9}");
            case PASAPORTE -> numero.matches("[A-Za-z0-9]{6,12}");
        };
    }

    public static String mensaje(TipoDocumento tipo) {
        if (tipo == TipoDocumento.DNI) {
            return "El DNI debe tener 8 dígitos";
        }
        if (tipo == TipoDocumento.CARNE_EXTRANJERIA) {
            return "El carné de extranjería debe tener 9 dígitos";
        }
        return "El pasaporte debe tener de 6 a 12 letras o números";
    }

    // Solo acepta rutas internas (evita redirigir a otros sitios)
    public static boolean esRutaInterna(String ruta) {
        return ruta != null && ruta.startsWith("/") && !ruta.startsWith("//") && !ruta.contains("\\");
    }
}
