package pe.loschaskis.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pe.loschaskis.dto.AlertaDto;
import pe.loschaskis.dto.IndicadorDto;
import pe.loschaskis.dto.MedioPagoDto;
import pe.loschaskis.dto.OcupacionServicioProyeccion;
import pe.loschaskis.dto.SerieGraficoDto;
import pe.loschaskis.dto.VentaDiariaDto;
import pe.loschaskis.dto.ViajeListadoDto;
import pe.loschaskis.modelo.Bus;
import pe.loschaskis.modelo.Chofer;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.modelo.enumeracion.EstadoBus;
import pe.loschaskis.modelo.enumeracion.EstadoViaje;
import pe.loschaskis.repositorio.BusRepositorio;
import pe.loschaskis.repositorio.ChoferRepositorio;
import pe.loschaskis.repositorio.VentaRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;
import pe.loschaskis.util.FormatoUtil;

// Datos de hoy y de la semana para el dashboard (consultas SELECT new y una nativa)
@Service
public class DashboardServicio {

    private static final List<EstadoViaje> PENDIENTES = List.of(EstadoViaje.PROGRAMADO, EstadoViaje.REPROGRAMADO);

    private final VentaRepositorio ventaRepositorio;
    private final ViajeRepositorio viajeRepositorio;
    private final ChoferRepositorio choferRepositorio;
    private final BusRepositorio busRepositorio;

    public DashboardServicio(VentaRepositorio ventaRepositorio, ViajeRepositorio viajeRepositorio,
                             ChoferRepositorio choferRepositorio, BusRepositorio busRepositorio) {
        this.ventaRepositorio = ventaRepositorio;
        this.viajeRepositorio = viajeRepositorio;
        this.choferRepositorio = choferRepositorio;
        this.busRepositorio = busRepositorio;
    }

    // Los 4 indicadores
    public IndicadorDto indicadores() {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime inicioHoy = LocalDate.now().atStartOfDay();
        LocalDateTime inicioManana = inicioHoy.plusDays(1);

        BigDecimal ingresosHoy = cero(ventaRepositorio.sumarTotal(inicioHoy, inicioManana));
        BigDecimal ingresosAyer = cero(ventaRepositorio.sumarTotal(inicioHoy.minusDays(1), inicioHoy));
        Double variacion = null;
        if (ingresosAyer.signum() > 0) {
            variacion = ingresosHoy.subtract(ingresosAyer).multiply(BigDecimal.valueOf(100))
                    .divide(ingresosAyer, 1, RoundingMode.HALF_UP).doubleValue();
        }

        // Salidas de hoy: por salir, en ruta y finalizadas
        List<ViajeListadoDto> salidas = viajeRepositorio
                .listar(inicioHoy, inicioManana, null, null, null, ahora, Pageable.unpaged()).getContent();
        int porSalir = 0;
        int enRuta = 0;
        int finalizadas = 0;
        long vendidos = 0;
        long ofrecidos = 0;
        for (ViajeListadoDto salida : salidas) {
            vendidos += salida.getVendidos();
            ofrecidos += salida.getCapacidad();
            if (salida.getEstado() == EstadoViaje.FINALIZADO || salida.getLlegada().isBefore(ahora)) {
                finalizadas++;
            } else if (salida.getEstado() == EstadoViaje.EN_RUTA || salida.getSalida().isBefore(ahora)) {
                enRuta++;
            } else {
                porSalir++;
            }
        }
        int ocupacion = ofrecidos == 0 ? 0 : (int) Math.round(vendidos * 100.0 / ofrecidos);
        return new IndicadorDto(ingresosHoy, variacion, ventaRepositorio.contarPasajes(inicioHoy, inicioManana),
                ventaRepositorio.contarVentas(inicioHoy, inicioManana), salidas.size(), porSalir, enRuta, finalizadas,
                ocupacion);
    }

