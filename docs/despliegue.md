# Guía de despliegue — Los Chaskis

Orden: **GitHub → Aiven (base de datos) → Brevo (correo) → Render (aplicación) → Cloudflare Pages (React) → ajuste final de CORS**.
Los nombres de botones y menús de cada web pueden variar un poco; si algo no coincide, busca el equivalente.

> **Nunca pegues claves en el chat, en el código ni en GitHub.** Las claves van solo en los paneles de Render y Cloudflare.

## 0. Antes de empezar

- **Fecha límite de Aiven:** el servicio MySQL gratuito se apaga el **21/12/2026** y borra los datos. No lo elimines. Si la exposición es después, hay que pasar a otro proveedor (ver el final).
- **Render gratis se duerme** tras 15 minutos sin visitas. La primera visita tarda cerca de un minuto en despertar. Ábrelo 5 minutos antes de exponer.
- Genera dos textos aleatorios (para `JWT_CLAVE` y `RECORDAR_CLAVE`). En PowerShell:

```powershell
-join ((48..57)+(65..90)+(97..122) | Get-Random -Count 64 | ForEach-Object {[char]$_})
```

Ejecútalo dos veces y guarda cada resultado en un bloc de notas **fuera** del repositorio.

## 1. Subir el repositorio a GitHub

El repositorio local todavía no tiene remoto.

1. En <https://github.com/new> crea un repositorio **vacío** (sin README ni .gitignore). Público o privado: ambos sirven.
2. En la carpeta del proyecto:

```powershell
git remote add origin https://github.com/TU-USUARIO/NOMBRE-DEL-REPO.git
git branch -M main
git push -u origin main
```

3. Comprueba en GitHub que **no** aparezcan archivos `.env` (solo `.env.ejemplo`).

## 2. Base de datos en Aiven

1. Entra a <https://console.aiven.io> y abre el servicio MySQL gratuito del grupo (**no crees uno nuevo ni borres el existente**).
2. En **Overview → Connection information** copia: **Host**, **Port**, **User** (normalmente `avnadmin`) y **Password** (botón de mostrar). Anota el nombre del servicio.
3. En **Allowed IP addresses** debe estar abierto (`0.0.0.0/0`, el valor por defecto): Render gratis no tiene IP fija.
4. Desde tu PC, en la carpeta `base-datos`, carga los 4 scripts **en orden** con el cliente `mysql` (viene con MySQL Workbench/Server; en Windows está en `C:\Program Files\MySQL\MySQL Server 8.0\bin`). Reemplaza `HOST` y `PUERTO`; pedirá la contraseña en cada comando:

```powershell
$mysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$conexion = @("--host=HOST", "--port=PUERTO", "--user=avnadmin", "--password", "--ssl-mode=REQUIRED", "--default-character-set=utf8mb4")
foreach ($f in "01-esquema.sql","02-procedimientos.sql","03-catalogo.sql","04-datos-demo.sql") {
    Write-Host "Cargando $f"
    & $mysql @conexion -e "source $f"
}
```

   Se usa `source` y no `Get-Content ... | mysql`: la tubería de Windows PowerShell 5.1 convierte las tildes y las «ñ» en «?» antes de llegar a MySQL, y los nombres quedan dañados para siempre.

   - `01-esquema.sql` crea la base `chaskis` (es la base nueva; no usa `defaultdb`).
   - `04-datos-demo.sql` ejecuta un procedimiento largo que genera miles de ventas: **puede tardar varios minutos**. No cierres la ventana.
   - Si prefieres Workbench: crea una conexión con **SSL: Require**, abre cada script y ejecútalo con el rayo, en el mismo orden. Para `04` el cliente de línea de comandos es más fiable.
5. **Verifica las tildes** y el resto (con el mismo `$conexion`):

```powershell
& $mysql @conexion chaskis -e "SELECT COUNT(*) AS viajes FROM viaje; SELECT COUNT(*) AS ventas FROM venta; SELECT correo, rol FROM usuario LIMIT 3; SHOW PROCEDURE STATUS WHERE Db='chaskis';"
```

   La cuenta con id 1 debe verse como `Carlos Díaz Ramírez`. Si ves `?` en vez de tildes: `DROP DATABASE chaskis;` en Aiven y repite el paso 4.

   Debe haber viajes, ventas y 3 procedimientos (`sp_siguiente_correlativo`, `sp_pasajes_vendidos`, `sp_generar_datos_demo`). Si `CREATE PROCEDURE` da error de permisos, avísame con el mensaje exacto.
6. Arma el valor de `DB_URL` (se usa en Render):

```
jdbc:mysql://HOST:PUERTO/chaskis?sslMode=REQUIRED
```

**La mañana de la exposición:** vuelve a ejecutar solo `04-datos-demo.sql` (con el mismo método) para que los viajes tengan fechas de ese día. Borra viajes, ventas y reservas.

## 3. Correo en Brevo

Render gratis bloquea SMTP, por eso en producción el correo sale por la API HTTP de Brevo.

