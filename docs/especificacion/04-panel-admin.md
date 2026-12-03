# Especificación del panel de administración — Los Chaskis (`/admin/**`, rol ADMIN)

Complementa `03-vistas-portal.md` (portal y acceso), `05-panel-embarque.md` y `07-modelo-datos.md`.

## Decisiones
- **Roles del personal: solo ADMIN y EMBARQUE** (título visible: Supervisor de embarque). CLIENTE existe para las cuentas del portal.
- Varias personas pueden tener el rol ADMIN; todas ven el mismo panel.
- **Menú (8 opciones + Configuración):** Dashboard, Viajes, Buses, Choferes, Rutas y tarifas, Ventas, Reportes, Usuarios y roles; abajo, Configuración (terminales y servicios).
- **No existen:** Mensajes de contacto (el formulario de contacto envía un correo y no se guarda), Pasajeros (la búsqueda por documento va dentro de Ventas) y Reclamos (el libro de reclamaciones es una página informativa).
- **Eliminación:** lógica en general; física solo para viajes sin pasajes vendidos.
- **El supervisor de embarque elige la terminal en su propio panel**; el ADMIN no asigna terminal al crear la cuenta.
- **Exportación a PDF en todo el sistema.**
- **El ADMIN no edita datos de clientes:** solo los ve y los activa o desactiva.
- **El embarque abre 1 hora antes** de la salida.
- **Cada viaje lleva dos choferes** (principal y de relevo), ambos obligatorios.
- **Se registra quién hizo los cambios delicados:** quién reprogramó cada viaje, quién marcó a cada pasajero en embarque y quién registró la salida.
- Programación de viajes en lote: sí. Venta presencial: no. Primer ADMIN: por script SQL.

