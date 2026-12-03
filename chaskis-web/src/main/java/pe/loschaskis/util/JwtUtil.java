package pe.loschaskis.util;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.SecureRandom;
import java.util.Date;
import java.util.List;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// Crea y valida los tokens de la API (jjwt 0.11.5)
@Component
public class JwtUtil {

    public static final long VIGENCIA_SEGUNDOS = 3600;
    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    private final Key clave;

    public JwtUtil(@Value("${chaskis.jwt-clave}") String texto) {
        if (texto == null || texto.getBytes(StandardCharsets.UTF_8).length < 32) {
            log.warn("""

                    ==============================================================
                     JWT_CLAVE no está definida o tiene menos de 32 caracteres.
                     Se usa una clave temporal: los tokens de la API dejarán de
                     valer al reiniciar. Define JWT_CLAVE (64 caracteres o más).
                    ==============================================================""");
            byte[] azar = new byte[48];
            new SecureRandom().nextBytes(azar);
            this.clave = Keys.hmacShaKeyFor(azar);
        } else {
            this.clave = Keys.hmacShaKeyFor(texto.getBytes(StandardCharsets.UTF_8));
        }
    }

    // Token con el correo y los roles; vale 1 hora
    public String generarToken(String correo, List<String> roles) {
        Date ahora = new Date();
        return Jwts.builder()
                .setSubject(correo)
                .claim("roles", roles)
                .setIssuedAt(ahora)
                .setExpiration(new Date(ahora.getTime() + VIGENCIA_SEGUNDOS * 1000))
                .signWith(clave, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extraerCorreo(String token) {
        return leer(token).getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> extraerRoles(String token) {
        Object roles = leer(token).get("roles");
        return roles instanceof List<?> lista ? (List<String>) lista : List.of();
    }

    // Falso si está mal firmado, vencido o malformado
    public boolean esTokenValido(String token) {
        try {
            leer(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims leer(String token) {
        return Jwts.parserBuilder().setSigningKey(clave).build().parseClaimsJws(token).getBody();
    }
}
