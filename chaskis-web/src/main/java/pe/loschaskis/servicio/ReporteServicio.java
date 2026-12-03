package pe.loschaskis.servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.dto.ComparativoDto;
import pe.loschaskis.dto.MedioPagoDto;
import pe.loschaskis.dto.MesResumenDto;
import pe.loschaskis.dto.RutaComparativoDto;
import pe.loschaskis.dto.OcupacionServicioProyeccion;
import pe.loschaskis.dto.PasajesFechaDto;
import pe.loschaskis.dto.RutaIngresoDto;
import pe.loschaskis.dto.VentaDiariaDto;
import pe.loschaskis.repositorio.VentaRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;

// Los 6 reportes por rango de fechas: los usan la pantalla de Reportes y, más adelante, la API
@Service
public class ReporteServicio {

    private final VentaRepositorio ventaRepositorio;
    private final ViajeRepositorio viajeRepositorio;

    public ReporteServicio(VentaRepositorio ventaRepositorio, ViajeRepositorio viajeRepositorio) {
        this.ventaRepositorio = ventaRepositorio;
        this.viajeRepositorio = viajeRepositorio;
    }

    // 1. Ventas por día (SELECT new)
    public List<VentaDiariaDto> ventasPorDia(LocalDate desde, LocalDate hasta) {
        return ventaRepositorio.ventasPorDia(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    // 2. Ingresos por ruta (SELECT new)
    public List<RutaIngresoDto> ingresosPorRuta(LocalDate desde, LocalDate hasta) {
        return ventaRepositorio.ingresosPorRuta(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    // 3. Medios de pago (SELECT new)
    public List<MedioPagoDto> mediosDePago(LocalDate desde, LocalDate hasta) {
        return ventaRepositorio.ventasPorMedioPago(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    // 4. Ocupación por servicio (consulta nativa con proyección por interfaz)
    public List<OcupacionServicioProyeccion> ocupacionPorServicio(LocalDate desde, LocalDate hasta) {
        return viajeRepositorio.ocupacionPorServicio(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    // 5. Rutas más vendidas (SELECT new, las 5 primeras)
    public List<RutaIngresoDto> rutasMasVendidas(LocalDate desde, LocalDate hasta) {
        return ventaRepositorio.rutasMasVendidas(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay(), PageRequest.of(0, 5));
    }

    // API: un mes contra el anterior, con el detalle por ruta
    public ComparativoDto comparativoMensual(YearMonth mes) {
        YearMonth anterior = mes.minusMonths(1);
        // Cada mes consulta las rutas una sola vez
        List<RutaIngresoDto> rutasActual = ingresosPorRuta(mes.atDay(1), mes.atEndOfMonth());
        List<RutaIngresoDto> rutasPrevio = ingresosPorRuta(anterior.atDay(1), anterior.atEndOfMonth());
        MesResumenDto actual = resumenDelMes(mes, rutasActual);
        MesResumenDto previo = resumenDelMes(anterior, rutasPrevio);
        Map<String, BigDecimal> ingresosActual = aMapa(rutasActual);
        Map<String, BigDecimal> ingresosPrevio = aMapa(rutasPrevio);
        Set<String> nombres = new LinkedHashSet<>(ingresosActual.keySet());
        nombres.addAll(ingresosPrevio.keySet());
        List<RutaComparativoDto> porRuta = new ArrayList<>();
        for (String ruta : nombres) {
            BigDecimal ahora = ingresosActual.getOrDefault(ruta, BigDecimal.ZERO);
            BigDecimal antes = ingresosPrevio.getOrDefault(ruta, BigDecimal.ZERO);
            porRuta.add(new RutaComparativoDto(ruta, ahora, antes, variacion(ahora, antes)));
        }
        porRuta.sort((x, y) -> y.ingresosActual().compareTo(x.ingresosActual()));
        return new ComparativoDto(actual, previo, variacion(actual.ingresos(), previo.ingresos()), porRuta);
    }

    private MesResumenDto resumenDelMes(YearMonth mes, List<RutaIngresoDto> rutas) {
        BigDecimal ingresos = BigDecimal.ZERO;
        long ventas = 0;
        for (VentaDiariaDto dia : ventasPorDia(mes.atDay(1), mes.atEndOfMonth())) {
            ingresos = ingresos.add(dia.getTotal());
            ventas += dia.getVentas();
        }
        long pasajes = 0;
        for (RutaIngresoDto ruta : rutas) {
            pasajes += ruta.getPasajes();
        }
        return new MesResumenDto(mes.toString(), ingresos, ventas, pasajes);
    }

    private Map<String, BigDecimal> aMapa(List<RutaIngresoDto> rutas) {
        Map<String, BigDecimal> mapa = new LinkedHashMap<>();
        for (RutaIngresoDto ruta : rutas) {
            mapa.put(ruta.getRuta(), ruta.getIngresos());
        }
        return mapa;
    }

    // Variación en %; sin base de comparación devuelve null
    private Double variacion(BigDecimal ahora, BigDecimal antes) {
        if (antes.signum() == 0) {
            return null;
        }
        return ahora.subtract(antes).multiply(BigDecimal.valueOf(100))
                .divide(antes, 1, java.math.RoundingMode.HALF_UP).doubleValue();
    }

    // 6. Pasajes vendidos por fecha (procedimiento almacenado sp_pasajes_vendidos con @Procedure)
    // CALL necesita transacción (no de solo lectura)
    @Transactional
    public List<PasajesFechaDto> pasajesVendidosPorFecha(LocalDate desde, LocalDate hasta) {
        List<PasajesFechaDto> filas = new ArrayList<>();
        for (Object[] fila : ventaRepositorio.pasajesVendidos(desde, hasta)) {
            LocalDate fecha = fila[0] instanceof java.sql.Date sql ? sql.toLocalDate() : (LocalDate) fila[0];
            filas.add(new PasajesFechaDto(fecha, ((Number) fila[1]).longValue(), new BigDecimal(fila[2].toString())));
        }
        return filas;
    }
}
