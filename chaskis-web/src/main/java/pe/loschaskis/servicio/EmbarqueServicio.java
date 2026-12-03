package pe.loschaskis.servicio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.loschaskis.dto.AsientoDto;
import pe.loschaskis.dto.ManifiestoDto;
import pe.loschaskis.dto.PasajeroManifiestoDto;
import pe.loschaskis.excepcion.RecursoNoEncontradoExcepcion;
import pe.loschaskis.excepcion.ReglaNegocioExcepcion;
import pe.loschaskis.modelo.Boleto;
import pe.loschaskis.modelo.Servicio;
import pe.loschaskis.modelo.Usuario;
import pe.loschaskis.modelo.Viaje;
import pe.loschaskis.modelo.enumeracion.EstadoEmbarque;
import pe.loschaskis.modelo.enumeracion.EstadoViaje;
import pe.loschaskis.repositorio.BoletoRepositorio;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import pe.loschaskis.repositorio.ViajeRepositorio;

// Embarque: marcar pasajeros, registrar la salida y cerrar viajes
@Service
public class EmbarqueServicio {

    private static final Logger log = LoggerFactory.getLogger(EmbarqueServicio.class);
    private static final List<EstadoViaje> SIN_FINALIZAR =
            List.of(EstadoViaje.PROGRAMADO, EstadoViaje.REPROGRAMADO, EstadoViaje.EN_RUTA);

