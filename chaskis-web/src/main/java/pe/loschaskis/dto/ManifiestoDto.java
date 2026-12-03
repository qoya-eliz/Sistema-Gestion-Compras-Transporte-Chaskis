package pe.loschaskis.dto;

import java.time.LocalDateTime;
import java.util.List;

// Manifiesto anidado: viaje, bus, choferes y pasajeros
public record ManifiestoDto(String ruta, LocalDateTime salida, String bus, List<String> choferes,
                            List<PasajeroManifiestoDto> pasajeros) {
}
