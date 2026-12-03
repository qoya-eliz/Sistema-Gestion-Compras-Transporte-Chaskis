# API REST propia con JWT y panel en React — Los Chaskis

Rúbrica: «Creación de APIs y consumirlo en otro entorno diferente al Spring Boot» (2). Patrones del docente: S11/S14 (JSON anidado), S14–S15 (React + **axios** + `@CrossOrigin`), S16 (JWT con jjwt 0.11.5), S16–S17 (REST CRUD con `listar`, `save`, `anula/{id}`, `busca/{code}`, `ResponseEntity`; «tomar una tabla de su trabajo y realizar un RestFul que contemple un CRUD»).

## Decisiones
- **Tabla del CRUD REST: Buses.**
- **Se usa axios.**
- **React no tiene base de datos propia:** consume la API de Spring, que usa la misma base MySQL.
- **Chaskis Analítica no reemplaza al Dashboard del administrador:** se complementan.

## Idea general
- La web Thymeleaf usa **sesión** (formLogin): el navegador guarda una cookie.
- La API es una **segunda puerta** para otros programas: responde **JSON** y **no usa sesión**. Se protege con **JWT**: el programa inicia sesión en `/api/auth/login`, recibe un **token firmado** y lo envía en cada petición en la cabecera `Authorization: Bearer <token>`.
- Las dos puertas usan **los mismos servicios** (`BusServicio`, `ReporteServicio`…): solo cambia el controlador (`@Controller` para vistas, `@RestController` para JSON).
- Arquitectura: **React (navegador) → HTTP + JWT → API Spring Boot → MySQL**. React nunca se conecta a la base directamente.

## Diferencia con el panel Thymeleaf
| | Dashboard (Thymeleaf) | Reportes (Thymeleaf) | Chaskis Analítica (React) |
|---|---|---|---|
| Para qué | Operación del **día** | Consultas del curso y **PDF** | Vista **gerencial** + gestión de flota por API |
| Datos | Hoy y la semana, sin filtros | Rango de fechas | Rango de fechas, comparaciones |

La analítica de React se enfoca en **comparar y ver tendencias**: este mes contra el anterior, rutas que suben o bajan, ocupación por ruta y servicio.

## Seguridad: dos cadenas en `SeguridadConfig`
1. **Cadena de la API** (`@Order(1)`, `securityMatcher("/api/**")`): sin sesión (`STATELESS`), CSRF desactivado, `JwtFiltro` antes de `UsernamePasswordAuthenticationFilter`, `/api/auth/login` público, el resto `hasRole("ADMIN")`. Sin token → **401**; token de otro rol → **403**; ambos en JSON.
2. **Cadena web** (`@Order(2)`, todo lo demás): formLogin, roles ADMIN / EMBARQUE / CLIENTE, 403 en `/acceso-denegado`.
- `/consulta-dni/**` y `/consulta-ruc/**` quedan en la cadena web (los usa el portal).

## Clases
| Clase | Paquete | Qué hace |
|---|---|---|
| `JwtUtil` | `util` | `generarToken(correo, roles)` (expira en 1 h), `extraerCorreo`, `extraerRoles`, `esTokenValido`. Clave en variable de entorno `JWT_CLAVE`. |
| `JwtFiltro` | `configuracion` | `OncePerRequestFilter`: lee `Authorization: Bearer`, valida y llena el `SecurityContextHolder`. |
| `AutenticacionApiControlador` | `controlador.api` | `POST /api/auth/login`. |
| `BusApiControlador` | `controlador.api` | CRUD REST de buses. |
| `ReporteApiControlador` | `controlador.api` | Datos de análisis en JSON (incluye JSON anidado). |
| `ManejadorErroresApi` | `excepcion` | `@RestControllerAdvice`: errores en JSON (400, 404, 409). |
| DTO | `dto.api` | `LoginPeticionDto`, `LoginRespuestaDto`, `BusDto`, `ResumenDto`, `VentaDiariaDto`, `RutaIngresoDto`, `ComparativoDto`, `ManifiestoDto` (con `List<PasajeroManifiestoDto>`). |

## Endpoints

### Autenticación
| Método | Ruta | Cuerpo | Respuesta |
|---|---|---|---|
| POST | `/api/auth/login` | `{"correo":"carlos.diaz@loschaskis.pe","contrasena":"..."}` | 200 `{"token":"eyJ...","nombre":"Carlos Díaz","rol":"ADMIN","expiraEn":3600}` · 401 `{"mensaje":"Correo o contraseña incorrectos"}` |

