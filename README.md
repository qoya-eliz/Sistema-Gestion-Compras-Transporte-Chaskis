# Los Chaskis

Sistema web de **venta de pasajes interprovinciales** y **gestión operativa** de la empresa ficticia Los Chaskis (rutas entre Lima, Cusco y Arequipa).
Proyecto final del curso Marcos de Desarrollo Web, UTP, 2026. Grupo 5.

## Qué incluye

| Parte | Para quién | Qué hace |
|---|---|---|
| **Portal del cliente** | Pasajeros | Busca viajes, elige asientos (reserva de 9 minutos), registra pasajeros con consulta de DNI, paga (simulado), recibe pasajes con QR y comprobante por correo, y revisa sus compras. |
| **Panel de administración** | ADMIN | Dashboard, viajes (programación en lote, choques de bus y choferes, reprogramación con aviso por correo), buses, choferes, rutas y tarifas, ventas, reportes con PDF, usuarios y configuración. |
| **Panel de embarque** | EMBARQUE | Salidas del día por terminal, plano con Abordó/Ausente/Pendiente, lector de código de boleto, registro de salida y manifiesto en PDF. |
| **API REST con JWT** | Otros programas | Login, CRUD de buses, datos de análisis y manifiesto en JSON anidado. Solo ADMIN. |
| **Chaskis Analítica (React)** | Gerencia | Panel con indicadores, comparativo mensual y gráficos, más gestión de flota y manifiestos por la API. |

Cada viaje tiene **dos choferes** (principal y relevo). Todas las eliminaciones son lógicas.

## Tecnologías

- **Backend:** Java 21, Spring Boot 3.5, Spring MVC + Thymeleaf, Spring Data JPA (Hibernate), Spring Security (sesión para la web y JWT para `/api/**`), Bean Validation.
- **Base de datos:** MySQL 8 (consultas con `SELECT new` y DTO, consulta nativa con proyección y procedimientos almacenados con `@Procedure`).
- **Otras librerías:** jjwt 0.11.5, OpenPDF (PDF), ZXing (QR), Chart.js.
- **Frontend web:** Bootstrap 5.3, Bootstrap Icons, JavaScript sin frameworks.
- **React:** React, Vite, axios, react-router-dom, chart.js con react-chartjs-2, Bootstrap.
- **Servicios externos:** apiperu.dev (consulta de DNI y RUC) y Brevo (correo en producción; Gmail SMTP en local).
- **Despliegue:** Docker en Render (aplicación), Aiven (MySQL) y Cloudflare Pages (React).

## Estructura del repositorio

```
chaskis-web/         Spring Boot (Thymeleaf + API REST) con su Dockerfile
chaskis-analitica/   React + Vite (panel gerencial)
base-datos/          Scripts SQL: esquema, procedimientos, catálogo y datos de demostración
docs/                Especificación, guía de despliegue, lista de verificación, Thunder Client y capturas
```

## Instalar y ejecutar en local

Requisitos: **Java 21**, **MySQL 8** y **Node.js 22** (solo para React). Maven no hace falta: se usa el Maven Wrapper.

### 1. Base de datos
En MySQL Workbench, ejecutar en orden los scripts de `base-datos/`:
`01-esquema.sql`, `02-procedimientos.sql`, `03-catalogo.sql`, `04-datos-demo.sql`.

`04-datos-demo.sql` genera viajes y ventas con fechas relativas a hoy (30 días atrás y 14 adelante). La mañana de la exposición se vuelve a ejecutar **solo ese script**; borra viajes, ventas y reservas.

### 2. Configuración
Copiar `chaskis-web/.env.ejemplo` como `chaskis-web/.env` (no se sube al repositorio) y completar al menos:

```
DB_URL=jdbc:mysql://localhost:3306/chaskis
DB_USUARIO=
DB_CONTRASENA=
JWT_CLAVE=            # texto aleatorio de 64 caracteres o más
```

Opcionales: `APIPERU_TOKEN` (sin él, los nombres con DNI se escriben a mano), `CORREO_USUARIO` y `CORREO_CONTRASENA` (Gmail con contraseña de aplicación; sin ellos no se envían correos), `CORREO_CONTACTO`.

### 3. Aplicación web y API
Desde la carpeta `chaskis-web` (en PowerShell, `.\mvnw`):

