package pe.loschaskis.configuracion;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import pe.loschaskis.util.JwtUtil;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import pe.loschaskis.repositorio.UsuarioRepositorio;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

// Dos cadenas: la API con JWT (/api/**) y el sitio web con sesión
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    // Cadena de la API: sin sesión, con token JWT
    @Bean
    @Order(1)
    public SecurityFilterChain cadenaApi(HttpSecurity http, JwtUtil jwtUtil,
                                         UsuarioRepositorio usuarioRepositorio) throws Exception {
        http
            .securityMatcher("/api/**")
            .cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(new JwtFiltro(jwtUtil, usuarioRepositorio), UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers(HttpMethod.OPTIONS, "/api/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .anyRequest().hasRole("ADMIN"))
            .exceptionHandling(errores -> errores
                .authenticationEntryPoint((peticion, respuesta, e) ->
                    escribirError(respuesta, 401, "Falta el token o no es válido"))
                .accessDeniedHandler((peticion, respuesta, e) ->
                    escribirError(respuesta, 403, "Tu rol no tiene acceso a este recurso")));
        return http.build();
    }

    private void escribirError(jakarta.servlet.http.HttpServletResponse respuesta, int estado, String mensaje)
            throws java.io.IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        respuesta.setCharacterEncoding("UTF-8");
        respuesta.getWriter().write("{\"mensaje\":\"" + mensaje + "\"}");
    }

    // CORS de la API: React en local y el dominio publicado (CORS_ORIGENES, separados por coma)
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${chaskis.cors-origenes:}") String origenes) {
        CorsConfiguration configuracion = new CorsConfiguration();
        List<String> permitidos = new java.util.ArrayList<>(List.of("http://localhost:5173"));
        Arrays.stream(origenes.split(",")).map(String::trim).filter(o -> !o.isEmpty()).forEach(permitidos::add);
        configuracion.setAllowedOrigins(permitidos);
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", configuracion);
        return fuente;
    }

    // Cadena web: formulario de ingreso y sesión
    @Bean
    @Order(2)
    public SecurityFilterChain cadenaWeb(HttpSecurity http, ManejadorExitoIngreso exito,
                                         ManejadorFalloIngreso fallo, UserDetailsService usuarios,
                                         UsuarioRepositorio usuarioRepositorio,
                                         @Value("${chaskis.recordar-clave}") String claveRecordar) throws Exception {
        // Sin clave configurada se genera una al arrancar
        String clave = claveRecordar.isBlank() ? UUID.randomUUID().toString() : claveRecordar;

        http
            .addFilterBefore(new FiltroCuentaActiva(usuarioRepositorio), AuthorizationFilter.class)
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/embarque/**").hasRole("EMBARQUE")
                .requestMatchers("/mi-cuenta/**").hasRole("CLIENTE")
                .anyRequest().permitAll())
            .formLogin(formulario -> formulario
                .loginPage("/login")
                .usernameParameter("correo")
                .passwordParameter("contrasena")
                .successHandler(exito)
                .failureHandler(fallo)
                .permitAll())
            .rememberMe(recordar -> recordar
                .key(clave)
                .rememberMeParameter("recordarme")
                .userDetailsService(usuarios)
                .tokenValiditySeconds(14 * 24 * 3600))
            .logout(salida -> salida
                .logoutSuccessUrl("/login?logout")
                .permitAll())
            .exceptionHandling(errores -> errores
                .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login?requerido"))
                .accessDeniedPage("/acceso-denegado"));
        return http.build();
    }
}
