package pe.loschaskis.dto;

// Respuesta del login: token, nombre, rol y segundos de vigencia
public record LoginRespuestaDto(String token, String nombre, String rol, long expiraEn) {
}
