# Configuración, credenciales y repositorio — Los Chaskis

**Nunca escribir claves reales en el código, en el repositorio ni en el chat.** Todo va en variables de entorno.

## Repositorio (un repositorio, carpetas separadas)
```
Sistema-Gestion-Compras-Transporte-Chaskis/
├── CLAUDE.md
├── README.md
├── chaskis-web/          ← Spring Boot (Thymeleaf + API REST), con su Dockerfile
├── chaskis-analitica/    ← React + Vite (panel gerencial)
├── base-datos/           ← scripts de creación, procedimientos y datos
└── docs/                 ← especificación, colección de Thunder Client, capturas
```
- Render publica `chaskis-web` (Root Directory = `chaskis-web`).
- Cloudflare Pages o GitHub Pages publica `chaskis-analitica`.
- `.gitignore`: `target/`, `node_modules/`, `dist/`, `.env`, `*.local`.

## Base de datos
- **Desarrollo:** MySQL local (MySQL Workbench o XAMPP), esquema `chaskis`.
- **Producción:** el servicio MySQL gratuito que el grupo ya tiene en Aiven, con una **base nueva** `chaskis`. Aiven ya no permite crear servicios MySQL gratuitos nuevos (desde el 6/11/2026) y apagará los existentes el **21/12/2026**, borrando sus datos. No eliminar ese servicio. Después de esa fecha: plan Developer de Aiven (5 USD/mes) o Clever Cloud / Azure MySQL (probar antes `CREATE PROCEDURE`).
- Los scripts de `base-datos/` deben permitir recrear la base en cualquier proveedor.

## Variables de entorno
| Variable | Para qué | Valor en local |
|---|---|---|
| `DB_URL` | Conexión a MySQL | `jdbc:mysql://localhost:3306/chaskis` |
| `DB_USUARIO` / `DB_CONTRASENA` | Usuario de MySQL | los del MySQL local |
| `APIPERU_TOKEN` | Consulta de DNI y RUC (apiperu.dev) | token del panel de apiperu.dev |
| `CORREO_USUARIO` / `CORREO_CONTRASENA` | Envío de correos en local (Gmail SMTP) | cuenta Gmail + «contraseña de aplicación» |
| `BREVO_CLAVE` / `BREVO_REMITENTE` | Envío de correos en Render (Render gratis bloquea SMTP) | solo en producción |
| `JWT_CLAVE` | Firma de los tokens de la API | texto aleatorio de 64 caracteres o más |
| `URL_PUBLICA` | Armar enlaces en correos | `http://localhost:8080` |
| `VITE_URL_API` (React) | URL de la API | `http://localhost:8080` |

En `application.properties` se leen así: `spring.datasource.url=${DB_URL}`, `apiperu.token=${APIPERU_TOKEN}`, etc. En local se cargan desde la configuración de ejecución del editor o un archivo `.env` que no se sube. Se incluye un `.env.ejemplo` con los nombres de las variables y valores vacíos.

Perfiles: `local` (Gmail SMTP, logs SQL) y `produccion` (Brevo, caché de plantillas).

## Cuentas de prueba (datos ficticios; dominio `@loschaskis.pe`)
Los correos del personal son inventados y **no reciben mensajes**; por eso sus cuentas ya tienen contraseña en el script. Para demostrar la activación de personal nuevo o la recuperación de contraseña se usa un correo real del grupo.

| Rol | Nombre | Correo |
|---|---|---|
| ADMIN | Carlos Díaz Ramírez | carlos.diaz@loschaskis.pe (primer administrador) |
| ADMIN | Mariela Quispe Torres | mariela.quispe@loschaskis.pe |
| EMBARQUE | Rosa Huamán Flores | rosa.huaman@loschaskis.pe |
| EMBARQUE | Jorge Ccama Mamani | jorge.ccama@loschaskis.pe |
| EMBARQUE | Lucía Paredes Salas | lucia.paredes@loschaskis.pe |
| CLIENTE | Angeles Abril Aguilar Vila | correo real del grupo |

- Correos de la empresa que aparecen en la interfaz: `ventas@loschaskis.pe` (contacto) y `no-responder@loschaskis.pe` (remitente que se muestra; en Gmail/Brevo se usa el remitente verificado real).
- Datos ficticios de la empresa para comprobantes (en `application.properties`): Los Chaskis S.A.C., RUC 20600000001 (ficticio), dirección del counter de Lima.
