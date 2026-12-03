package pe.loschaskis.configuracion;

import java.time.Duration;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

// Objetos comunes de la aplicación
@Configuration
public class AplicacionConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Cliente HTTP con tiempos de espera cortos
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder constructor) {
        return constructor
                .connectTimeout(Duration.ofSeconds(3))
                .readTimeout(Duration.ofSeconds(6))
                .build();
    }
}
