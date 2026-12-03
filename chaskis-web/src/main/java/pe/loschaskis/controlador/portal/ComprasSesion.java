package pe.loschaskis.controlador.portal;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.http.HttpSession;

import pe.loschaskis.configuracion.UsuarioSesion;
import pe.loschaskis.dto.CompraEnCurso;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.modelo.enumeracion.EstadoViaje;

// Lo que el portal guarda en la sesión: compra en curso y compras que esta persona puede ver
public final class ComprasSesion {

    public static final String COMPRA = "compraEnCurso";
    public static final String PROPIAS = "comprasPropias";
    public static final String VERIFICADAS = "comprasVerificadas";
    public static final String VINCULABLE = "compraVinculable";
    public static final String INTENTOS = "intentosMisReservas";
    private static final int MAXIMO_INTENTOS = 5;
    private static final long VENTANA_MS = 10 * 60 * 1000L;

    private ComprasSesion() {
    }

    public static CompraEnCurso compra(HttpSession sesion) {
        return (CompraEnCurso) sesion.getAttribute(COMPRA);
    }

    @SuppressWarnings("unchecked")
    public static void agregar(HttpSession sesion, String atributo, String codigo) {
        Set<String> codigos = (Set<String>) sesion.getAttribute(atributo);
        if (codigos == null) {
            codigos = new HashSet<>();
        }
        codigos.add(codigo);
        sesion.setAttribute(atributo, codigos);
    }

    @SuppressWarnings("unchecked")
    private static boolean contiene(HttpSession sesion, String atributo, String codigo) {
        Set<String> codigos = (Set<String>) sesion.getAttribute(atributo);
        return codigos != null && codigos.contains(codigo);
    }

    // Puede ver la compra quien la hizo en esta sesión, la verificó o es el cliente dueño
    public static boolean puedeVer(HttpSession sesion, Venta venta, UsuarioSesion usuario) {
        if (usuario != null && venta.getUsuario() != null && venta.getUsuario().getId().equals(usuario.getId())) {
            return true;
        }
        return contiene(sesion, PROPIAS, venta.getCodigo()) || contiene(sesion, VERIFICADAS, venta.getCodigo());
    }

    // Estado calculado: CONFIRMADA, REPROGRAMADO o VIAJO
    public static String estado(Venta venta) {
        if (venta.getViaje().getSalidaReal() != null
                || !venta.getViaje().getSalida().isAfter(java.time.LocalDateTime.now())) {
            return "VIAJO";
        }
        return venta.getViaje().getEstado() == EstadoViaje.REPROGRAMADO ? "REPROGRAMADO" : "CONFIRMADA";
    }

    public static boolean yaSalio(Venta venta) {
        return "VIAJO".equals(estado(venta));
    }

    // Intentos fallidos de los últimos 10 minutos
    @SuppressWarnings("unchecked")
    public static boolean bloqueado(HttpSession sesion) {
        List<Long> intentos = (List<Long>) sesion.getAttribute(INTENTOS);
        if (intentos == null) {
            return false;
        }
        long limite = System.currentTimeMillis() - VENTANA_MS;
        intentos.removeIf(momento -> momento < limite);
        sesion.setAttribute(INTENTOS, intentos);
        return intentos.size() >= MAXIMO_INTENTOS;
    }

    @SuppressWarnings("unchecked")
    public static void registrarFallo(HttpSession sesion) {
        List<Long> intentos = (List<Long>) sesion.getAttribute(INTENTOS);
        if (intentos == null) {
            intentos = new ArrayList<>();
        }
        intentos.add(System.currentTimeMillis());
        sesion.setAttribute(INTENTOS, intentos);
    }

    // Correo con las 3 primeras letras: eli•••••@gmail.com
    public static String enmascararCorreo(String correo) {
        int arroba = correo.indexOf('@');
        if (arroba < 1) {
            return correo;
        }
        String usuario = correo.substring(0, arroba);
        return usuario.substring(0, Math.min(3, usuario.length())) + "•••••" + correo.substring(arroba);
    }

    // Documento con los últimos 3 caracteres: •••••678
    public static String enmascararDocumento(String documento) {
        if (documento == null || documento.length() <= 3) {
            return documento;
        }
        return "•".repeat(documento.length() - 3) + documento.substring(documento.length() - 3);
    }
}
