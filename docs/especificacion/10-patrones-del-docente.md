# Patrones de código del docente (Marcos de Desarrollo Web, semanas 1–17)

Resumen del material del curso (Mg. Alberto Moreno) para alinear Los Chaskis con lo enseñado. Versión de referencia: **Spring Boot 3.5.x**.

## Unidad 1 · Front-end (S01–S04)
- **S01**: HTML y JavaScript básicos.
- **S02**: Bootstrap: grilla, navbar, tablas, imágenes e íconos.
- **S03**: Bootstrap: botones agrupados, cards, carousel, **modal** y nav; `localStorage`.

## Unidad 2 · Spring Web y Thymeleaf (S05–S08)
- **S06**: controladores con `@GetMapping`, `@RequestParam(required = false)` y `Model`.
- **S07**: Thymeleaf (`th:text`, `th:each`, `th:if`, `th:fragment`, `th:replace`/`th:insert`, `th:object`/`th:field`, `#{}` para `messages.properties`, `|...|`); combos; **gráficos con Chart.js**: el controlador pasa listas (`etiquetas`, `valores`) y la vista las lee con `<script th:inline="javascript">` y `/*[[${etiquetas}]]*/`.
- **S08**: conexión a MySQL; `application.properties` con `spring.datasource.*` y `spring.jpa.*`.

## Unidad 3 · Spring con BD (S09–S12)
- **S09**: mantenimiento de una tabla: `@Entity @Table`, `interface ... extends JpaRepository<Entidad, Integer>` con `findByNombreContaining`; controlador `@Controller` con `/listar`, `/new`, `/save` (`@Validated`), `/edit/{id}`, `/borra/{id}` y `redirect:`; formulario con `th:object`/`th:field`.
- **S10**: relaciones JPA (`@ManyToOne`, `@OneToMany(mappedBy)`); consultas en cascada; consultas derivadas; JPQL con `SELECT new paquete.DetalleDTO(...)`; **consulta nativa** con `nativeQuery = true` y proyección por interfaz (`interface DetalleDTO { String getCodigo(); ... }`).
- **S11**: **procedimiento almacenado** con `@Procedure(procedureName = "...")` + `@Transactional` en el repositorio (generaba código `A0001`); API REST con JSON anidado (`AlumnoNotasDTO{nombre, List<CursoNotasDTO>}`).

## Unidad 4 · Seguridad, APIs y JWT (S13–S17)

### S13–S14 · Spring Security
- Dependencias: `spring-boot-starter-security`, `thymeleaf-extras-springsecurity6`.
- `SeguridadConfig` con `@Configuration @EnableWebSecurity` y un `@Bean SecurityFilterChain`:
  - `authorizeHttpRequests(auth -> auth.requestMatchers("/admin").hasRole("ADMIN")...anyRequest().permitAll())`
  - `formLogin(form -> form.loginPage("/login").defaultSuccessUrl(...).permitAll())`
  - `logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())`
  - `@Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }`
- Usuarios en BD: entidad `Usuario`, repositorio con `findBy...`, servicio que implementa `UserDetailsService` → `new User(usuario, contrasena, AuthorityUtils.createAuthorityList("ROLE_" + rol))`.
- Registro: `passwordEncoder.encode(...)`.
- Vistas: login con `th:action="@{/login}"`, mensajes `${param.error}` y `${param.logout}`.
- Menú por rol: `sec:authorize="hasRole('ADMIN')"` y `sec:authentication="name"`.

### S13–S14 · Correo Gmail y token de recuperación
- Verificación en dos pasos y **contraseña de aplicación** de Google.
- `spring-boot-starter-mail`, `JavaMailSender`.
- «Olvidé mi clave»: se genera un `UUID` como token, se guarda, se envía al correo y se usa para restablecer.

### S14–S15 · Consumir API desde React
- React + `axios`; componente con `useState` y `axios.get("http://localhost:8080/api/...")`.
- En Spring: `@CrossOrigin` en el controlador (CORS).
- **JSON anidado**: DTO padre con lista de DTO hijos, servicio que arma el DTO con `stream().map(...)`, `@RestController` que devuelve `ResponseEntity.ok(dto)`.

### S14–S15 · APIs externas
- Consulta de DNI con **apiperu.dev**: `RestTemplate`, cabecera `Authorization: Bearer <token>`, `restTemplate.exchange(url, método, entity, Map.class)`; se muestran `nombres`, `apellido_paterno`, `apellido_materno`.
- En el material el token está escrito en el código; en Los Chaskis **va en variable de entorno**.

### S15 · Aplicación bancaria (puntos para el proyecto final)
Login con Spring Security, consulta de DNI por API externa, correos Gmail por cada operación, `@Transactional` y reportes.

### S16–S17 · API RESTful CRUD
- `@RestController @RequestMapping("/...")` con `@GetMapping("/listar")`, `@PostMapping("/save")` (`@RequestBody`), `@DeleteMapping("/anula/{id}")`, `@GetMapping("/busca/{code}")` → `ResponseEntity.ok(...)` o `ResponseEntity.notFound().build()`.
- Pruebas con un cliente HTTP (Postman / Thunder Client); las capturas sirven como evidencia.
- **Indicación del docente: «Tomar una tabla de su trabajo y realizar un RestFul que contemple un CRUD».**

### S16 · JWT
- `jjwt-api`, `jjwt-impl` y `jjwt-jackson` versión **0.11.5**.
- Clase utilitaria: `generarToken(usuario, roles)` con `Jwts.builder().setSubject().claim("roles", roles).setIssuedAt().setExpiration(1 h).signWith(...)`; extraer usuario y roles; validar.
- Filtro `extends OncePerRequestFilter`: lee `Authorization: Bearer`, extrae usuario y roles y llena el `SecurityContextHolder`.
- Configuración: `csrf.disable()`, login público, `.addFilterBefore(filtroJwt, UsernamePasswordAuthenticationFilter.class)`.
- Controlador de autenticación: `POST /login` con usuario y contraseña → `{ "token": "..." }`.

### S16 · PDF con Spring
Dependencia `com.github.librepdf:openpdf` para generar reportes en PDF.