    private final ViajeRepositorio viajeRepositorio;
    private final BoletoRepositorio boletoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public EmbarqueServicio(ViajeRepositorio viajeRepositorio, BoletoRepositorio boletoRepositorio,
                            UsuarioRepositorio usuarioRepositorio) {
        this.viajeRepositorio = viajeRepositorio;
        this.boletoRepositorio = boletoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    // Resultado de escribir un código en el lector
    public record ResultadoLector(boolean correcto, String mensaje) {
    }

    // ---------- Estado del embarque ----------

    // POR_EMBARCAR, EMBARCANDO o SALIO
    public String estadoEmbarque(Viaje viaje) {
        if (viaje.getSalidaReal() != null || viaje.getEstado() == EstadoViaje.EN_RUTA
                || viaje.getEstado() == EstadoViaje.FINALIZADO) {
            return "SALIO";
        }
        return LocalDateTime.now().isBefore(viaje.getSalida().minusHours(1)) ? "POR_EMBARCAR" : "EMBARCANDO";
    }

    // Se puede marcar desde 1 hora antes y antes de registrar la salida
    public boolean estaAbierto(Viaje viaje) {
        return "EMBARCANDO".equals(estadoEmbarque(viaje));
    }

    @Transactional(readOnly = true)
    public Viaje buscarViaje(Long id) {
        return viajeRepositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe esa salida"));
    }

    @Transactional(readOnly = true)
    public List<Viaje> salidas(String terminal, java.time.LocalDate fecha) {
        return viajeRepositorio.salidasDeTerminal(terminal, fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay());
    }

    // Conteo de boletos por estado de cada viaje: {viajeId: {estado: cantidad}}
    @Transactional(readOnly = true)
    public Map<Long, Map<EstadoEmbarque, Long>> conteos(List<Viaje> viajes) {
        Map<Long, Map<EstadoEmbarque, Long>> resultado = new HashMap<>();
        if (viajes.isEmpty()) {
            return resultado;
        }
        for (Viaje v : viajes) {
            resultado.put(v.getId(), new EnumMap<>(EstadoEmbarque.class));
        }
        for (Object[] fila : boletoRepositorio.contarPorEstado(viajes.stream().map(Viaje::getId).toList())) {
            resultado.get((Long) fila[0]).put((EstadoEmbarque) fila[1], (Long) fila[2]);
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<Boleto> manifiesto(Long viajeId) {
        return boletoRepositorio.findByViajeIdOrderByNumeroAsiento(viajeId);
    }

    // API: manifiesto anidado con choferes y pasajeros
    @Transactional(readOnly = true)
    public ManifiestoDto manifiestoAnidado(Long viajeId) {
        Viaje viaje = buscarViaje(viajeId);
        List<PasajeroManifiestoDto> pasajeros = new ArrayList<>();
        for (Boleto b : boletoRepositorio.findByViajeIdOrderByNumeroAsiento(viajeId)) {
            pasajeros.add(new PasajeroManifiestoDto(b.getNumeroAsiento(), b.getCodigo(),
                    b.getNombres() + " " + b.getApellidos(), b.getEstadoEmbarque().name()));
        }
        String ruta = viaje.getRuta().getTerminalOrigen().getCiudad() + " → " + viaje.getRuta().getTerminalDestino().getCiudad();
        List<String> choferes = List.of(
                viaje.getChoferPrincipal().getNombres() + " " + viaje.getChoferPrincipal().getApellidos(),
                viaje.getChoferRelevo().getNombres() + " " + viaje.getChoferRelevo().getApellidos());
        return new ManifiestoDto(ruta, viaje.getSalida(), viaje.getBus().getPlaca(), choferes, pasajeros);
    }

    // Plano con 4 estados: ABORDO, AUSENTE, PENDIENTE y LIBRE
    @Transactional(readOnly = true)
    public List<List<AsientoDto>> plano(Viaje viaje, List<Boleto> boletos) {
        Servicio servicio = viaje.getServicio();
        Map<Integer, Boleto> porAsiento = new HashMap<>();
        for (Boleto b : boletos) {
            porAsiento.put(b.getNumeroAsiento(), b);
        }
        int porFila = servicio.getAsientosIzquierda() + servicio.getAsientosDerecha();
        List<List<AsientoDto>> filas = new ArrayList<>();
        for (int fila = 0; fila < servicio.getFilas(); fila++) {
            List<AsientoDto> asientos = new ArrayList<>();
            for (int posicion = 1; posicion <= porFila; posicion++) {
                int numero = fila * porFila + posicion;
                Boleto b = porAsiento.get(numero);
                asientos.add(b == null ? new AsientoDto(numero, "LIBRE", "Libre")
                        : new AsientoDto(numero, b.getEstadoEmbarque().name(), b.getNombres() + " " + b.getApellidos()));
            }
            filas.add(asientos);
        }
        return filas;
    }

    // ---------- Marcar ----------

    @Transactional
    public void marcar(Long viajeId, Long boletoId, EstadoEmbarque nuevo, Long usuarioId) {
        Viaje viaje = buscarViaje(viajeId);
        exigirAbierto(viaje);
        Boleto boleto = boletoRepositorio.findById(boletoId)
                .filter(b -> b.getViaje().getId().equals(viajeId))
                .orElseThrow(() -> new ReglaNegocioExcepcion("Ese pasajero no es de esta salida"));
        aplicar(boleto, nuevo, usuarioId);
    }

    // Lector: el código marca Abordó
    @Transactional
    public ResultadoLector marcarPorCodigo(Long viajeId, String codigo, Long usuarioId) {
        if (codigo == null || codigo.isBlank()) {
            return new ResultadoLector(false, "Escribe o escanea un código primero");
        }
        Viaje viaje = buscarViaje(viajeId);
        if (!estaAbierto(viaje)) {
            return new ResultadoLector(false, "El embarque ya se cerró");
        }
        var encontrado = boletoRepositorio.findByViajeIdAndCodigo(viajeId, codigo.replaceAll("\\s", "").toUpperCase());
        if (encontrado.isEmpty()) {
            return new ResultadoLector(false, "Ese código no es de esta salida");
        }
        Boleto boleto = encontrado.get();
        if (boleto.getEstadoEmbarque() == EstadoEmbarque.ABORDO) {
            return new ResultadoLector(false, "Ya figura como Abordó");
        }
        aplicar(boleto, EstadoEmbarque.ABORDO, usuarioId);
        return new ResultadoLector(true, "✓ " + boleto.getNombres() + " " + boleto.getApellidos()
                + " · asiento " + boleto.getNumeroAsiento() + " · Abordó");
    }

    private void aplicar(Boleto boleto, EstadoEmbarque nuevo, Long usuarioId) {
        if (nuevo == EstadoEmbarque.PENDIENTE) {
            boleto.setMarcadoPor(null);
            boleto.setMarcadoEn(null);
        } else {
            boleto.setMarcadoPor(usuarioRepositorio.getReferenceById(usuarioId));
            boleto.setMarcadoEn(LocalDateTime.now());
        }
        boleto.setEstadoEmbarque(nuevo);
        boletoRepositorio.save(boleto);
    }

    private void exigirAbierto(Viaje viaje) {
        String estado = estadoEmbarque(viaje);
        if ("SALIO".equals(estado)) {
            throw new ReglaNegocioExcepcion("El embarque ya se cerró");
        }
        if ("POR_EMBARCAR".equals(estado)) {
            throw new ReglaNegocioExcepcion("El embarque se abre 1 hora antes de la salida");
        }
    }

    // ---------- Registrar salida ----------

    // Devuelve cuántos pendientes pasaron a Ausente
    @Transactional
    public int registrarSalida(Long viajeId, Long usuarioId) {
        Viaje viaje = buscarViaje(viajeId);
        exigirAbierto(viaje);
        int ausentes = pendientesAAusente(viajeId);
        Usuario supervisor = usuarioRepositorio.getReferenceById(usuarioId);
        viaje.setEstado(EstadoViaje.EN_RUTA);
        viaje.setSalidaReal(LocalDateTime.now());
        viaje.setSalidaRegistradaPor(supervisor);
        viajeRepositorio.save(viaje);
        return ausentes;
    }

    // Pendientes → Ausente, marcados por el sistema (sin usuario)
    private int pendientesAAusente(Long viajeId) {
        int cantidad = 0;
        for (Boleto b : boletoRepositorio.findByViajeIdOrderByNumeroAsiento(viajeId)) {
            if (b.getEstadoEmbarque() == EstadoEmbarque.PENDIENTE) {
                b.setEstadoEmbarque(EstadoEmbarque.AUSENTE);
                b.setMarcadoPor(null);
                b.setMarcadoEn(LocalDateTime.now());
                boletoRepositorio.save(b);
                cantidad++;
            }
        }
        return cantidad;
    }

    // ---------- Cierre automático ----------

    // Al pasar la llegada: EN_RUTA → FINALIZADO; sin salida registrada, también, con pendientes como Ausente
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void finalizarVencidos() {
        for (Viaje viaje : viajeRepositorio.vencidosSinFinalizar(LocalDateTime.now(), SIN_FINALIZAR)) {
            if (viaje.getEstado() != EstadoViaje.EN_RUTA) {
                pendientesAAusente(viaje.getId());
            }
            viaje.setEstado(EstadoViaje.FINALIZADO);
            viajeRepositorio.save(viaje);
            log.info("Viaje {} finalizado", viaje.getId());
        }
    }
}
