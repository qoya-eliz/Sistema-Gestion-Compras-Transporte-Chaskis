# Guía de construcción — Los Chaskis

Estructura completa del proyecto y fases de trabajo. Las reglas están en `CLAUDE.md` (raíz del repositorio).

## Documentos
| Archivo | Contenido |
|---|---|
| `01-marca.md` | Identidad, paleta, valores, logo |
| `02-imagenes-y-estilo.md` | Estilo visual y lista de imágenes con tamaños |
| `03-vistas-portal.md` | Portal (A1–A10), acceso (B1–B5), reserva de 9 minutos, reprogramación |
| `04-panel-admin.md` | Panel del administrador (C1–C9), PDF, tipos de eliminación |
| `05-panel-embarque.md` | Panel del supervisor de embarque (D1–D2) |
| `06-api-react.md` | API REST con JWT y aplicación React |
| `07-modelo-datos.md` | 14 tablas y procedimientos |
| `08-datos-iniciales.md` | Scripts SQL y datos de prueba |
| `09-configuracion.md` | Repositorio, variables de entorno, cuentas de prueba |
| `10-patrones-del-docente.md` | Cómo programa el docente (seguir estos patrones) |
| `11-rubrica.md` | Rúbrica de evaluación |

---

## 1. Estructura del repositorio
```
Sistema-Gestion-Compras-Transporte-Chaskis/
├── CLAUDE.md
├── README.md                     ← instalar, ejecutar, cuentas de prueba, enlaces
├── .gitignore                    ← target/ node_modules/ dist/ .env *.local
├── base-datos/
│   ├── 01-esquema.sql
│   ├── 02-procedimientos.sql
│   ├── 03-catalogo.sql
│   └── 04-datos-demo.sql
├── chaskis-web/                  ← Spring Boot (Thymeleaf + API REST)
├── chaskis-analitica/            ← React + Vite
└── docs/
    ├── especificacion/
    ├── thunder-client/los-chaskis-api.json
    ├── capturas/
    └── diagrama-er.png
```

---

## 2. `chaskis-web` (Spring Boot)

### Dependencias (`pom.xml`)
Java 21 · Spring Boot 3.5.x · `spring-boot-starter-web`, `-thymeleaf`, `-data-jpa`, `-validation`, `-security`, `-mail` · `thymeleaf-extras-springsecurity6` · `mysql-connector-j` · `jjwt-api`, `jjwt-impl`, `jjwt-jackson` 0.11.5 · OpenPDF (`com.github.librepdf:openpdf`) · ZXing (`com.google.zxing:core` y `javase`) · `spring-boot-devtools` (solo desarrollo) · `spring-boot-starter-test`.
Con Maven Wrapper (`mvnw`): no hace falta instalar Maven.
Bootstrap 5.3, Bootstrap Icons, Chart.js y las fuentes (Poppins, Inter) se guardan **localmente** en `static/vendor/` (la aplicación no depende de un CDN el día de la exposición).

