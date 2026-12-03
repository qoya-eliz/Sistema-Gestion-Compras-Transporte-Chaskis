package pe.loschaskis.controlador.admin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.loschaskis.configuracion.UsuarioSesion;
import pe.loschaskis.dto.MedioPagoDto;
import pe.loschaskis.dto.OcupacionServicioProyeccion;
import pe.loschaskis.dto.PasajesFechaDto;
import pe.loschaskis.dto.RutaIngresoDto;
import pe.loschaskis.dto.VentaDiariaDto;
import pe.loschaskis.servicio.ReporteServicio;
import pe.loschaskis.util.FormatoUtil;
import pe.loschaskis.util.GeneradorPdf;

// C7 Reportes: 6 reportes por rango de fechas, cada uno con gráfico y tabla
@Controller
@RequestMapping("/admin/reportes")
public class ReporteControlador {

    private final ReporteServicio reporteServicio;

    public ReporteControlador(ReporteServicio reporteServicio) {
        this.reporteServicio = reporteServicio;
    }

    @GetMapping({"", "/listar"})
    public String listar(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                         Model model) {
        LocalDate fin = hasta == null ? LocalDate.now() : hasta;
        LocalDate inicio = desde == null ? fin.minusDays(29) : desde;
        if (inicio.isAfter(fin)) {
            model.addAttribute("mensajeError", "La fecha inicial no puede ser posterior a la final");
            inicio = fin.minusDays(29);
        }
        List<VentaDiariaDto> ventasPorDia = reporteServicio.ventasPorDia(inicio, fin);
        List<RutaIngresoDto> ingresosPorRuta = reporteServicio.ingresosPorRuta(inicio, fin);
        List<MedioPagoDto> mediosDePago = reporteServicio.mediosDePago(inicio, fin);
        List<OcupacionServicioProyeccion> ocupacion = reporteServicio.ocupacionPorServicio(inicio, fin);
        List<RutaIngresoDto> rutasMasVendidas = reporteServicio.rutasMasVendidas(inicio, fin);
        List<PasajesFechaDto> pasajesPorFecha = reporteServicio.pasajesVendidosPorFecha(inicio, fin);

        model.addAttribute("desde", inicio);
        model.addAttribute("hasta", fin);
        model.addAttribute("ventasPorDia", ventasPorDia);
        model.addAttribute("ingresosPorRuta", ingresosPorRuta);
        model.addAttribute("mediosDePago", mediosDePago);
        model.addAttribute("ocupacion", ocupacion);
        model.addAttribute("rutasMasVendidas", rutasMasVendidas);
        model.addAttribute("pasajesPorFecha", pasajesPorFecha);

        // Listas simples para los gráficos (patrón th:inline="javascript")
        model.addAttribute("diasEtiquetas", ventasPorDia.stream().map(d -> FormatoUtil.fecha(d.getFecha()).substring(0, 5)).toList());
        model.addAttribute("diasIngresos", ventasPorDia.stream().map(VentaDiariaDto::getTotal).toList());
        model.addAttribute("rutasEtiquetas", ingresosPorRuta.stream().map(RutaIngresoDto::getRuta).toList());
        model.addAttribute("rutasIngresos", ingresosPorRuta.stream().map(RutaIngresoDto::getIngresos).toList());
        model.addAttribute("pagoEtiquetas", mediosDePago.stream().map(m -> m.getMetodo().getEtiqueta()).toList());
        model.addAttribute("pagoTotales", mediosDePago.stream().map(MedioPagoDto::getTotal).toList());
        model.addAttribute("ocupacionEtiquetas", ocupacion.stream().map(o -> FormatoUtil.nombreServicio(o.getServicio())).toList());
        model.addAttribute("ocupacionPorcentajes", ocupacion.stream()
                .map(o -> o.getOfrecidos() == 0 ? 0 : Math.round(o.getVendidos() * 100.0 / o.getOfrecidos())).toList());
        model.addAttribute("fechasEtiquetas", pasajesPorFecha.stream().map(p -> FormatoUtil.fecha(p.getFecha()).substring(0, 5)).toList());
        model.addAttribute("fechasPasajes", pasajesPorFecha.stream().map(PasajesFechaDto::getPasajes).toList());

        // Indicadores del rango
        BigDecimal ingresos = ventasPorDia.stream().map(VentaDiariaDto::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("totalIngresos", ingresos);
        model.addAttribute("totalVentas", ventasPorDia.stream().mapToLong(VentaDiariaDto::getVentas).sum());
        model.addAttribute("totalPasajes", pasajesPorFecha.stream().mapToLong(PasajesFechaDto::getPasajes).sum());
        return "admin/reportes/listar";
    }

    // El PDF lleva el rango, los indicadores y las 6 tablas
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPdf(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                              @AuthenticationPrincipal UsuarioSesion actual) {
        List<VentaDiariaDto> ventasPorDia = reporteServicio.ventasPorDia(desde, hasta);
        BigDecimal ingresos = ventasPorDia.stream().map(VentaDiariaDto::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        long ventas = ventasPorDia.stream().mapToLong(VentaDiariaDto::getVentas).sum();
        List<PasajesFechaDto> pasajes = reporteServicio.pasajesVendidosPorFecha(desde, hasta);

        GeneradorPdf pdf = new GeneradorPdf("Reportes", actual.getNombres() + " " + actual.getApellidos(),
                "Del " + FormatoUtil.fecha(desde) + " al " + FormatoUtil.fecha(hasta));
        pdf.totales(List.<String[]>of(new String[] {"Ventas del período", String.valueOf(ventas)},
                new String[] {"Pasajes vendidos", String.valueOf(pasajes.stream().mapToLong(PasajesFechaDto::getPasajes).sum())},
                new String[] {"Ingresos", FormatoUtil.soles(ingresos)}));

        List<List<String>> filas = new ArrayList<>();
        ventasPorDia.forEach(d -> filas.add(List.of(FormatoUtil.fecha(d.getFecha()), String.valueOf(d.getVentas()), FormatoUtil.soles(d.getTotal()))));
        pdf.tabla("1. Ventas por día", List.of("Fecha", "Ventas", "Total"), filas);

        filas.clear();
        reporteServicio.ingresosPorRuta(desde, hasta).forEach(r -> filas.add(List.of(r.getRuta(), String.valueOf(r.getPasajes()), FormatoUtil.soles(r.getIngresos()))));
        pdf.tabla("2. Ingresos por ruta", List.of("Ruta", "Pasajes", "Ingresos"), filas);

        filas.clear();
        reporteServicio.mediosDePago(desde, hasta).forEach(m -> filas.add(List.of(m.getMetodo().getEtiqueta(), String.valueOf(m.getVentas()), FormatoUtil.soles(m.getTotal()))));
        pdf.tabla("3. Medios de pago", List.of("Medio", "Ventas", "Total"), filas);

        filas.clear();
        reporteServicio.ocupacionPorServicio(desde, hasta).forEach(o -> filas.add(List.of(FormatoUtil.nombreServicio(o.getServicio()),
                String.valueOf(o.getViajes()), String.valueOf(o.getOfrecidos()), String.valueOf(o.getVendidos()),
                (o.getOfrecidos() == 0 ? 0 : Math.round(o.getVendidos() * 100.0 / o.getOfrecidos())) + " %")));
        pdf.tabla("4. Ocupación por servicio", List.of("Servicio", "Viajes", "Asientos ofrecidos", "Vendidos", "Ocupación"), filas);

        filas.clear();
        reporteServicio.rutasMasVendidas(desde, hasta).forEach(r -> filas.add(List.of(r.getRuta(), String.valueOf(r.getPasajes()), FormatoUtil.soles(r.getIngresos()))));
        pdf.tabla("5. Rutas más vendidas", List.of("Ruta", "Pasajes", "Ingresos"), filas);

        filas.clear();
        pasajes.forEach(p -> filas.add(List.of(FormatoUtil.fecha(p.getFecha()), String.valueOf(p.getPasajes()), FormatoUtil.soles(p.getTotal()))));
        pdf.tabla("6. Pasajes vendidos por fecha", List.of("Fecha", "Pasajes", "Total"), filas);
        return GeneradorPdf.respuesta(pdf.generar(), "reportes.pdf");
    }
}
