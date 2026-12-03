package pe.loschaskis.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.dto.CompraEnCurso;
import pe.loschaskis.dto.FormularioPago;
import pe.loschaskis.dto.PasajeroCompra;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.excepcion.ReservaVencidaExcepcion;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.Comprobante;
import pe.loschaskis.modelo.ReservaTemporal;
import pe.loschaskis.modelo.Tarifa;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.modelo.enumeracion.EstadoEmbarque;
import pe.loschaskis.modelo.enumeracion.TipoComprobante;
import pe.loschaskis.modelo.enumeracion.TipoDocumento;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.ComprobanteRepositorio;
import pe.loschaskis.repositorio.CorrelativoRepositorio;
import pe.loschaskis.repositorio.ReservaTemporalRepositorio;
import pe.loschaskis.repositorio.TarifaRepositorio;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import pe.loschaskis.repositorio.VentaRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;
import pe.loschaskis.util.ValidadorDocumento;

// Pago simulado: una sola transacción crea venta, boletos y comprobante
@Service
public class CompraServicio {

    private static final BigDecimal IGV = new BigDecimal("1.18");
    private static final DateTimeFormatter FECHA_CODIGO = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final ViajeRepositorio viajeRepositorio;
    private final ReservaTemporalRepositorio reservaRepositorio;
    private final TarifaRepositorio tarifaRepositorio;
    private final VentaRepositorio ventaRepositorio;
    private final BoletoRepositorio boletoRepositorio;
    private final ComprobanteRepositorio comprobanteRepositorio;
    private final CorrelativoRepositorio correlativoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ViajePublicoServicio viajePublicoServicio;

    public CompraServicio(ViajeRepositorio viajeRepositorio, ReservaTemporalRepositorio reservaRepositorio,
                          TarifaRepositorio tarifaRepositorio, VentaRepositorio ventaRepositorio,
                          BoletoRepositorio boletoRepositorio, ComprobanteRepositorio comprobanteRepositorio,
                          CorrelativoRepositorio correlativoRepositorio, UsuarioRepositorio usuarioRepositorio,
                          ViajePublicoServicio viajePublicoServicio) {
        this.viajeRepositorio = viajeRepositorio;
        this.reservaRepositorio = reservaRepositorio;
        this.tarifaRepositorio = tarifaRepositorio;
        this.ventaRepositorio = ventaRepositorio;
        this.boletoRepositorio = boletoRepositorio;
        this.comprobanteRepositorio = comprobanteRepositorio;
        this.correlativoRepositorio = correlativoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.viajePublicoServicio = viajePublicoServicio;
    }

    // Mensaje de error de los datos del comprobante, o nulo si están completos
    public String validarComprobante(FormularioPago pago) {
        if (pago.getTipoComprobante() == TipoComprobante.FACTURA) {
            if (pago.getRuc() == null || !pago.getRuc().matches("\\d{11}")) {
                return "El RUC tiene 11 dígitos";
            }
            if (vacio(pago.getRazonSocial()) || vacio(pago.getDireccionFiscal())) {
                return "Completa la razón social y la dirección fiscal";
            }
            return null;
        }
        TipoDocumento tipo = pago.getTipoDocumento() == null ? TipoDocumento.DNI : pago.getTipoDocumento();
        if (pago.getNumeroDocumento() == null || !ValidadorDocumento.esValido(tipo, pago.getNumeroDocumento().trim())) {
            return ValidadorDocumento.mensaje(tipo);
        }
        return vacio(pago.getNombreCliente()) ? "Escribe el nombre del titular de la boleta" : null;
    }