### Paquetes y clases (`src/main/java/pe/loschaskis/`)
```
LosChaskisAplicacion.java              ← @SpringBootApplication @EnableScheduling

configuracion/
├── SeguridadConfig.java               ← 2 cadenas: @Order(1) /api/** con JWT, @Order(2) web formLogin
├── JwtFiltro.java                     ← OncePerRequestFilter
├── ManejadorExitoIngreso.java         ← redirige según rol: ADMIN→/admin, EMBARQUE→/embarque,
│                                        CLIENTE→ página anterior (o la compra en curso)
├── AplicacionConfig.java              ← RestTemplate, PasswordEncoder (BCrypt), CORS
└── PropiedadesEmpresa.java            ← @ConfigurationProperties: RUC, razón social, dirección

modelo/
├── Usuario  TokenUsuario  Terminal  Servicio  Ruta  Tarifa  Bus  Chofer  Viaje
├── ReservaTemporal  Venta  Boleto  Comprobante  Correlativo
└── enumeracion/
    ├── Rol  TipoDocumento  TipoToken  EstadoBus  CategoriaLicencia
    └── EstadoViaje  MetodoPago  EstadoEmbarque  TipoComprobante

repositorio/                           ← un JpaRepository por entidad
├── UsuarioRepositorio  TokenUsuarioRepositorio  TerminalRepositorio  ServicioRepositorio
├── RutaRepositorio  TarifaRepositorio  BusRepositorio  ChoferRepositorio  ViajeRepositorio
├── ReservaTemporalRepositorio  VentaRepositorio  BoletoRepositorio  ComprobanteRepositorio
└── CorrelativoRepositorio             ← @Procedure sp_siguiente_correlativo

servicio/
├── UsuarioDetallesServicio            ← UserDetailsService (login por correo)
├── CuentaServicio                     ← registro de cliente, recuperar contraseña, activar personal
├── UsuarioServicio                    ← CRUD del personal, activar/desactivar clientes
├── ConfiguracionServicio              ← terminales y servicios
├── RutaServicio                       ← rutas con sus 3 tarifas
├── BusServicio                        ← lo usan el panel y la API
├── ChoferServicio
├── ViajeServicio                      ← programar, lote, choques (bus y dos choferes), reprogramar
├── BusquedaServicio                   ← resultados del portal con filtros y orden
├── AsientoServicio                    ← plano y ocupación (boletos + reservas vigentes)
├── ReservaServicio                    ← apartar 9 minutos y limpieza @Scheduled
├── CompraServicio                     ← pago simulado @Transactional, venta, boletos, comprobante
├── ComprobanteServicio                ← serie y número, IGV
├── ConsultaDocumentoServicio          ← apiperu.dev (DNI y RUC) con RestTemplate y caché en Map
├── CorreoServicio                     ← interfaz
├── CorreoSmtpServicio                 ← Gmail (perfil local)
├── CorreoBrevoServicio                ← API HTTP de Brevo (perfil produccion)
├── EmbarqueServicio                   ← marcar, deshacer, registrar salida
├── EstadoViajeServicio                ← @Scheduled: EN_RUTA → FINALIZADO al pasar la llegada
├── DashboardServicio
└── ReporteServicio                    ← lo usan Reportes (web) y la API

controlador/
├── portal/
│   ├── InicioControlador              ← A1 y formulario de contacto
│   ├── BusquedaControlador            ← A2
│   ├── CompraControlador              ← A3 asientos, A4 pasajeros, A5 pago, A6 confirmación
│   ├── MisReservasControlador         ← A7
│   ├── CuentaControlador              ← A8
│   ├── PaginaInformativaControlador   ← A10
│   └── ConsultaDocumentoControlador   ← /consulta-dni/{dni}, /consulta-ruc/{ruc} (JSON)
├── acceso/
│   └── AccesoControlador              ← login, registro, recuperar, restablecer, activar, 403
├── admin/
│   ├── DashboardControlador  ViajeControlador  BusControlador  ChoferControlador
│   └── RutaControlador  VentaControlador  ReporteControlador  UsuarioControlador
│       ConfiguracionControlador
├── embarque/
│   └── EmbarqueControlador
└── api/
    ├── AutenticacionApiControlador  BusApiControlador
    └── ReporteApiControlador          ← incluye /api/viajes/{id}/manifiesto

dto/
├── CompraEnCurso                      ← en sesión: viaje, asientos, pasajeros, contacto, expira_en
├── FormularioPasajero  FormularioPago  FormularioRegistro  FormularioViaje
├── ResultadoViajeDto  AsientoDto  FilaManifiestoDto  IndicadorDto
├── SerieGraficoDto  VentaDiariaDto  RutaIngresoDto  MedioPagoDto
├── OcupacionServicioProyeccion        ← interfaz para la consulta nativa
└── api/  LoginPeticionDto  LoginRespuestaDto  BusDto  ResumenDto  ComparativoDto
          ManifiestoDto  PasajeroManifiestoDto

excepcion/
├── ReglaNegocioExcepcion              ← «El bus ya tiene un viaje en ese horario», etc.
├── RecursoNoEncontradoExcepcion
├── ManejadorErroresWeb                ← @ControllerAdvice → páginas 404 / 500
└── ManejadorErroresApi                ← @RestControllerAdvice → JSON 400 / 401 / 403 / 404 / 409

util/
├── JwtUtil
├── GeneradorPdf                       ← una clase para todos los listados PDF
├── GeneradorComprobantePdf            ← boleta/factura y pasajes con QR
├── GeneradorQr                        ← ZXing
└── FormatoUtil                        ← soles, fechas, duración «23 h 30 min»
```
Se pueden agregar DTO o métodos auxiliares si hacen falta, siempre con nombres en español; clases nuevas fuera de esta lista se consultan primero.

