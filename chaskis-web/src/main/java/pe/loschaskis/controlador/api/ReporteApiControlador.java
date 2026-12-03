package pe.loschaskis.controlador.api;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import pe.loschaskis.dto.ComparativoDto;
import pe.loschaskis.dto.IndicadorDto;
import pe.loschaskis.dto.ManifiestoDto;
import pe.loschaskis.dto.MedioPagoDto;
import pe.loschaskis.dto.ResumenDto;
import pe.loschaskis.dto.RutaIngresoDto;
import pe.loschaskis.dto.VentaDiariaDto;
import pe.loschaskis.dto.ViajeListadoDto;
import pe.loschaskis.servicio.DashboardServicio;
import pe.loschaskis.servicio.EmbarqueServicio;
import pe.loschaskis.servicio.ReporteServicio;
import pe.loschaskis.servicio.ViajeServicio;

// Datos de análisis en JSON (solo lectura): reutilizan los servicios del panel
@RestController
@RequestMapping("/api")
public class ReporteApiControlador {

    private final DashboardServicio dashboardServicio;
    private final ReporteServicio reporteServicio;
    private final EmbarqueServicio embarqueServicio;
    private final ViajeServicio viajeServicio;

    public ReporteApiControlador(DashboardServicio dashboardServicio, ReporteServicio reporteServicio,
                                 EmbarqueServicio embarqueServicio, ViajeServicio viajeServicio) {
        this.dashboardServicio = dashboardServicio;
        this.reporteServicio = reporteServicio;
        this.embarqueServicio = embarqueServicio;
        this.viajeServicio = viajeServicio;
    }

    @GetMapping("/reportes/resumen")
    public ResumenDto resumen() {
        IndicadorDto datos = dashboardServicio.indicadores();
        return new ResumenDto(datos.getIngresosHoy(), datos.getPasajesHoy(), datos.getSalidasHoy(),
                datos.getOcupacionHoy());
    }

    // Sin fechas: los últimos 30 días
    @GetMapping("/reportes/ventas-por-dia")
    public List<VentaDiariaDto> ventasPorDia(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        LocalDate[] rango = rango(desde, hasta);
        return reporteServicio.ventasPorDia(rango[0], rango[1]);
    }

    @GetMapping("/reportes/ingresos-por-ruta")
    public List<RutaIngresoDto> ingresosPorRuta(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        LocalDate[] rango = rango(desde, hasta);
        return reporteServicio.ingresosPorRuta(rango[0], rango[1]);
    }

    @GetMapping("/reportes/medios-pago")
    public List<MedioPagoDto> mediosDePago(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        LocalDate[] rango = rango(desde, hasta);
        return reporteServicio.mediosDePago(rango[0], rango[1]);
    }

    // mes con formato 2026-01; sin él, el mes actual
    @GetMapping("/reportes/comparativo-mensual")
    public ComparativoDto comparativoMensual(@RequestParam(required = false) YearMonth mes) {
        return reporteServicio.comparativoMensual(mes == null ? YearMonth.now() : mes);
    }

    // Para elegir un viaje en React (los de una fecha)
    @GetMapping("/viajes/listar")
    public List<ViajeListadoDto> listarViajes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return viajeServicio.listar(fecha == null ? LocalDate.now() : fecha, null, null, null, Pageable.unpaged())
                .getContent();
    }

    // JSON anidado: choferes y pasajeros dentro del viaje
    @GetMapping("/viajes/{id}/manifiesto")
    public ManifiestoDto manifiesto(@PathVariable Long id) {
        return embarqueServicio.manifiestoAnidado(id);
    }

    private LocalDate[] rango(LocalDate desde, LocalDate hasta) {
        LocalDate fin = hasta == null ? LocalDate.now() : hasta;
        LocalDate inicio = desde == null ? fin.minusDays(29) : desde;
        if (inicio.isAfter(fin)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha «desde» no puede ser posterior a «hasta»");
        }
        return new LocalDate[] {inicio, fin};
    }
}