    @Transactional
    public Venta pagar(CompraEnCurso compra, FormularioPago pago, Long usuarioId) {
        if (compra == null || compra.getToken() == null || compra.getPasajeros().size() != compra.getAsientos().size()) {
            throw new ReservaVencidaExcepcion("No hay una compra en curso");
        }
        String error = validarComprobante(pago);
        if (error != null) {
            throw new ReglaNegocioExcepcion(error);
        }
        // El viaje se bloquea: ningún otro pago o reserva avanza a la vez sobre el mismo bus
        Viaje viaje = viajeRepositorio.bloquearPorId(compra.getViajeId())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe ese viaje"));
        if (!viajePublicoServicio.seVende(viaje)) {
            throw new ReglaNegocioExcepcion("Ese viaje ya salió");
        }
        List<ReservaTemporal> reservas = reservaRepositorio.bloquearDeSesion(viaje.getId(), compra.getToken());
        LocalDateTime ahora = LocalDateTime.now();
        if (reservas.size() != compra.getAsientos().size() || reservas.stream().anyMatch(r -> !r.getExpiraEn().isAfter(ahora))) {
            throw new ReservaVencidaExcepcion("Tu tiempo terminó. Los asientos se liberaron");
        }
        Tarifa tarifa = tarifaRepositorio.findByRutaIdAndServicioId(viaje.getRuta().getId(), viaje.getServicio().getId())
                .orElseThrow(() -> new ReglaNegocioExcepcion("El viaje no tiene tarifa"));

        int cantidad = compra.getAsientos().size();
        BigDecimal total = tarifa.getPrecio().multiply(BigDecimal.valueOf(cantidad));

        Venta venta = new Venta();
        String dia = ahora.format(FECHA_CODIGO);
        int numeroVenta = correlativoRepositorio.siguienteCorrelativo("VENTA-" + dia);
        venta.setCodigo("CHK" + dia + String.format("%04d", numeroVenta));
        venta.setViaje(viaje);
        venta.setUsuario(usuarioId == null ? null : usuarioRepositorio.getReferenceById(usuarioId));
        venta.setCorreoContacto(compra.getCorreo().trim().toLowerCase());
        venta.setCelularContacto(compra.getCelular());
        venta.setMetodoPago(pago.getMetodo());
        venta.setCantidadPasajes(cantidad);
        venta.setTotal(total);
        venta.setFecha(ahora);
        ventaRepositorio.save(venta);

        for (int i = 0; i < cantidad; i++) {
            PasajeroCompra pasajero = compra.getPasajeros().get(i);
            Integer asiento = compra.getAsientos().get(i);
            Boleto boleto = new Boleto();
            boleto.setVenta(venta);
            boleto.setViaje(viaje);
            boleto.setNumeroAsiento(asiento);
            boleto.setCodigo(venta.getCodigo() + "-" + String.format("%02d", asiento));
            boleto.setTipoDocumento(pasajero.getTipoDocumento());
            boleto.setNumeroDocumento(pasajero.getNumeroDocumento().trim());
            boleto.setNombres(pasajero.getNombres().trim());
            boleto.setApellidos(pasajero.getApellidos().trim());
            boleto.setPrecio(tarifa.getPrecio());
            boleto.setEstadoEmbarque(EstadoEmbarque.PENDIENTE);
            boletoRepositorio.save(boleto);
        }

        comprobanteRepositorio.save(armarComprobante(venta, pago, total, ahora));
        // Los asientos pasan a vendidos: la reserva ya no hace falta
        reservaRepositorio.deleteAll(reservas);
        try {
            boletoRepositorio.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ReglaNegocioExcepcion("Uno de los asientos acaba de ser comprado por otra persona");
        }
        return venta;
    }

    private Comprobante armarComprobante(Venta venta, FormularioPago pago, BigDecimal total, LocalDateTime ahora) {
        boolean factura = pago.getTipoComprobante() == TipoComprobante.FACTURA;
        String serie = factura ? "F001" : "B001";
        Comprobante comprobante = new Comprobante();
        comprobante.setVenta(venta);
        comprobante.setTipo(pago.getTipoComprobante());
        comprobante.setSerie(serie);
        comprobante.setNumero(correlativoRepositorio.siguienteCorrelativo(serie));
        if (factura) {
            comprobante.setTipoDocumentoCliente("RUC");
            comprobante.setDocumentoCliente(pago.getRuc().trim());
            comprobante.setNombreCliente(pago.getRazonSocial().trim());
            comprobante.setDireccionFiscal(pago.getDireccionFiscal().trim());
        } else {
            TipoDocumento tipo = pago.getTipoDocumento() == null ? TipoDocumento.DNI : pago.getTipoDocumento();
            comprobante.setTipoDocumentoCliente(tipo == TipoDocumento.DNI ? "DNI" : tipo == TipoDocumento.PASAPORTE ? "PAS" : "CE");
            comprobante.setDocumentoCliente(pago.getNumeroDocumento().trim());
            comprobante.setNombreCliente(pago.getNombreCliente().trim());
        }
        BigDecimal subtotal = total.divide(IGV, 2, RoundingMode.HALF_UP);
        comprobante.setSubtotal(subtotal);
        comprobante.setIgv(total.subtract(subtotal));
        comprobante.setTotal(total);
        comprobante.setEmitidoEn(ahora);
        return comprobante;
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
