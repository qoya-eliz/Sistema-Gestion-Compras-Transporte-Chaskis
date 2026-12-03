package pe.loschaskis.servicio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pe.loschaskis.dto.VentaListadoDto;
import pe.loschaskis.dto.VentaTotalesDto;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.Comprobante;
import pe.loschaskis.modelo.Venta;
import pe.loschaskis.modelo.enumeracion.MetodoPago;
import pe.loschaskis.modelo.enumeracion.TipoComprobante;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.ComprobanteRepositorio;
import pe.loschaskis.repositorio.VentaRepositorio;

// Ventas: solo consulta, comprobante y reenvío del correo
@Service
public class VentaServicio {

    private final VentaRepositorio ventaRepositorio;
    private final BoletoRepositorio boletoRepositorio;
    private final ComprobanteRepositorio comprobanteRepositorio;
    private final CompraCorreoServicio compraCorreoServicio;

    public VentaServicio(VentaRepositorio ventaRepositorio, BoletoRepositorio boletoRepositorio,
                         ComprobanteRepositorio comprobanteRepositorio, CompraCorreoServicio compraCorreoServicio) {
        this.ventaRepositorio = ventaRepositorio;
        this.boletoRepositorio = boletoRepositorio;
        this.comprobanteRepositorio = comprobanteRepositorio;
        this.compraCorreoServicio = compraCorreoServicio;
    }

    public Page<VentaListadoDto> listar(LocalDate desde, LocalDate hasta, Long rutaId, MetodoPago metodo,
                                        TipoComprobante tipo, String documento, Pageable pagina) {
        return ventaRepositorio.listar(inicio(desde), fin(hasta), rutaId, metodo, tipo, vacioANulo(documento), pagina);
    }

    // Cantidad, total, subtotal sin IGV e IGV de lo filtrado
    public VentaTotalesDto totales(LocalDate desde, LocalDate hasta, Long rutaId, MetodoPago metodo,
                                   TipoComprobante tipo, String documento) {
        return ventaRepositorio.totales(inicio(desde), fin(hasta), rutaId, metodo, tipo, vacioANulo(documento));
    }

    public Venta buscar(Long id) {
        return ventaRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe esa venta"));
    }

    public List<Boleto> boletos(Long ventaId) {
        return boletoRepositorio.findByVentaIdOrderByNumeroAsiento(ventaId);
    }

    public Comprobante comprobante(Long ventaId) {
        return comprobanteRepositorio.findByVentaId(ventaId)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Esta venta no tiene comprobante"));
    }

    // Reenvía el mismo correo de la compra, con los PDF adjuntos
    public void reenviarCorreo(Long ventaId) {
        compraCorreoServicio.reenviar(buscar(ventaId).getCodigo());
    }

    // Sin fecha se toma todo el historial
    private LocalDateTime inicio(LocalDate fecha) {
        return fecha == null ? LocalDateTime.of(2000, 1, 1, 0, 0) : fecha.atStartOfDay();
    }

    private LocalDateTime fin(LocalDate fecha) {
        return fecha == null ? LocalDateTime.of(2100, 1, 1, 0, 0) : fecha.plusDays(1).atStartOfDay();
    }

    private String vacioANulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