### Configuración (`src/main/resources/`)
```
application.properties                 ← común; todo dato sensible como ${VARIABLE}
application-local.properties           ← Gmail SMTP, logs SQL
application-produccion.properties      ← Brevo, caché de plantillas
```

### Vistas (`src/main/resources/templates/`)
```
fragmentos/
├── portal.html          ← cabecera (navbar), pie (footer), barra de pasos de la compra
├── admin.html           ← barra lateral, barra superior
├── embarque.html        ← barra superior con selector de terminal
├── comunes.html         ← imagenConRespaldo, paginación, modal de confirmación, alertas, etiquetas de estado
├── asientos.html        ← plano de asientos (A3, detalle de viaje del admin y D2)
└── textos-legales.html  ← términos y privacidad (páginas A10 y modales de A5 y B5)

portal/   inicio  resultados  asientos  pasajeros  pago  confirmacion  mis-reservas
          detalle-reserva  mi-cuenta  mis-datos  cambiar-contrasena  preguntas-frecuentes
          terminos  privacidad  libro-reclamaciones
acceso/   ingreso  registro  recuperar  restablecer  activar-cuenta  acceso-denegado
admin/    dashboard
          viajes/        listar  formulario  detalle  reprogramar
          buses/         listar  formulario
          choferes/      listar  formulario
          rutas/         listar  formulario
          ventas/        listar  detalle
          reportes/      listar
          usuarios/      listar  formulario
          configuracion/ terminales  servicios  formulario-terminal  formulario-servicio
embarque/ salidas  ficha
correo/   pasaje  recuperar-contrasena  activar-cuenta  contrasena-cambiada  reprogramacion
          contacto-empresa  contacto-recibido
error/    404  500
```

### Archivos estáticos (`src/main/resources/static/`)
```
css/
├── chaskis.css          ← variables de marca (--azul-profundo, --dorado-andino…), tipografías, botones
├── portal.css           ← portada, tarjetas, buscador flotante, animaciones al hacer scroll
├── panel.css            ← admin y embarque
└── asientos.css         ← plano de asientos (colores de estados)
js/
├── animaciones.js       ← aparición al hacer scroll
├── asientos.js          ← selección y panel «Tus asientos»
├── temporizador.js      ← cuenta regresiva de 9 minutos (lee expira_en del servidor)
├── consulta-documento.js← DNI/RUC: llena y bloquea nombres
├── graficos.js          ← colores comunes de Chart.js
└── embarque.js          ← lector de código y filtros del manifiesto
vendor/   bootstrap/  bootstrap-icons/  chartjs/  fuentes/
img/      ← imágenes de 02-imagenes-y-estilo.md + LEEME.md con la lista
```

---

## 3. Imágenes: espacios reservados
Cada imagen se coloca con el fragmento **`imagenConRespaldo(archivo, ancho, alto, texto)`** de `fragmentos/comunes.html`: un marco con la proporción fija (`aspect-ratio`); si el archivo no existe (`onerror`), muestra degradado azul profundo con el isotipo dorado (dibujado en SVG dentro del fragmento, para que funcione aunque falte `isotipo-chaski.png`) y una etiqueta pequeña «portada-inicio.jpg · 1920 × 1000». Así el diseño se ve completo desde el primer día y, al copiar la foto en `static/img/`, aparece sola sin tocar el código. La lista completa está en `02-imagenes-y-estilo.md`.

---

