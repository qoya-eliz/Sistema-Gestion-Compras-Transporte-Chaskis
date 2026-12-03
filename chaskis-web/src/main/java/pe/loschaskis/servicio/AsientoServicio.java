package pe.loschaskis.servicio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import pe.loschaskis.dto.AsientoDto;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.ReservaTemporal;
import pe.loschaskis.modelo.Servicio;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.ReservaTemporalRepositorio;

// Plano de asientos de un viaje: ocupado = boleto, reservado = reserva vigente
@Service
public class AsientoServicio {

    private final BoletoRepositorio boletoRepositorio;
    private final ReservaTemporalRepositorio reservaRepositorio;

    public AsientoServicio(BoletoRepositorio boletoRepositorio, ReservaTemporalRepositorio reservaRepositorio) {
        this.boletoRepositorio = boletoRepositorio;
        this.reservaRepositorio = reservaRepositorio;
    }

    // Una lista de asientos por fila, numerados de izquierda a derecha
    public List<List<AsientoDto>> plano(Viaje viaje) {
        Servicio servicio = viaje.getServicio();
        Map<Integer, String> ocupados = new HashMap<>();
        for (Boleto boleto : boletoRepositorio.findByViajeIdOrderByNumeroAsiento(viaje.getId())) {
            ocupados.put(boleto.getNumeroAsiento(), boleto.getNombres() + " " + boleto.getApellidos());
        }
        Set<Integer> reservados = new HashSet<>();
        for (ReservaTemporal reserva : reservaRepositorio.findByViajeIdAndExpiraEnAfter(viaje.getId(), LocalDateTime.now())) {
            reservados.add(reserva.getNumeroAsiento());
        }

        int porFila = servicio.getAsientosIzquierda() + servicio.getAsientosDerecha();
        List<List<AsientoDto>> filas = new ArrayList<>();
        for (int fila = 0; fila < servicio.getFilas(); fila++) {
            List<AsientoDto> asientos = new ArrayList<>();
            for (int posicion = 1; posicion <= porFila; posicion++) {
                int numero = fila * porFila + posicion;
                if (ocupados.containsKey(numero)) {
                    asientos.add(new AsientoDto(numero, "OCUPADO", ocupados.get(numero)));
                } else if (reservados.contains(numero)) {
                    asientos.add(new AsientoDto(numero, "RESERVADO", "Reserva en curso"));
                } else {
                    asientos.add(new AsientoDto(numero, "LIBRE", ""));
                }
            }
            filas.add(asientos);
        }
        return filas;
    }
}