    // Gráfico 1: ingresos de los últimos 7 días (los días sin ventas valen cero)
    public SerieGraficoDto ingresosUltimosDias() {
        LocalDate hoy = LocalDate.now();
        List<VentaDiariaDto> dias = ventaRepositorio.ventasPorDia(hoy.minusDays(6).atStartOfDay(), hoy.plusDays(1).atStartOfDay());
        Map<LocalDate, BigDecimal> porDia = new HashMap<>();
        for (VentaDiariaDto dia : dias) {
            porDia.put(dia.getFecha(), dia.getTotal());
        }
        List<String> etiquetas = new ArrayList<>();
        List<Number> valores = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate dia = hoy.minusDays(i);
            etiquetas.add(String.format("%02d/%02d", dia.getDayOfMonth(), dia.getMonthValue()));
            valores.add(porDia.getOrDefault(dia, BigDecimal.ZERO));
        }
        return new SerieGraficoDto(etiquetas, valores);
    }

    // Gráfico 2: medios de pago del mes
    public SerieGraficoDto mediosDePagoDelMes() {
        LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
        List<String> etiquetas = new ArrayList<>();
        List<Number> valores = new ArrayList<>();
        for (MedioPagoDto medio : ventaRepositorio.ventasPorMedioPago(inicioMes.atStartOfDay(),
                inicioMes.plusMonths(1).atStartOfDay())) {
            etiquetas.add(medio.getMetodo().getEtiqueta());
            valores.add(medio.getTotal());
        }
        return new SerieGraficoDto(etiquetas, valores);
    }

    // Gráfico 3: ocupación (%) por servicio en la semana (de lunes a domingo)
    public SerieGraficoDto ocupacionSemanal() {
        LocalDate lunes = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<String> etiquetas = new ArrayList<>();
        List<Number> valores = new ArrayList<>();
        for (OcupacionServicioProyeccion fila : viajeRepositorio.ocupacionPorServicio(lunes.atStartOfDay(),
                lunes.plusDays(7).atStartOfDay())) {
            etiquetas.add(FormatoUtil.nombreServicio(fila.getServicio()));
            valores.add(fila.getOfrecidos() == 0 ? 0 : Math.round(fila.getVendidos() * 100.0 / fila.getOfrecidos()));
        }
        return new SerieGraficoDto(etiquetas, valores);
    }

    // Las 5 próximas salidas de todas las terminales
    public List<ViajeListadoDto> proximasSalidas() {
        return viajeRepositorio.proximas(LocalDateTime.now(), PENDIENTES, PageRequest.of(0, 5));
    }

    // Licencias por vencer, buses en mantenimiento, reprogramados hoy y salidas sin asientos libres
    public List<AlertaDto> alertas() {
        LocalDate hoy = LocalDate.now();
        LocalDateTime ahora = LocalDateTime.now();
        List<AlertaDto> alertas = new ArrayList<>();

        for (Chofer chofer : choferRepositorio.findByActivoTrueAndLicenciaVenceLessThanOrderByLicenciaVence(hoy.plusDays(30))) {
            String nombre = FormatoUtil.nombreCorto(chofer.getNombres(), chofer.getApellidos());
            String texto = chofer.getLicenciaVence().isBefore(hoy)
                    ? "La licencia de " + nombre + " venció el " + FormatoUtil.fecha(chofer.getLicenciaVence())
                    : "La licencia de " + nombre + " vence el " + FormatoUtil.fecha(chofer.getLicenciaVence());
            alertas.add(new AlertaDto("licencia", "bi-person-vcard", texto, "/admin/choferes?licencia=POR_VENCER"));
        }
        for (Bus bus : busRepositorio.findByActivoTrueAndEstadoOrderByPlaca(EstadoBus.MANTENIMIENTO)) {
            alertas.add(new AlertaDto("mantenimiento", "bi-tools", "El bus " + bus.getPlaca() + " está en mantenimiento",
                    "/admin/buses?estado=MANTENIMIENTO"));
        }
        for (Viaje viaje : viajeRepositorio.findByReprogramadoEnGreaterThanEqualAndReprogramadoEnLessThan(
                hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay())) {
            alertas.add(new AlertaDto("reprogramado", "bi-arrow-repeat", "Viaje " + viaje.getRuta().getCodigo()
                    + " reprogramado hoy para el " + FormatoUtil.fechaCorta(viaje.getSalida()), "/admin/viajes/ver/" + viaje.getId()));
        }
        for (ViajeListadoDto viaje : viajeRepositorio.listar(ahora, ahora.plusDays(7), null, null, null, ahora,
                Pageable.unpaged()).getContent()) {
            if (viaje.isPendiente() && viaje.getVendidos() >= viaje.getCapacidad()) {
                alertas.add(new AlertaDto("agotado", "bi-person-fill-slash", "La salida " + viaje.getCodigoRuta() + " del "
                        + FormatoUtil.fechaCorta(viaje.getSalida()) + " no tiene asientos libres",
                        "/admin/viajes/ver/" + viaje.getId()));
            }
        }
        return alertas;
    }

    private BigDecimal cero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