## 4. `chaskis-analitica` (React + Vite)
```
chaskis-analitica/
├── .env.ejemplo                 ← VITE_URL_API=http://localhost:8080
├── package.json                 ← react, react-dom, react-router-dom, axios, chart.js,
│                                  react-chartjs-2, bootstrap
└── src/
    ├── main.jsx  App.jsx  estilos.css
    ├── servicios/servicioApi.js       ← instancia axios + interceptor Bearer y 401
    ├── componentes/  BarraNavegacion.jsx  RutaProtegida.jsx  TarjetaIndicador.jsx
    │                 ModalBus.jsx  ModalConfirmacion.jsx
    └── paginas/      PaginaIngreso.jsx  PanelAnalisis.jsx  GestionBuses.jsx  ConsultaManifiesto.jsx
```

---

## 5. Fases (en este orden)
Al final de cada fase: compilar, hacer la comprobación, informar y hacer commit. **No empezar la siguiente sin confirmación.**

| Fase | Leer | Construye | Comprobación |
|---|---|---|---|
| **1. Base del proyecto y datos** | 07, 08, 09 | `pom.xml`, `mvnw`, paquetes, 14 entidades y enumeraciones, repositorios, los 4 scripts SQL, `application*.properties`, `.env.ejemplo`, fragmentos base y `chaskis.css` con la marca, `imagenConRespaldo` | Los scripts se ejecutan en MySQL sin errores; la aplicación arranca con `ddl-auto=validate`; las cantidades de cada tabla coinciden con `08-datos-iniciales.md`; no hay choques de bus ni de choferes en los viajes generados |
| **2. Seguridad y acceso** | 03 (B1–B5, A9), 04 (C8), 09 | `SeguridadConfig` (cadena web), ingreso único, redirección por rol, menús con `sec:authorize`, 403, registro de cliente, recuperar contraseña y activar personal por correo, Usuarios y roles | Cada cuenta de prueba entra a su panel; un cliente que abre `/admin` ve 403; llega el correo de recuperación a la cuenta real del grupo |
| **3. API externa (DNI y RUC)** | 03, 09 | `ConsultaDocumentoServicio`, `/consulta-dni`, `/consulta-ruc`, `consulta-documento.js`; registro y choferes con nombres bloqueados | Un DNI real llena los nombres; un DNI inexistente muestra el aviso y deja escribir; el token no aparece en el código |
| **4. Panel de administración** | 04 | Dashboard, Viajes (lote, choques de bus y dos choferes, reprogramación con correo), Buses, Choferes, Rutas y tarifas, Ventas, Reportes (`SELECT new`, nativa, `@Procedure`), Configuración, `GeneradorPdf` y todos los PDF | Cada CRUD crea, edita y desactiva; programar un viaje con un chofer ocupado muestra el error; los indicadores y gráficos muestran los datos de prueba; cada PDF se abre |
| **5. Portal y compra** | 01, 02, 03 | A1–A10: inicio, búsqueda con filtros, asientos con reserva de 9 minutos, pasajeros (con ingreso o registro sin perder la compra), pago simulado, comprobante con IGV, pasajes con QR, correo, Mis reservas, Mi cuenta | Compra completa sin cuenta y con cuenta; dos navegadores no pueden tomar el mismo asiento; al vencer los 9 minutos se liberan los asientos; llega el correo con los PDF |
| **6. Panel de embarque** | 05 | D1 y D2: selector de terminal, plano, manifiesto, marcar, deshacer, lector de código, registrar salida, manifiesto PDF, tarea de Finalizado | Marcar y deshacer funcionan; al registrar la salida los pendientes pasan a Ausente y el viaje a En ruta; queda registrado quién marcó |
| **7. API REST con JWT y React** | 06 | `JwtUtil`, `JwtFiltro`, cadena `/api/**`, login, CRUD de buses, reportes, manifiesto, colección de Thunder Client; aplicación React completa | Todas las pruebas de Thunder Client dan el código esperado (200, 201, 400, 401, 403, 404, 409); React inicia sesión, gestiona buses y muestra gráficos |
| **8. Despliegue y cierre** | 09 | Dockerfile, perfil de producción, base en Aiven (esquema nuevo), Render, publicación de React, README | La aplicación publicada funciona con las cuentas de prueba; React publicado consume la API publicada |

Por qué este orden: la base y la seguridad sostienen todo lo demás; la consulta de DNI se usa en registro, choferes y pasajeros; el panel del administrador va antes que el portal porque crea los viajes que el portal vende; embarque necesita ventas; la API y React reutilizan los servicios ya probados.
