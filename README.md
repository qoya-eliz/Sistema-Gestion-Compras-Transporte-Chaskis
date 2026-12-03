# Los Chaskis

Sistema web de **venta de pasajes interprovinciales** y **gestión operativa** (flota, viajes y control de embarque) de la empresa ficticia Los Chaskis, con rutas entre Lima, Cusco y Arequipa.

**Contexto académico:** proyecto del curso Marcos de Desarrollo Web, Ingeniería de Sistemas e Informática, Universidad Tecnológica del Perú (UTP), 2026. Grupo 5.

## Índice

1. [Características principales](#características-principales)
2. [Tecnologías](#tecnologías)
3. [Arquitectura](#arquitectura)
4. [Base de datos](#base-de-datos)
5. [Configuración](#configuración)
6. [Ejecución en local](#ejecución-en-local)
7. [Módulos y estado](#módulos-y-estado)
8. [API REST](#api-rest)
9. [Cuentas de demostración](#cuentas-de-demostración)
10. [Pruebas](#pruebas)
11. [Despliegue](#despliegue-plan)
12. [Equipo](#equipo)

## Características principales

- **Portal de clientes:** búsqueda de viajes, elección de asientos con reserva temporal de 9 minutos, registro de pasajeros y compra.
- **Backoffice:** programación de viajes, flota (buses y choferes), rutas, tarifas, ventas y reportes.
- **Control de embarque:** salidas del día, marcado de abordaje y manifiesto en PDF.
- **Chaskis Analítica:** panel en React con indicadores y gráficos, consumiendo la API REST.

Cada viaje tiene **dos choferes** (principal y relevo). Las eliminaciones son lógicas: los registros se marcan como anulados, no se borran.

## Tecnologías

| Tecnología | Uso | Versión |
|---|---|---|
| Java | Lenguaje del backend | 21 |
| Spring Boot (MVC, Data JPA, Security, Validation, Mail) | Aplicación web y API | 3.5.16 |
| Thymeleaf | Vistas del portal y de los paneles | Gestionada por Spring Boot |
| Bootstrap y Bootstrap Icons | Interfaz web | Copias locales en `static/vendor` |
| MySQL | Base de datos `chaskis` | 8.0 |
| Maven Wrapper | Compilación | Incluido (`mvnw`) |
| jjwt | Tokens JWT | 0.11.5 |
| OpenPDF | Documentos PDF | 2.4.0 |
| ZXing | Códigos QR | 3.5.4 |
| React | Chaskis Analítica | ^19.3.1 |
| Vite | Servidor de desarrollo y compilación | ^8.4.0 |
| axios | Consumo de la API | ^1.22.0 |
| react-router-dom | Navegación | ^7.18.7 |
| Chart.js y react-chartjs-2 | Gráficos | ^4.6.2 y ^6.0.0 |
| Bootstrap (React) | Interfaz de Chaskis Analítica | ^5.3.9 |
| apiperu.dev | Consulta de DNI y RUC | Servicio externo |
| Gmail SMTP / Brevo | Correo en local / en producción | Servicios externos |

## Arquitectura

Flujo: vista o API → controlador → servicio → repositorio → MySQL.

```
base-datos/                  Scripts SQL
chaskis-web/                 Spring Boot (Thymeleaf + API REST) y Dockerfile
  src/main/java/pe/loschaskis/
    configuracion/           Seguridad y filtros
    controlador/             Acceso, administración, API, embarque y portal
    servicio/                Reglas de negocio
    repositorio/             Spring Data JPA
    modelo/  dto/            Entidades y objetos de transferencia
    excepcion/  util/        Errores, JWT, PDF y validaciones
  src/main/resources/
    templates/  static/      Vistas, estilos, scripts e imágenes
chaskis-analitica/           React + Vite
  src/componentes/  paginas/  servicios/  utilidades/
```

## Base de datos

La base `chaskis` tiene 14 tablas. Ejecuta los scripts en MySQL Workbench, **en este orden**:

| Orden | Script | Qué hace |
|---|---|---|
| 1 | `base-datos/01-esquema.sql` | Crea la base y las tablas. Se ejecuta una sola vez. |
| 2 | `base-datos/02-procedimientos.sql` | Crea los procedimientos almacenados. |
| 3 | `base-datos/03-catalogo.sql` | Carga el catálogo fijo y las cuentas de demostración. Una sola vez. |
| 4 | `base-datos/04-datos-demo.sql` | Genera viajes y ventas con fechas relativas a hoy (30 días atrás y 14 adelante). |

> **Atención:** el script 4 **borra** viajes, ventas, boletos, comprobantes y reservas antes de generar los nuevos. Ejecútalo de nuevo el día de la exposición para que las fechas sean las correctas.

Spring usa `ddl-auto=validate`: la aplicación verifica el esquema, pero no crea ni modifica tablas.

## Configuración

Copia `chaskis-web/.env.ejemplo` como `chaskis-web/.env` y completa los valores. El archivo `.env` **no se sube al repositorio**, y las claves nunca se escriben en el código ni en la documentación.

| Variable | Finalidad |
|---|---|
| `DB_URL`, `DB_USUARIO`, `DB_CONTRASENA` | Conexión a MySQL (obligatorias) |
| `JWT_CLAVE` | Firma de los tokens de la API (64 caracteres o más) |
| `APIPERU_TOKEN` | Consulta de DNI y RUC |
| `APIPERU_URL` | Dirección alternativa de apiperu.dev (opcional) |
| `CORREO_USUARIO`, `CORREO_CONTRASENA` | Gmail SMTP en local (contraseña de aplicación) |
| `CORREO_CONTACTO` | Destino del formulario de contacto |
| `BREVO_CLAVE`, `BREVO_REMITENTE` | Correo en producción |
| `CORS_ORIGENES` | Dominios adicionales permitidos para React, separados por coma |
| `URL_PUBLICA` | Dirección usada en los enlaces de los correos |
| `RECORDAR_CLAVE` | Clave de «Recordarme» (opcional) |
| `PORT` | Puerto del servidor (8080 si no se define) |
| `SPRING_PROFILES_ACTIVE` | Perfil activo (`local` por defecto) |
| `JAVA_OPTS` | Opciones de Java dentro de Docker |
| `VITE_URL_API` | Dirección de la API; va en `chaskis-analitica/.env` |

Perfiles de Spring:

| Archivo | Contenido |
|---|---|
| `application.properties` | Configuración común: lectura de `.env`, conexión, puerto, servicios externos y datos de la empresa. |
| `application-local.properties` | Laptop: SQL visible en consola, Thymeleaf sin caché y Gmail SMTP. |
| `application-produccion.properties` | Render: caché activa, cookie segura, pocas conexiones y correo con Brevo. |

## Ejecución en local

**Requisitos:** Java 21, MySQL 8.0 y Node.js 22 o superior (solo para React). Antes, prepara la base de datos y el archivo `.env`.

**1. Aplicación web y API** (`http://localhost:8080`), en PowerShell:

```powershell
cd chaskis-web
.\mvnw spring-boot:run
```

Para compilar y empaquetar sin ejecutar:

```powershell
.\mvnw clean package
```

**2. Chaskis Analítica** (`http://localhost:5173`), con la aplicación web encendida:

```powershell
cd chaskis-analitica
copy .env.ejemplo .env      # completa VITE_URL_API=http://localhost:8080
npm install
npm run dev
```

Para generar la versión de producción: `npm run build` (crea la carpeta `dist/`).

## Módulos y estado

«Implementado» indica que el código existe; no equivale a haber probado cada caso.

| Área | Funcionalidad | Estado |
|---|---|---|
| Acceso | Ingreso, registro, recuperación de contraseña y activación de cuentas | Implementado |
| Portal | Búsqueda de viajes, selección de asientos con reserva temporal de 9 minutos y registro de pasajeros | Implementado |
| Portal | Pago | Implementado como **simulación**; no hay pasarela de pago real |
| Portal | Confirmación, pasajes con QR, comprobante, Mis reservas y Mi cuenta | Implementado |
| Portal | Contacto, términos, privacidad, preguntas frecuentes y libro de reclamaciones | Implementado |
| Administración | Dashboard, viajes (programación y reprogramación), buses, choferes, rutas y tarifas | Implementado |
| Administración | Ventas, reportes, usuarios, terminales, servicios y exportación a PDF | Implementado |
| Embarque | Salidas del día, marcado de abordaje, código de boleto, registro de salida y manifiesto PDF | Implementado |
| API y React | Login JWT, buses, indicadores, gráficos y manifiestos | Implementado |
| Integraciones | Consulta real a apiperu.dev y envío real de correos | Pendiente de verificar |
| Despliegue | Publicación en la nube | Pendiente |

## API REST

Las rutas `/api/**` no usan sesión. Salvo el login, requieren la cabecera `Authorization: Bearer <token>` de un usuario con rol **ADMIN**. El token se obtiene en el login y dura 1 hora. Sin token válido la API responde `401`; con un rol sin permisos, `403`.

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Recibe `correo` y `contrasena`; devuelve el token |
| GET | `/api/buses/listar` | Lista de buses |
| GET | `/api/buses/busca/{placa}` | Busca un bus por placa |
| POST | `/api/buses/save` | Registra un bus |
| PUT | `/api/buses/actualiza/{id}` | Actualiza un bus |
| DELETE | `/api/buses/anula/{id}` | Anula un bus (eliminación lógica) |
| GET | `/api/reportes/resumen` | Indicadores del día |
| GET | `/api/reportes/ventas-por-dia?desde=&hasta=` | Ventas por día |
| GET | `/api/reportes/ingresos-por-ruta?desde=&hasta=` | Ingresos por ruta |
| GET | `/api/reportes/medios-pago?desde=&hasta=` | Medios de pago |
| GET | `/api/reportes/comparativo-mensual?mes=AAAA-MM` | Comparativo mensual |
| GET | `/api/viajes/listar?fecha=AAAA-MM-DD` | Viajes de una fecha |
| GET | `/api/viajes/{id}/manifiesto` | Manifiesto con choferes y pasajeros |

Los parámetros de consulta son opcionales. Las fechas usan el formato `AAAA-MM-DD`. Para probar la API se incluye la colección de Thunder Client en `docs/thunder-client/`.

Fuera de `/api`, el portal usa `GET /consulta-dni/{numero}` y `GET /consulta-ruc/{numero}`. Son públicas y tienen límite de consultas por minuto.

## Cuentas de demostración

Hay usuarios de los tres roles (administradores, personal de embarque y clientes), definidos en `base-datos/03-catalogo.sql`. La contraseña de demostración no se publica en este documento.

## Pruebas

Las pruebas realizadas fueron manuales. El proyecto no incluye pruebas automatizadas.

Pendientes de verificar:

- Consulta real a apiperu.dev.
- Envío real de correos con Gmail y con Brevo.
- Construcción de la imagen Docker.
- Revisión en el navegador de las imágenes y de sus respaldos.

## Despliegue (plan)

Este despliegue **todavía no se ha realizado**:

```
Navegador → Cloudflare Pages (React) → API en Render (Spring Boot) → Aiven (MySQL)
```

1. **Aiven:** crear el servicio MySQL y ejecutar los cuatro scripts.
2. **Render:** construir con `chaskis-web/Dockerfile` usando el perfil `produccion`, y definir las variables de entorno. El correo saldrá por Brevo.
3. **Cloudflare Pages:** compilar `chaskis-analitica` con `npm run build`, publicar `dist/` y definir `VITE_URL_API`.
4. Agregar el dominio de React en `CORS_ORIGENES` y la dirección de la aplicación en `URL_PUBLICA`.

## Equipo

Grupo 5

| Integrante |
|---|
| Aguilar Vila, Angeles Abril |
| Auqui Alvarez, Diego Alonso |
| Chuquiruna Aguilar, Elsa Elizabeth |
| Torres Arevalo, Freddy Joel |

Docente: Moreno Cueva, Máximo Alberto.
