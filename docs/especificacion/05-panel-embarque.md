# Especificación del panel de embarque — Los Chaskis (`/embarque/**`, rol EMBARQUE)

Título visible del rol: **Supervisor de embarque**. Cada viaje tiene **dos choferes** (principal y relevo).

## Principios
- Lo usa el supervisor en la plataforma del terminal: pantalla simple, botones grandes, pensada también para tablet.
- **El supervisor elige la terminal** en un selector de la barra superior (Lima · Plaza Norte, Cusco, Arequipa). Ve solo las salidas que parten de la terminal elegida. La última terminal elegida se recuerda en la sesión.
- No edita viajes, ventas ni pasajeros: solo marca el estado de cada pasajero y registra la salida del bus.
- **El marcado manual desde la tabla es la forma principal** (no siempre habrá QR que escanear, por ejemplo en la exposición). El lector de código es opcional.

## Diseño común
- **Barra superior** azul profundo: «Los Chaskis · Supervisor de embarque», selector **Terminal**, nombre del usuario y Cerrar sesión. Sin barra lateral.
- Pestañas: **Salidas del día** y **Ficha de salida**.

## D1 — Salidas del día (`GET /embarque?terminal=LIM`)
- Fecha arriba (hoy por defecto) con **Cambiar fecha**.
- Una fila por salida de la terminal elegida, ordenadas por hora: hora (grande), ruta y servicio, placa y **los dos choferes** («J. Quispe / R. Flores»), barra «25 de 40 abordaron», estado del embarque y enlace **Abrir ficha →**.
- Estados del embarque: **Por embarcar** (azul; abre 1 hora antes), **Embarcando** (verde), **Salió** (gris).
- Si fue reprogramado: aparece en su nueva hora con etiqueta «Reprogramado».

## D2 — Ficha de salida (`GET /embarque/salidas/{id}`)
1. **Encabezado:** ruta, hora, servicio, bus, **chofer principal y chofer de relevo**, llegada estimada y contadores: **Vendidos · Abordó · Ausente · Pendiente**.
2. **Plano de asientos** (solo lectura) con 4 colores:
   - **Abordó** — verde
   - **Ausente** — rojo
   - **Pendiente** — borde dorado (vendido, aún sin marcar)
   - **Libre** — gris (no vendido)
3. **Lector opcional:** campo «Escanea o escribe el código del boleto» + **Marcar** → marca **Abordó**. Mensajes: «✓ Ana Pérez · asiento 7 · Abordó», «Ya figura como Abordó», «Ese código no es de esta salida», «Escribe o escanea un código primero», «El embarque ya se cerró». Funciona con pistola lectora USB (escribe como teclado) o a mano; cámara con `html5-qrcode` es opcional.
4. **Filtros rápidos** del manifiesto: Todos · Pendientes · Abordó · Ausentes.
5. **Manifiesto (tabla):** Asiento · **Código de boleto** (`CHK202601240003-07`) · Pasajero · Documento · Estado · **Marcado por** («Rosa Huamán · 16:52») · Marcar. Pendientes primero.
   - Pendiente → botones **Abordó** y **Ausente**.
   - Abordó o Ausente → botón **↺ Deshacer** (vuelve a Pendiente), por si se marcó por error.
   - Después de registrar la salida: «Cerrado», sin botones.
6. **Botones:**
   - **Manifiesto PDF** (OpenPDF): pasajeros con código, asiento, documento, estado y quién lo marcó, más datos del bus, **los dos choferes** y hora real de salida.
   - **Registrar salida del bus:** confirmación «Quedan 4 pasajeros en Pendiente. Al registrar la salida se marcarán como Ausente. ¿Registrar la salida?» → **Sí, registrar** / **Cancelar**. Al confirmar: pendientes → Ausente (marcados por el sistema), viaje → **En ruta**, embarque cerrado, se guarda la hora de salida real y quién la registró.
- El viaje pasa a **Finalizado** solo (tarea `@Scheduled`) al pasar su hora de llegada.

## Estados del boleto (tabla `boleto`)
Campos: `estado_embarque`, `marcado_por` (usuario), `marcado_en` (fecha y hora).

| Estado | Cuándo |
|---|---|
| **Pendiente** | Al comprarse el pasaje (valor inicial). |
| **Abordó** | El supervisor lo marca (botón, lector o QR). Se guarda quién y cuándo. |
| **Ausente** | El supervisor lo marca, o automáticamente al registrar la salida si seguía Pendiente. Sin devolución. |

«Libre» no es estado de boleto: es un asiento sin vender (solo se muestra en el plano).
En el portal (A7b y Mi cuenta) el cliente ve el mismo estado por pasajero, sin el nombre del supervisor.

## Registro de quién hizo cada cambio
- Boleto: `marcado_por` y `marcado_en` (visible en manifiesto y PDF).
- Viaje: `reprogramado_por` y `reprogramado_en` (detalle del viaje del admin) y `salida_registrada_por` / `salida_real`.

## Reglas
- Solo se marca con el embarque abierto (desde 1 hora antes) y antes de registrar la salida.
- «Deshacer» solo antes de registrar la salida.
- El QR del pasaje contiene el código del boleto.