1. Crea una cuenta en <https://www.brevo.com> (plan gratuito: 300 correos al día).
2. **Remitente verificado:** en el menú de la cuenta busca **Senders, domains & dedicated IPs → Senders → Add a sender**. Usa un Gmail real del grupo. Brevo envía un correo de verificación: confirma el enlace. Ese mismo correo será `BREVO_REMITENTE`. Si no coincide con uno verificado, Brevo rechaza los envíos.
3. **Clave de API:** **SMTP & API → API keys → Generate a new API key**. Ponle el nombre `chaskis-render`, copia la clave (solo se muestra una vez) y guárdala en el bloc de notas. Será `BREVO_CLAVE`.
4. Si la cuenta tiene activadas las **Authorised IPs** (seguridad), desactívalas: Render gratis cambia de IP.

## 4. Aplicación en Render

1. Entra a <https://render.com> e inicia sesión con GitHub.
2. **New + → Web Service → Build and deploy from a Git repository**, y elige el repositorio (autoriza a Render si lo pide).
3. Configura:

| Campo | Valor |
|---|---|
| Name | `chaskis-web` (la URL será `https://chaskis-web.onrender.com` si el nombre está libre; anota la URL real) |
| Language | **Docker** |
| Branch | `main` |
| Root Directory | `chaskis-web` |
| Dockerfile Path | `./Dockerfile` |
| Instance Type | **Free** |
| Health Check Path (en *Advanced*) | `/login` |

4. En **Environment Variables** crea estas variables (los valores secretos los escribes tú, solo ahí):

| Variable | Qué valor lleva | ¿Secreto? |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `produccion` | no |
| `DB_URL` | `jdbc:mysql://HOST:PUERTO/chaskis?sslMode=REQUIRED` (con los datos de Aiven) | no |
| `DB_USUARIO` | `avnadmin` (el usuario de Aiven) | no |
| `DB_CONTRASENA` | contraseña de Aiven | **sí** |
| `JWT_CLAVE` | primer texto aleatorio de 64 caracteres | **sí** |
| `RECORDAR_CLAVE` | segundo texto aleatorio (mantiene abiertas las sesiones «Recordarme» tras reiniciar) | **sí** |
| `APIPERU_TOKEN` | token del panel de apiperu.dev | **sí** |
| `BREVO_CLAVE` | clave de API de Brevo | **sí** |
| `BREVO_REMITENTE` | correo verificado en Brevo | no |
| `CORREO_CONTACTO` | correo real que recibirá el formulario de contacto | no |
| `URL_PUBLICA` | URL de Render, sin barra final: `https://chaskis-web.onrender.com` | no |
| `CORS_ORIGENES` | dominio de React en Cloudflare, sin barra final (se completa en el paso 6) | no |

   No hacen falta `PORT` (Render lo envía), `CORREO_USUARIO` ni `CORREO_CONTRASENA` (son solo para Gmail en local).
5. **Create Web Service**. La primera construcción tarda de 5 a 10 minutos. En **Logs** debe aparecer `The following 1 profile is active: "produccion"` y `Started LosChaskisAplicacion`.
6. Abre la URL: debe cargar la página de inicio con los viajes.

Si algo falla, copia las últimas líneas de **Logs** (sin claves) y pásamelas.

## 5. React en Cloudflare Pages

1. Entra a <https://dash.cloudflare.com> → **Workers & Pages → Create → Pages → Connect to Git** y elige el mismo repositorio.
2. Configura:

| Campo | Valor |
|---|---|
| Project name | `chaskis-analitica` (dominio `https://chaskis-analitica.pages.dev` si está libre; anota el real) |
| Production branch | `main` |
| Framework preset | `Vite` (o `None`) |
| Root directory | `chaskis-analitica` |
| Build command | `npm run build` |
| Build output directory | `dist` |

3. En **Environment variables** (de *Production*):

| Variable | Valor |
|---|---|
| `VITE_URL_API` | URL de Render, sin barra final: `https://chaskis-web.onrender.com` |
| `NODE_VERSION` | `22` |

   `VITE_URL_API` se incorpora **al construir**: si la cambias después, hay que volver a desplegar.
4. **Save and Deploy**. Al terminar, anota el dominio `*.pages.dev`.

## 6. Cerrar el círculo: CORS

1. En Render → `chaskis-web` → **Environment**, edita `CORS_ORIGENES` con el dominio exacto de Cloudflare, **sin barra final**: `https://chaskis-analitica.pages.dev`. (Con varios dominios, sepáralos con coma.)
2. Render vuelve a desplegar solo. Espera a que termine.
3. Abre el dominio de Cloudflare e inicia sesión con una cuenta ADMIN.

## 7. Verificación

Sigue la lista de `docs/lista-verificacion-produccion.md` y marca cada punto.
Para la colección de Thunder Client apuntando a producción, importa `docs/thunder-client/los-chaskis-api.json` y `los-chaskis-entorno.json`, elige el entorno **Produccion**, cambia `urlBase` por tu URL de Render y escribe la contraseña de demostración en `claveDemo`. La colección crea el bus `TST-001` y lo desactiva al terminar; para repetirla, cambia esa placa.

## Si Aiven apaga el servicio (después del 21/12/2026)

Los scripts de `base-datos/` recrean la base en cualquier MySQL 8: plan Developer de Aiven (5 USD al mes), Clever Cloud o Azure MySQL. Antes de elegir, prueba que `CREATE PROCEDURE` funcione. Solo cambian `DB_URL`, `DB_USUARIO` y `DB_CONTRASENA` en Render.