## Diseño común
- **Barra lateral** azul profundo (#0D1B2A), logo dorado y texto «Administración». Opción activa con fondo dorado (#D4AF37) y texto azul. En móvil se colapsa.
- **Barra superior** blanca: título de la sección; a la derecha, nombre del usuario, etiqueta «Administrador», **Ver portal** y **Cerrar sesión**.
- Contenido sobre blanco perla; tablas con filtros arriba, a la derecha el botón **Exportar PDF** (secundario) y el botón de acción principal dorado; paginación de 10 filas y estados como etiquetas de color.
- CRUD con el patrón del docente: `/listar`, `/new`, `/save`, `/edit/{id}`, `/borra/{id}`, `@Validated`.

## Menú lateral
| Grupo | Opción | Ruta |
|---|---|---|
| — | Dashboard | `/admin` |
| Operación | Viajes | `/admin/viajes` |
| Operación | Buses | `/admin/buses` |
| Operación | Choferes | `/admin/choferes` |
| Operación | Rutas y tarifas | `/admin/rutas` |
| Comercial | Ventas | `/admin/ventas` |
| Comercial | Reportes | `/admin/reportes` |
| Seguridad | Usuarios y roles | `/admin/usuarios` |
| (abajo) | Configuración: Terminales · Servicios | `/admin/configuracion` |

## Exportación a PDF (OpenPDF)

### Qué se exporta
| Pantalla | Botón | Contenido del PDF |
|---|---|---|
| **Ventas** | Exportar PDF | Ventas del filtro aplicado (fechas, ruta, método, comprobante): código, fecha, comprador, viaje, pasajeros, método, comprobante, total; al final, **cantidad de ventas, total vendido, subtotal sin IGV e IGV**. |
| Ventas → detalle | Comprobante PDF | La boleta o factura de esa venta (la misma que recibe el cliente). |
| **Reportes** | Exportar PDF | Rango de fechas, indicadores principales y **una tabla por cada reporte**. |
| Viajes | Exportar PDF | Viajes del filtro: salida, ruta, servicio, bus, choferes, ocupación, estado. |
| Viajes → detalle | Ficha del viaje PDF | Datos del viaje (bus, chofer principal y de relevo), reprogramaciones con quién las hizo, y lista de pasajeros con código de boleto, asiento y estado de embarque. |
| Buses | Exportar PDF | Flota: placa, servicio, marca y modelo, año, asientos, estado. |
| Choferes | Exportar PDF | Nombre, DNI, licencia, vencimiento, estado. |
| Rutas y tarifas | Exportar PDF | Tarifario: cada ruta con precio y duración por servicio. |
| Usuarios y roles | Exportar PDF | Personal (nombre, correo, rol, estado) o clientes, según la pestaña. |
| Configuración | Exportar PDF | Terminales o servicios, según la pestaña. |
| **Embarque** (supervisor) | Manifiesto PDF | Pasajeros de la salida con código de boleto, asiento, documento, estado, quién lo marcó, y datos del bus y de los dos choferes. |

El Dashboard no se exporta.

### Formato común de todos los PDF
- Encabezado: logo de Los Chaskis, título del documento, fecha y hora de generación y **quién lo generó**.
- Línea con los **filtros aplicados** («Del 01/01/2026 al 31/01/2026 · Ruta: Lima → Cusco»).
- Tabla con encabezado azul profundo y filas alternadas.
- Totales al final cuando aplica.
- Pie: «Los Chaskis S.A.C. · Documento generado por el sistema» y «Página 1 de 3».

### Implementación
- Una sola clase reutilizable `util/GeneradorPdf` con un método que recibe título, filtros, columnas y filas; cada controlador la usa.
- Rutas tipo `GET /admin/ventas/pdf?desde=…&hasta=…&ruta=…` que devuelven `application/pdf`, con los mismos filtros del listado.
- El PDF se abre en una pestaña nueva y se puede descargar.

## Tipos de eliminación

| Entidad | Tipo | Cómo funciona |
|---|---|---|
| Bus | **Lógica** | Campo `activo`; botón «Desactivar» / «Reactivar». Inactivo no aparece al programar viajes. |
| Chofer | **Lógica** | Igual que bus. |
| Ruta | **Lógica** | Inactiva no aparece en el buscador del portal ni al programar viajes. |
| Terminal | **Lógica** | Inactivo no aparece en el portal ni en el selector del supervisor de embarque. |
| Servicio | **Lógica** | Inactivo no aparece en el portal ni al programar viajes. |
| Usuario (personal o cliente) | **Lógica** | Inactivo no puede iniciar sesión. Nadie se desactiva a sí mismo. |
| Viaje | **Física, con condición** | Solo si está Programado y **no tiene pasajes vendidos ni reservas temporales vigentes**; con pasajes, el botón no aparece (solo Reprogramar). |
| Tarifa | No se elimina | Siempre existen las 18 combinaciones (6 rutas × 3 servicios); solo se editan. |
| Venta, boleto, comprobante | No se elimina | Registro contable; tampoco se edita ni se anula. |

Por qué: un bus o chofer que ya viajó está referenciado por viajes, y esos viajes por ventas y boletos. Borrarlo físicamente rompería las llaves foráneas y se perdería el historial de reportes.

Implementación:
- Columna `activo BOOLEAN NOT NULL DEFAULT TRUE` en bus, chofer, ruta, terminal, servicio y usuario.
- Se conserva la ruta del docente `/borra/{id}`, pero el servicio hace `activo = false` (método `desactivar(id)`); se agrega `/activa/{id}` para reactivar.
- Repositorios con `findByActivoTrue()` para los combos y el portal; las tablas del admin muestran todos, con filtro Activos / Inactivos / Todos (por defecto Activos).
- Antes de desactivar, aviso si tiene viajes futuros (como bus, chofer principal o chofer de relevo): «Este chofer tiene 3 viajes programados. Reasígnalos antes de desactivarlo.» (no se desactiva hasta reasignar).
- Viaje: `deleteById` real solo cuando cumple la condición; confirmación con ventana modal «¿Eliminar el viaje del 24/01 17:00? Esta acción no se puede deshacer».
- La eliminación lógica se confirma también con modal: «¿Desactivar el bus ABC-123? Podrás reactivarlo después».

## C1 Dashboard
Datos de **hoy y la semana, sin filtros** (el análisis con rango de fechas va en Reportes). Todas las terminales.
- **4 indicadores:**
  1. **Ingresos de hoy** (S/) con variación frente a ayer (▲/▼ %).
  2. **Pasajes vendidos hoy** y en cuántas compras.
  3. **Salidas de hoy** con desglose: por salir · en ruta · finalizadas.
  4. **Ocupación de hoy** (% de asientos vendidos sobre ofrecidos en las salidas del día).
- **3 gráficos Chart.js** (datos que arma el controlador y pasa con `th:inline="javascript"`, patrón S07):
  1. **Ingresos de los últimos 7 días** — líneas, color dorado.
  2. **Medios de pago del mes** — dona (Yape, Tarjeta, Plin, Transferencia).
  3. **Ocupación por servicio de la semana** — barras horizontales (Económico, Ejecutivo, VIP).
- **Próximas salidas:** las 5 siguientes de todas las terminales (hora, ruta, servicio, barra de ocupación «31/44»).
- **Alertas:** licencia de chofer que vence en menos de 30 días, bus en mantenimiento, viaje reprogramado hoy, salida sin asientos libres.
- Consultas: `SELECT new` con DTO para indicadores y gráficos; las preparaciones van en `DashboardServicio` (no en el controlador).

## C2 Viajes
- Filtros: fecha, ruta, servicio, estado. Botones **Exportar PDF** y **+ Programar viaje**.
- Tabla: salida, ruta, servicio, bus, choferes («J. Quispe / R. Flores»), ocupación (19/27), estado, acciones (Ver · Editar · Reprogramar · Eliminar si aplica).
- Formulario: ruta, servicio, bus (solo del mismo servicio, operativo y activo), **chofer principal** y **chofer de relevo** (activos, con licencia vigente a la fecha del viaje y distintos entre sí), fecha y hora de salida. La llegada sale de la duración de la tarifa; el precio se toma de la tarifa al vender.
- **Programación en lote:** casilla «Repetir cada día desde ___ hasta ___»; crea un viaje por día y valida cada uno; los días con choque se informan y no se crean.
- **Validación de choques:** entre la salida y la llegada, el bus no puede tener otro viaje, y **ninguno de los dos choferes** puede estar en otro viaje (ni como principal ni como relevo). Mensaje: «El chofer R. Flores ya está asignado (como relevo) al viaje LIM → CUS del 24/01 17:00».
- Detalle: plano de asientos con ocupación, bus y los dos choferes, lista de pasajeros con código de boleto y estado de embarque (Pendiente / Abordó / Ausente), salida original, motivo y **quién reprogramó** si aplica; botón **Ficha del viaje PDF**.
- **Editar** y **Eliminar** solo sin pasajes vendidos; con pasajes, solo **Reprogramar** (ver «Reprogramación de viajes» en `03-vistas-portal.md`).
- El ADMIN **no** cambia el estado a En ruta ni a Finalizado: En ruta lo registra el supervisor de embarque; Finalizado es automático al pasar la hora de llegada.

## C3 Buses
- Filtros: servicio, estado (Operativo / Mantenimiento), Activos/Inactivos. Botones **Exportar PDF** y **+ Nuevo bus**.
- Tabla: placa, servicio, marca y modelo, año, asientos, estado, acciones (Editar · Desactivar/Reactivar).
- La capacidad no se escribe: sale del servicio (44, 40 o 27).
- **Mantenimiento** = temporal (vuelve a Operativo); **Inactivo** = dado de baja. En ambos casos no aparece al programar viajes.
- Es la tabla del **CRUD REST** de la API (ver `06-api-react.md`).

## C4 Choferes
- Filtros: estado, licencia por vencer, Activos/Inactivos. Botones **Exportar PDF** y **+ Nuevo chofer**.
- Tabla: nombre, DNI, categoría de licencia, vencimiento, celular, próximo viaje, estado, acciones.
- Con DNI, el nombre se llena con apiperu.dev (bloqueado).
- **Categoría de licencia:** lista desplegable con solo **A-IIIa** (vehículos de pasajeros de más de 8 asientos) y **A-IIIc** (la categoría profesional más alta).
- Alerta ámbar si la licencia vence en menos de 30 días; con licencia vencida no se asigna a viajes.

## C5 Rutas y tarifas
- Tabla de rutas: código (LIM-CUS), origen, destino, distancia, precios por servicio en una celda («S/ 90 · 130 · 180»), estado, acciones (Editar · Desactivar). Botones **Exportar PDF** (tarifario) y **+ Nueva ruta**.
- Ficha de la ruta (crear/editar): origen y destino (terminales activos, distintos), distancia, y debajo una mini tabla con los 3 servicios: **precio** y **duración** de cada uno.
- Un precio nuevo solo afecta ventas futuras (cada boleto guarda su precio).
- La duración calcula la llegada de cada viaje.
- Distancias: Lima–Cusco 1,030 km; Lima–Arequipa 1,010 km; Arequipa–Cusco 510 km.

## C6 Ventas (solo consulta)
- Filtros: rango de fechas, ruta, método de pago, tipo de comprobante y **documento del pasajero**. Botón **Exportar PDF**.
- Tabla: código, fecha, comprador, viaje, pasajeros, método, comprobante, total, acciones (Ver · Comprobante PDF · Reenviar correo).
- Debajo: total de ventas y monto según el filtro.
- Detalle: pasajeros con asiento, código de boleto y estado de embarque, comprobante, método y correo.
- **Sin venta presencial:** todas las ventas se hacen en el portal.

## C7 Reportes
- Filtro: rango de fechas. Botón **Exportar PDF**.
- Ventas por día (líneas, `th:inline="javascript"`).
- Ingresos por ruta (barras, `SELECT new`).
- Medios de pago (dona, `SELECT new`).
- Ocupación por servicio (barras, consulta nativa con proyección).
- Rutas más vendidas (ranking en tabla, `SELECT new`).
- Pasajes vendidos por fecha (procedimiento `sp_pasajes_vendidos` con `@Procedure`).
- Debajo de cada gráfico, su tabla de datos (es lo que va al PDF).

## C8 Usuarios y roles
- Pestañas **Personal** y **Clientes**. Botones **Exportar PDF** y **+ Nuevo usuario** (solo personal).
- Tabla: nombre, correo, rol (Administrador / Supervisor de embarque), último acceso, estado, acciones (Editar · Desactivar/Reactivar).
- Al crear personal, le llega un correo para crear su contraseña (token UUID de tipo ACTIVACION, válido 48 h).
- **Clientes: solo ver y activar o desactivar; el ADMIN no edita sus datos.**
- Nadie puede desactivar su propia cuenta.
- **Primer ADMIN:** se crea con el script SQL inicial; desde ahí crea al resto del personal.

## C9 Configuración (abajo del menú)
- Pestaña **Terminales:** código, nombre, ciudad, dirección, horario, teléfono, foto, estado. Es lo que muestra la sección Terminales del portal y el selector del supervisor de embarque.
- Pestaña **Servicios:** nombre, tipo y ángulo del asiento, filas, asientos a la izquierda y a la derecha, capacidad (calculada), lo que incluye, foto, estado. Filas y asientos no cambian si ya hay buses de ese servicio.
- Botón **Exportar PDF** según la pestaña.