### CRUD REST: Buses
| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | `/api/buses/listar` | Lista los buses activos (`?todos=true` incluye inactivos) | 200 lista |
| GET | `/api/buses/busca/{placa}` | Busca por placa | 200 bus · 404 |
| POST | `/api/buses/save` | Crea un bus (`@RequestBody @Validated`) | 201 · 400 validación · 409 placa repetida |
| PUT | `/api/buses/actualiza/{id}` | Actualiza marca, modelo, año, estado | 200 · 400 · 404 |
| DELETE | `/api/buses/anula/{id}` | **Eliminación lógica** (activo = false) | 200 `{"mensaje":"Bus ABC-123 desactivado"}` · 404 · 409 si tiene viajes futuros |

Ejemplo de `BusDto`: `{"id":3,"placa":"ABC-123","servicio":"VIP","marca":"Marcopolo","modelo":"G8","anio":2023,"asientos":27,"estado":"OPERATIVO","activo":true}`

### Datos de análisis (solo lectura)
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/reportes/resumen` | `{"ingresosHoy":4350.00,"pasajesHoy":37,"salidasHoy":18,"ocupacionHoy":74.0}` |
| GET | `/api/reportes/ventas-por-dia?desde=2026-01-01&hasta=2026-01-31` | `[{"fecha":"2026-01-01","total":3980.00,"pasajes":41}, …]` |
| GET | `/api/reportes/ingresos-por-ruta?desde=…&hasta=…` | `[{"ruta":"Lima → Cusco","total":18450.00}, …]` |
| GET | `/api/reportes/medios-pago?desde=…&hasta=…` | `[{"metodo":"YAPE","cantidad":120,"total":…}, …]` |
| GET | `/api/reportes/comparativo-mensual?mes=2026-01` | `{"mesActual":{…},"mesAnterior":{…},"variacionPorcentaje":…,"porRuta":[…]}` |
| GET | `/api/viajes/{id}/manifiesto` | **JSON anidado**: `{"ruta":"Lima → Cusco","salida":"2026-01-24T17:00","bus":"ABC-123","choferes":["…","…"],"pasajeros":[{"asiento":7,"codigoBoleto":"CHK…-07","nombre":"Ana Pérez","estado":"ABORDO"}, …]}` |

### CORS
- Configuración global en `SeguridadConfig` (o `@CrossOrigin` en los controladores de la API) permitiendo `http://localhost:5173` (Vite) y el dominio donde se publique el React.

## Pruebas en Thunder Client (evidencia para el informe)
- Colección **«Los Chaskis API»** con un entorno que tiene `urlBase` y `token`.
- La petición de login guarda el token en `{{token}}` automáticamente (pestaña Tests: «set env variable» desde `json.token`).
- Peticiones: login correcto (200) y errado (401); listar sin token (401), con ADMIN (200) y con supervisor de embarque (403); buscar por placa (200/404); crear válido (201), inválido (400) y placa repetida (409); actualizar (200); anular (200) y con viajes futuros (409); resumen, ventas por día, ingresos por ruta, comparativo y manifiesto (200).
- La colección se exporta a `docs/thunder-client/los-chaskis-api.json`.

## Panel en React: «Chaskis Analítica»
Aplicación aparte, **React + Vite + axios**, que consume la API. Solo entra el ADMIN.

### Pantallas
1. **Ingreso** (`PaginaIngreso`): correo y contraseña → `POST /api/auth/login`; guarda el token en `sessionStorage`. Si no es ADMIN: «Tu cuenta no tiene acceso a este panel».
2. **Panel de análisis** (`PanelAnalisis`): indicadores de `/resumen`; comparativo del mes contra el anterior; gráficos con **Chart.js** (`react-chartjs-2`): ventas por día (líneas), ingresos por ruta (barras), medios de pago (dona); filtro de fechas.
3. **Gestión de flota** (`GestionBuses`): tabla de buses, buscar por placa, crear y editar en ventana modal, desactivar con confirmación. Usa los 5 endpoints del CRUD.
4. **Manifiesto** (`ConsultaManifiesto`): elegir un viaje y ver la lista de pasajeros (consume el JSON anidado).

### Técnica
- `axios` con una instancia (`servicioApi.js`) que agrega `Authorization: Bearer` a cada petición (interceptor) y, si recibe 401, borra el token y vuelve a Ingreso.
- URL de la API en variable de entorno `VITE_URL_API`.
- Estilo con la marca (azul profundo, dorado, blanco perla) y Bootstrap 5.
- Nombres de componentes, variables y archivos en español.
- Publicación: Cloudflare Pages o GitHub Pages; la API en Render.