```
./mvnw spring-boot:run      # arranca en http://localhost:8080
./mvnw clean package        # compila y empaqueta
```

### 4. React (Chaskis Analítica)
Con la aplicación web encendida, desde `chaskis-analitica`:

```
copy .env.ejemplo .env      # VITE_URL_API=http://localhost:8080
npm install
npm run dev                 # http://localhost:5173
npm run build               # genera dist/
```

### 5. Probar la API con Thunder Client
Importar `docs/thunder-client/los-chaskis-api.json` y `los-chaskis-entorno.json`, elegir el entorno **Local**, escribir la contraseña de demostración en la variable `claveDemo` y ejecutar la colección (30 peticiones; el código esperado va en el nombre de cada una). Primero el login, que guarda el token.

## Cómo se despliega

`Navegador → Render (Docker, Spring Boot) → Aiven (MySQL)` y `Navegador → Cloudflare Pages (React) → API de Render`.

- **Base de datos:** MySQL en Aiven, base `chaskis` creada con los 4 scripts.
- **Aplicación:** Render con el `Dockerfile` de `chaskis-web` (multi-etapa, Java 21, perfil `produccion`, puerto `PORT`). En producción el correo sale por la API HTTP de Brevo porque Render gratis bloquea SMTP.
- **React:** Cloudflare Pages construye `chaskis-analitica` y usa `VITE_URL_API` para llegar a la API; la API acepta ese dominio por `CORS_ORIGENES`.

Pasos detallados, variables de entorno y qué valor lleva cada una: [`docs/despliegue.md`](docs/despliegue.md).
Lista de comprobación para producción: [`docs/lista-verificacion-produccion.md`](docs/lista-verificacion-produccion.md).

**Nunca se suben claves al repositorio.** Todas van en variables de entorno; `.env` está en `.gitignore`.

## Cuentas de prueba

Datos ficticios (dominio `@loschaskis.pe`). La contraseña de demostración es la misma para todas y está en el informe.

| Rol | Nombre | Correo |
|---|---|---|
| Administrador | Carlos Díaz Ramírez | carlos.diaz@loschaskis.pe |
| Administrador | Mariela Quispe Torres | mariela.quispe@loschaskis.pe |
| Supervisor de embarque | Rosa Huamán Flores | rosa.huaman@loschaskis.pe |
| Supervisor de embarque | Jorge Ccama Mamani | jorge.ccama@loschaskis.pe |
| Supervisor de embarque | Lucía Paredes Salas | lucia.paredes@loschaskis.pe |
| Cliente | Angeles Abril Aguilar Vila | correo real del grupo (ver `base-datos/03-catalogo.sql`) |

Los correos del personal son inventados y no reciben mensajes. Para probar la activación de personal nuevo o la recuperación de contraseña se usa un correo real del grupo.

## Enlaces publicados

| | Dirección |
|---|---|
| Aplicación web y API (Render) | _pendiente: completar tras el despliegue_ |
| Chaskis Analítica (Cloudflare Pages) | _pendiente: completar tras el despliegue_ |

Render gratis se duerme tras 15 minutos sin visitas; la primera carga puede tardar cerca de un minuto.

## Capturas

| | |
|---|---|
| ![Ingreso](docs/capturas/01-ingreso.png) | ![Resultados de búsqueda](docs/capturas/02-portal-resultados.png) |
| Ingreso único para los tres roles | Portal: resultados de búsqueda |
| ![Elección de asientos](docs/capturas/03-portal-asientos.png) | ![Confirmación de compra](docs/capturas/04-portal-confirmacion.png) |
| Portal: elección de asientos | Portal: confirmación de la compra |
| ![Dashboard del administrador](docs/capturas/05-admin-dashboard.png) | ![Salidas del día](docs/capturas/06-embarque-salidas.png) |
| Administración: dashboard | Embarque: salidas del día |
| ![Ficha de salida](docs/capturas/07-embarque-ficha.png) | ![Gráficos de React](docs/capturas/08-react-graficos.png) |
| Embarque: ficha con plano de cuatro estados | React: gráficos de análisis |

![Gestión de flota en React](docs/capturas/09-react-buses.png)

## Documentación

La especificación completa está en [`docs/especificacion/`](docs/especificacion/).
