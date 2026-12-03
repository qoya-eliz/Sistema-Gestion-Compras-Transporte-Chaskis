# Especificación de vistas del portal y del acceso — Los Chaskis

Marca y paleta: `01-marca.md`. Panel de administración: `04-panel-admin.md`. Panel de embarque: `05-panel-embarque.md`. Tablas: `07-modelo-datos.md`.

## Decisiones generales
- **Roles:** ADMIN y EMBARQUE (personal; título visible del segundo: Supervisor de embarque) y CLIENTE (cuentas del portal). No hay más roles.
- **El cliente puede comprar sin cuenta.** En el paso de datos de pasajeros (A4), después de elegir asientos, puede iniciar sesión o crear una cuenta; al volver sigue en el mismo paso, con la compra intacta (Spring Security conserva los atributos de sesión al iniciar sesión).
- **Un solo `/login`** para todos; después de entrar redirige según el rol: ADMIN → `/admin`, EMBARQUE → `/embarque`, CLIENTE → página de la que venía o `/mi-cuenta`.
- **Solo ida.** No hay ida y vuelta.
- **La cantidad de pasajeros no se pide al buscar:** es igual al número de asientos que el cliente elige en A3. Sin límite fijo; el único tope son los asientos disponibles del bus.
- **3 terminales y 3 tipos de servicio.** 6 rutas posibles entre los 3 terminales (3 tramos en ambos sentidos).
- **La compra en curso vive en la sesión** (objeto `CompraEnCurso`: viaje, asientos, datos de pasajeros, contacto) desde A3 hasta A5.
- **Pasos de la compra:** 1 Viaje → 2 Asientos → 3 Pasajeros → 4 Pago → 5 Confirmación. Pasajeros y pago van en **páginas separadas**.
- **Reserva temporal de 9 minutos:** al pasar de A3 a A4 los asientos quedan apartados 9 minutos; el mismo reloj sigue en A5.
- **Pago simulado lo más realista posible:** se elige el método y se paga, sin ingresar datos de tarjeta ni números de Yape/Plin; genera venta, boletos, comprobante y correo.
- **Sin código promocional.**
- **API externa con token (apiperu.dev):** consulta de **DNI** (pasajeros, registro de clientes, choferes) y de **RUC** (factura).
- **Identidad con DNI:** cuando se ingresa un DNI, los nombres y apellidos se traen de RENIEC (vía apiperu.dev) y **quedan bloqueados** (no se editan). Solo se escriben a mano con carné de extranjería, pasaporte, o si la consulta falla.
- **Casos ideales, sin anulaciones ni devoluciones.** Ni el cliente ni el ADMIN pueden anular una venta; no existe estado «Anulada» ni «Cancelado». Se informa en los términos y en el detalle de la compra: «Los pasajes no tienen devolución».
- **Si hay un problema (clima, inundaciones), el viaje se reprograma**, nunca se cancela: el pasaje y el asiento siguen valiendo para la nueva hora (ver sección «Reprogramación de viajes»).
- **Estados de embarque de cada pasajero:** Pendiente → Abordó, o Ausente (ver `05-panel-embarque.md`).

## Terminales (empresa ficticia con counter propio en terminales reales)
| Ciudad | Código | Nombre | Dirección | Atención | Teléfono (ficticio) |
|---|---|---|---|---|---|
| Lima | LIM | Gran Terminal Terrestre Plaza Norte — Counter Los Chaskis | Av. Túpac Amaru 6985, Independencia | Lun–Dom, 5:00–23:00 | (01) 615 4444 |
| Cusco | CUS | Terminal Terrestre de Cusco — Counter Los Chaskis | Vía de Evitamiento 429, Santiago | Lun–Dom, 5:00–23:00 | (084) 24 5566 |
| Arequipa | AQP | Terminal Terrestre de Arequipa — Counter Los Chaskis | Av. Andrés Avelino Cáceres s/n, Jacobo Hunter | Lun–Dom, 5:00–23:00 | (054) 43 7788 |

## Tipos de servicio
| Servicio | Asiento | Distribución | Capacidad | Incluye | Paradas |
|---|---|---|---|---|---|
| Económico | Reclinable 140° | 2 + 2, 11 filas | 44 | Baño, aire acondicionado, cargador USB | Con paradas intermedias |
| Ejecutivo | Semicama 160° | 2 + 2, 10 filas | 40 | Lo anterior + pantalla individual y refrigerio | Pocas paradas |
| VIP | Cama 180° | 2 + 1, 9 filas | 27 | Lo anterior + cena, desayuno y manta | Directo |

Cada servicio usa un tipo de bus de **un solo piso** con asientos iguales, así todos los asientos de un viaje cuestan lo mismo. Los asientos se numeran del 1 en adelante.

## Tarifas y duraciones por tramo (iguales en ambos sentidos)
| Tramo | Económico | Ejecutivo | VIP |
|---|---|---|---|
| Lima ↔ Cusco | S/ 90 · 23 h | S/ 130 · 22 h | S/ 180 · 21 h |
| Lima ↔ Arequipa | S/ 70 · 17 h | S/ 110 · 16 h | S/ 150 · 15 h 30 |
| Arequipa ↔ Cusco | S/ 60 · 10 h 30 | S/ 80 · 10 h | S/ 110 · 9 h 30 |

Precio «desde» en la página de inicio: Económico S/ 60, Ejecutivo S/ 80, VIP S/ 110.
La duración varía por servicio (el VIP es directo), así el orden «Más rápido» tiene sentido.

## Salidas diarias (datos de prueba; una por servicio y sentido = 18 viajes por día)
| Ruta | Económico | Ejecutivo | VIP |
|---|---|---|---|
| Lima → Cusco | 12:00 | 14:30 | 17:00 |
| Cusco → Lima | 11:00 | 13:30 | 16:00 |
| Lima → Arequipa | 13:00 | 16:00 | 19:00 |
| Arequipa → Lima | 12:00 | 15:00 | 18:00 |
| Arequipa → Cusco | 08:00 | 20:00 | 21:30 |
| Cusco → Arequipa | 07:30 | 20:00 | 21:30 |

---

## A1 — Inicio del portal (`/`)

### Barra de navegación (fija arriba)
- Logo a la izquierda (enlace a `/`).
- Enlaces a secciones de la misma página con desplazamiento suave y marca de la sección activa (Bootstrap scrollspy, `scroll-behavior: smooth`, `scroll-margin-top`):
  - Inicio → `#inicio`
  - Servicios → `#servicios`
  - Terminales → `#terminales`
  - Contacto → `#contacto`
- **Mis reservas:** sin sesión → `/mis-reservas` (consulta por código y documento); con sesión de CLIENTE → `/mi-cuenta` (su lista de compras).
- A la derecha, según la sesión (`sec:authorize`):
  - Sin sesión: botón **Ingresar** → `/login`.
  - CLIENTE: menú desplegable **Hola, Elsa** con: Mis reservas, Mis datos, Cambiar contraseña, Cerrar sesión.
  - ADMIN o EMBARQUE: botón **Ir al panel**.
- En móvil se colapsa en menú hamburguesa.
- La misma barra se usa en todas las páginas del portal; desde otras páginas los enlaces apuntan a `/#servicios`, etc.

### Secciones
1. **Portada (`#inicio`)**: imagen andina con bus, título «Viaja más lejos, con Los Chaskis», lema. Buscador: Desde, Hasta (selects con los 3 terminales), Fecha de ida, botón Buscar → `GET /viajes?origen=&destino=&fecha=`. Validaciones: origen ≠ destino, fecha ≥ hoy.
2. **Franja de valores**: Seguridad, Confianza, Puntualidad, Comodidad, Conexión, con iconos dorados.
3. **Servicios (`#servicios`)**: 3 tarjetas (Económico, Ejecutivo, VIP) con foto, asiento, lo que incluye y «desde S/ XX». Datos desde BD con `th:each`.
4. **Terminales (`#terminales`)**: 3 tarjetas con foto, ciudad, dirección, horario y teléfono. Datos desde BD con `th:each`.
5. **Contacto (`#contacto`)**, dos columnas:
   - Izquierda: teléfono, correo (ventas@loschaskis.pe), WhatsApp, horario.
   - Derecha: formulario (nombre, correo, asunto, mensaje) con validaciones → `POST /contacto` → **envía un correo a ventas@loschaskis.pe** (con el correo del cliente como dirección de respuesta) y un correo de «Recibimos tu mensaje» al cliente; **no se guarda en BD** ni hay vista en el panel. Vuelve a `/#contacto` con mensaje de éxito.
6. **Footer** (azul profundo, logo dorado), 4 columnas: marca y redes; enlaces (las mismas anclas + Preguntas frecuentes); soporte (términos y condiciones, política de privacidad, libro de reclamaciones); contacto. Línea final «© 2026 Los Chaskis».

### Datos que usa
- Tablas: `terminal`, `servicio`, `tarifa` (ruta + servicio + precio + duración).

---

## A2 — Resultados de búsqueda (`GET /viajes`)

Parámetros: `origen`, `destino`, `fecha`, y opcionales `servicio` (varios), `horario` (varios), `orden`.
Los filtros y el orden se envían por GET al mismo controlador (filtrado en servidor, patrón del docente); la URL se puede compartir.

### Estructura
1. **Barra de navegación** del portal.
2. **Indicador de pasos de la compra** (colores de la marca): 1 Viaje → 2 Asientos → 3 Pasajeros → 4 Pago → 5 Confirmación. Paso actual en dorado. Se reutiliza como fragmento en A2–A6.
3. **Encabezado** con imagen andina: «Lima → Cusco · Sáb 24 ene 2026» y botón **Modificar búsqueda** (vuelve a `/#inicio` con los datos cargados).
4. **Barra de orden** (azul profundo con la opción activa en dorado), 3 opciones:
   - **Horario de salida** (por defecto, ascendente)
   - **Mejor precio**
   - **Más rápido**
5. **Columna de filtros** (izquierda; en móvil, botón «Filtros» que abre un panel lateral):
   - **Servicio:** Económico (140°), Ejecutivo (160°), VIP (180°) — casillas.
   - **Hora de salida:** Antes de las 6:00, 6:00–12:00, 12:00–18:00, Después de las 18:00 — casillas con icono (amanecer, sol, tarde, luna).
   - Botón **Limpiar filtros**.
   - No hay filtro de precio ni de punto de embarque.
6. **Tarjetas de viaje** (una por salida):
   - Etiqueta del servicio (Económico / Ejecutivo / VIP).
   - Foto pequeña del bus.
   - Salida: hora y código del terminal (LIM). Llegada: hora y código (CUS) con **«+1 día»** si llega al día siguiente.
   - Duración aproximada.
   - Icono y ángulo del asiento.
   - Iconos de lo que incluye (USB, pantalla, comida, manta).
   - **Asientos disponibles** («12 asientos disponibles»; en rojo si quedan 5 o menos).
   - Precio por pasajero.
   - Si el viaje fue reprogramado: etiqueta pequeña **Reprogramado** (se muestra en su nueva fecha y hora).
   - Botón **Seleccionar** → A3 (`/viajes/{id}/asientos`). Si no queda ningún asiento: etiqueta **Agotado** y botón deshabilitado.
7. **Sin resultados:** ilustración `sin-resultados.png`, mensaje «No hay salidas para esa fecha» y enlaces a la fecha anterior y siguiente.
8. **Footer** del portal.

### Ejemplo correcto de tarjeta
Lima → Cusco, VIP: Salida 17:00 LIM · Llegada 14:00 CUS +1 día · 21 h · Cama 180° · 8 asientos disponibles · S/ 180 por pasajero.

---

## A3 — Selección de asientos (`GET /viajes/{id}/asientos`)

### Estructura
1. **Barra de navegación** e **indicador de pasos** (paso 2 activo).
2. **Encabezado:** «Selecciona tus asientos» + resumen del viaje en una línea: «Lima → Cusco · Sáb 24 ene · 17:00 · VIP». Enlace **← Volver a resultados** (conserva la búsqueda).
3. **Leyenda:** Disponible (blanco perla con borde), Seleccionado (dorado), Ocupado (gris plata, deshabilitado). Los asientos apartados por otro cliente (reserva temporal vigente) se ven como Ocupado.
4. **Plano del bus** (columna izquierda, vista desde arriba, frente hacia arriba):
   - Arriba: icono de volante «Conductor» y «Puerta delantera».
   - Asientos numerados 1…N; pasillo al centro.
   - Económico y Ejecutivo: 2 + 2. VIP: 2 + 1 (asiento individual a la derecha).
   - Al pasar el mouse: «Asiento 7 · Ventana» o «Pasillo».
   - Clic en un disponible lo agrega; otro clic lo quita. Sin límite de cantidad (solo los asientos libres).
   - Abajo: «Baño» al fondo del bus.
5. **Panel «Tus asientos»** (columna derecha; en móvil va debajo del plano). **Crece a medida que se eligen asientos:**
   - **Vacío (0 asientos):** icono de asiento y texto «Elige tus asientos en el plano». Botón Continuar deshabilitado.
   - **Con asientos:** encabezado «Tus asientos · 3» y una fila por asiento, en el orden en que se eligieron: cuadro dorado con el número · «Pasajero 1» · Ventana/Pasillo · precio · ✕ para quitarlo. Al quitar uno, los siguientes se renumeran.
   - **Con muchos asientos:** la lista tiene altura máxima de unas 5 filas y desde ahí se desplaza dentro del panel, para que el resumen y el botón Continuar sigan visibles.
   - **Resumen del viaje:** ruta, salida (fecha y hora), servicio y ángulo, «N × precio» y **Total**, que se actualiza con cada clic.
   - Botón **Continuar** (activo desde 1 asiento) → `POST /viajes/{id}/asientos` → aparta los asientos 9 minutos y guarda en la sesión → A4.
6. **Footer.**

### Reglas
- El plano se dibuja en el servidor con `th:each` sobre los asientos del viaje y su estado (disponible / ocupado). JavaScript solo marca y desmarca y actualiza filas, contador y total.
- El servidor valida que llegue al menos 1 asiento y que todos pertenezcan al viaje.
- Al continuar, el servidor comprueba que los asientos sigan libres y los aparta; si alguno ya no está libre, regresa a A3 con el mensaje «El asiento 7 acaba de ser tomado, elige otro».

---

## Reserva temporal de asientos (9 minutos)

- Se crea al pasar de A3 a A4: tabla `reserva_temporal` (viaje, asiento, token de sesión, `expira_en` = ahora + 9 min). Restricción única (viaje, asiento) para que dos clientes no aparten el mismo asiento.
- Mientras está vigente, el asiento aparece **Ocupado** para los demás clientes.
- El reloj se muestra en A4 y **sigue corriendo en A5** (es la misma reserva). Se calcula desde `expira_en` del servidor, así no se reinicia al recargar ni al ir a iniciar sesión.
- Si vuelve a A3 para cambiar asientos, la reserva se libera y se crea otra al continuar (reloj nuevo).
- **Al vencer:** la página muestra un aviso «Tu tiempo terminó. Los asientos se liberaron» y botón **Elegir asientos otra vez** → A3. En el servidor, cualquier petición con la reserva vencida redirige a A3, y una tarea `@Scheduled` cada minuto borra las reservas vencidas.
- Al pagar, la reserva se convierte en venta (los asientos pasan a vendidos) y se borra. Bloqueo `@Lock` en esa transacción contra la doble venta.

---

## A4 — Datos de pasajeros (`GET /compra/pasajeros`)

### Estructura
1. **Barra de navegación** e **indicador de pasos** (paso 3 activo).
2. **Encabezado:** «Datos de los pasajeros · Completa un formulario por cada asiento» y, a la derecha, el **temporizador** «⏱ 08:59» (dorado; pasa a rojo en el último minuto).
3. **Aviso de cuenta** (solo si no hay sesión): «¿Tienes cuenta? **Inicia sesión** para completar tus datos más rápido · **Crear cuenta**». Al volver del login o registro, regresa a esta vista con los asientos y el reloj intactos.
4. **Un bloque por asiento**, en el orden de A3. Encabezado del bloque: «Pasajero 1 · Asiento 7 · Ventana».
   - **Tipo de documento:** DNI, Carné de extranjería o Pasaporte (DNI por defecto).
   - **Número de documento.** Con DNI, al completar los 8 dígitos se consulta apiperu.dev y se llenan **Nombres y apellidos** solos, con indicador «Consultando…» y luego «✓ Datos de RENIEC».
   - **Nombres y apellidos.** Con DNI encontrado quedan **bloqueados**; con carné de extranjería, pasaporte o si la consulta falla, se escriben a mano.
   - Si hay sesión de CLIENTE: casilla «Soy este pasajero» en el bloque 1 para copiar sus datos.
5. **Datos de contacto** (una sola vez, del comprador): Correo electrónico, Confirmar correo y Celular. Ahí llega el boleto. Con sesión de CLIENTE vienen llenos.
6. **Columna derecha: Resumen de compra** (solo lectura): ruta, salida, servicio, lista de asientos y **Total**.
7. **Botones:** **← Volver** (a A3; libera la reserva) y **Continuar al pago** → `POST /compra/pasajeros` → guarda en la sesión → A5.
8. **Footer.**

### Validaciones (servidor, con Bean Validation)
- DNI: 8 dígitos. Carné de extranjería: 9 dígitos. Pasaporte: 6 a 12 letras o números.
- Nombres y apellidos: obligatorio.
- Correo con formato válido e igual a la confirmación; celular de 9 dígitos que empiece en 9.
- No se repite el mismo documento en dos asientos de la misma compra.

---

## A5 — Pago (`GET /compra/pago`)

### Estructura
1. **Barra de navegación** e **indicador de pasos** (paso 4 activo).
2. **Encabezado:** «Método de pago» y el **mismo temporizador** de A4.
3. **Tipo de comprobante:**
   - **Boleta de venta** (por defecto): DNI y nombre del comprador; se puede elegir uno de los pasajeros de la lista o escribir otro DNI (consulta a apiperu.dev).
   - **Factura:** RUC de 11 dígitos → consulta a apiperu.dev y llena **razón social** y **dirección fiscal** (editables si la consulta falla).
4. **Método de pago** (radios con logo; sin ingresar datos):
   - Tarjeta de crédito o débito (Visa, Mastercard, American Express)
   - Yape
   - Plin
   - Transferencia bancaria
5. **Casilla:** «Acepto la política de privacidad y los términos y condiciones, y confirmo que los pasajeros cuentan con su documento de identidad». Enlaces abren los textos en una ventana modal. Los términos indican que **los pasajes no tienen devolución** y que, por clima u otra causa de fuerza mayor, **la salida puede reprogramarse**.
6. **Botones:** **← Volver** (a A4, conserva los datos) y **Pagar S/ 260.00** (dorado; deshabilitado hasta elegir método y marcar la casilla).
7. **Columna derecha: Resumen de compra:** ruta, salida, servicio, pasajeros con su asiento, «N × precio», **Total**.
8. **Footer.**

### Al pagar (simulado, realista)
1. Pantalla breve «Procesando tu pago…» (unos segundos) con el logo del método elegido.
2. En una transacción (`@Transactional` + `@Lock`): verifica la reserva vigente → crea la **venta** (código `CHK` + fecha + correlativo, método, total, usuario si hay sesión de CLIENTE) → crea un **boleto por pasajero** (asiento, documento, nombre, precio copiado de la tarifa, estado de embarque PENDIENTE) → borra la reserva temporal → genera el **comprobante** (boleta B001-000123 o factura F001-000045, con subtotal, IGV 18 % y total).
3. Envía el **correo** con el boleto y el comprobante.
4. Redirige a **A6 Confirmación** (`/compra/confirmacion/{codigo}`).
- No se guardan datos de tarjeta ni números de Yape/Plin; solo el método elegido.

### API externa (criterio «API externa con token» de la rúbrica)
- Endpoints propios: `GET /consulta-dni/{numero}` y `GET /consulta-ruc/{numero}`; el servidor llama a apiperu.dev con `RestTemplate` y cabecera `Authorization: Bearer <token>`.
- El token se lee de una variable de entorno; nunca llega al navegador.
- Respuestas guardadas en un `Map` en memoria (caché).
- Quedan fuera de `/api/**`, así no los afecta el filtro JWT.

---

## A6 — Confirmación (`GET /compra/confirmacion/{codigo}`)

### Estructura
1. **Barra de navegación** e **indicador de pasos** (paso 5 activo, todos los anteriores marcados como hechos).
2. **Encabezado centrado:** check verde, «¡Compra confirmada!» y «Tu pago con Yape se registró. Ya tienes tus pasajes.» (nombra el método elegido).
3. **Columna izquierda — lo que la persona debe hacer ahora:**
   - **Código de reserva** grande con botón **copiar** y texto «Guárdalo. Con este código y tu DNI puedes ver tu compra en “Mis reservas”». Con sesión de CLIENTE: «También la encuentras en Mi cuenta».
   - **Correo enviado:** «Enviamos tus pasajes y tu boleta a eli•••••@gmail.com» (correo enmascarado: 3 primeras letras + puntos + dominio). Debajo: «¿No llegó? Revisa spam o **reenviar correo**» (máximo una vez por minuto).
   - **Botones, en orden de importancia:**
     1. **Descargar pasajes (PDF con QR)** — principal, dorado. Nota: «Uno por pasajero. Muéstralo al embarcar.»
     2. **Descargar boleta B001-000123** (o factura F001-…) — secundario.
     3. **Ver mi compra** → `/mis-reservas/{codigo}` (o en Mi cuenta si hay sesión) y **Volver al inicio** — enlaces pequeños.
   - Sin sesión: aviso discreto «Crea una cuenta con eli•••••@gmail.com para ver todas tus compras en un solo lugar» con botón **Crear cuenta** (el correo viene llenado).
4. **Columna derecha — Tu viaje:** ruta, salida y llegada (fecha y hora), terminal de embarque con dirección, servicio y ángulo, lista de pasajeros (nombre, documento enmascarado, asiento) y **Total pagado**.
5. **Antes de viajar** (3 pasos numerados):
   1. Llega al terminal 45 minutos antes de la salida.
   2. Lleva el documento original de cada pasajero (el mismo del pasaje).
   3. Muestra el QR del pasaje, impreso o en el celular.
6. **Footer.**
- Si se recarga la página, se muestra igual (se lee de la venta guardada, no de la sesión). Solo la puede ver quien hizo la compra (misma sesión o CLIENTE dueño); otros van a Mis reservas.

### PDF de pasajes (OpenPDF + ZXing)
- Un archivo con **una página por pasajero**: logo, código de reserva, código de boleto, nombre y documento, ruta, fecha y hora de salida, terminal y dirección, servicio, número de asiento, precio y **QR**.
- El QR contiene el código del boleto (por ejemplo `CHK202601240001-07`); lo lee el supervisor de embarque.
- El PDF se genera en el momento de descargarlo, con la fecha y hora vigentes del viaje (si se reprogramó, sale la nueva).

### PDF del comprobante
- Boleta o factura con serie y número, datos de Los Chaskis (RUC ficticio), datos del cliente (DNI o RUC y razón social), detalle por pasaje, subtotal, IGV 18 % y total.

### Correo (`JavaMailSender` en local; API de Brevo en Render)
- **Asunto:** «Tus pasajes Los Chaskis · CHK202601240001 · Lima → Cusco, 24 ene».
- **Cuerpo (HTML con la marca):** saludo, código de reserva, resumen del viaje (ruta, salida, terminal con dirección, servicio), pasajeros con asiento, total pagado, los 3 pasos de «Antes de viajar» y botón **Ver mi compra**.
- **Adjuntos:** PDF de pasajes y PDF del comprobante.

---

## A7 — Mis reservas (consulta sin cuenta) y detalle de la compra

### A7a — Consulta (`GET /mis-reservas`)
1. **Barra de navegación** del portal (enlace «Mis reservas» activo).
2. **Encabezado:** «Mis reservas» y «Consulta tu compra con el código de reserva y el documento de uno de los pasajeros».
3. **Formulario** (tarjeta centrada):
   - **Código de reserva** (ej. CHK202601240001; se acepta en minúsculas y sin espacios).
   - **Tipo de documento** y **Número de documento** de cualquiera de los pasajeros de esa compra.
   - Botón **Buscar mi compra** (dorado).
   - Ayuda debajo: «¿Dónde está mi código? En el correo de confirmación y en tu pasaje PDF».
4. **Con sesión de CLIENTE:** aviso arriba «Ves todas tus compras en **Mi cuenta**», con enlace; el formulario sigue disponible.
5. **Footer.**

Reglas:
- Si no coincide: ilustración `sin-resultados.png` y «No encontramos una compra con esos datos. Revisa el código y el documento.» (mensaje único, no dice cuál dato falló).
- Máximo 5 intentos fallidos cada 10 minutos por sesión.
- Al acertar, el código queda marcado como «verificado» en la sesión y redirige al detalle. Escribir la URL del detalle sin verificar lleva de vuelta a la consulta.

### A7b — Detalle de la compra (`GET /mis-reservas/{codigo}`)
La misma vista sirve para la consulta sin cuenta, para «Ver mi compra» de A6 y para el detalle desde Mi cuenta.

1. **Barra de navegación** y enlace **← Volver** (a la consulta o a Mi cuenta).
2. **Encabezado:** «Compra CHK202601240001» con **estado** (calculado, no guardado):
   - **Confirmada** (verde): viaje por realizar.
   - **Reprogramado** (ámbar): la salida cambió; se muestra la nueva fecha y hora, la original tachada y el motivo.
   - **Viajó** (gris): la fecha de salida ya pasó.
   - Fecha de compra y método de pago en texto pequeño.
3. **Tu viaje:** ruta, salida y llegada (fecha y hora vigentes), terminal de embarque con dirección, servicio y ángulo.
4. **Pasajeros** (tabla): nombre, documento enmascarado, asiento, código de boleto y **estado de embarque** (Pendiente / Abordó / Ausente).
5. **Pago:** comprobante (boleta o factura con número), N × precio, IGV incluido y **Total pagado**.
6. **Acciones:**
   - **Descargar pasajes (PDF con QR)** — principal (solo si el viaje no ha salido).
   - **Descargar boleta / factura** — secundario (siempre).
   - **Reenviar correo** — enlace, al correo de la compra (enmascarado).
7. **Antes de viajar** (los 3 pasos de A6), solo si el viaje no ha salido.
8. **Nota:** «Los pasajes no tienen devolución. Si tienes dudas, llama al (01) 615 4444 o acércate al counter de tu terminal».
9. **Footer.**

---

## A8 — Mi cuenta (`/mi-cuenta/**`) — solo CLIENTE

### Estructura común
1. **Barra de navegación** del portal (con el menú **Hola, Elsa**).
2. **Encabezado** con imagen andina: icono de usuario, «Mi cuenta» y «Hola, Elsa. Gestiona tus reservas y tus datos».
3. **Menú lateral** (en móvil, pestañas arriba):
   - **Mis reservas** (`/mi-cuenta`)
   - **Mis datos** (`/mi-cuenta/datos`)
   - **Cambiar contraseña** (`/mi-cuenta/contrasena`)
   - **Cerrar sesión**
   - Debajo, enlace pequeño «¿Necesitas ayuda? Preguntas frecuentes · Contacto».
4. **Footer.**

### Mis reservas (`GET /mi-cuenta`)
- Dos pestañas: **Próximos viajes** (por defecto; de la salida más cercana a la más lejana) y **Viajes realizados** (del más reciente al más antiguo, 10 por página).
- **Tarjeta por compra:** foto del bus, ruta, fecha y hora de salida, código de reserva, cantidad de pasajeros y asientos («2 pasajeros · asientos 7 y 8»), total, etiqueta de estado (Confirmada verde, Reprogramado ámbar, Viajó gris).
- Botones de la tarjeta: **Descargar pasajes** (solo próximos) y **Ver detalle →** (abre A7b).
- **Vacío:** «Todavía no tienes viajes» y botón **Buscar pasajes** (→ `/#inicio`).
- Muestra las compras hechas con la cuenta y las hechas antes sin cuenta con el mismo correo (se vinculan al registrarse).

### Mis datos (`GET /mi-cuenta/datos`)
- **Solo lectura:** tipo y número de documento, nombres y apellidos (vienen de RENIEC si es DNI) y correo (es el usuario de inicio de sesión), con nota «Para cambiar estos datos, comunícate con nosotros».
- **Editable:** celular (y nombres y apellidos solo si el documento es carné de extranjería o pasaporte).
- Botón **Guardar cambios** → mensaje «Tus datos se actualizaron».
- Estos datos son los que se cargan solos en A4.

### Cambiar contraseña (`GET /mi-cuenta/contrasena`)
- Campos: **Contraseña actual**, **Nueva contraseña**, **Confirmar contraseña** (requisitos con ✓, como en B5).
- Si la actual no coincide: «Tu contraseña actual no es correcta».
- Al guardar: se guarda con BCrypt, la sesión sigue abierta, mensaje «Tu contraseña se cambió» y correo corto de aviso «Tu contraseña de Los Chaskis se cambió. Si no fuiste tú, recupérala aquí».

### Cerrar sesión
- `POST /logout` (con CSRF) → `/login?logout` con «Cerraste sesión». Igual para los tres roles.

---

## A9 — Páginas de error

Archivos en `templates/error/` (Spring Boot los usa solos según el código). Diseño con la barra del portal, ilustración `ilustracion-error.png` y botones claros. Nunca se muestra el error técnico (`server.error.include-stacktrace=never`); el detalle va al log.

| Página | Título | Texto | Botones |
|---|---|---|---|
| **404** | Esta página no existe | La dirección puede estar mal escrita o la página ya no está. | Volver al inicio · Buscar pasajes |
| **403** (B4, `/acceso-denegado`) | No tienes acceso a esta sección | Tu cuenta no tiene permiso para ver esta página. | Ir a mi panel o Ir al inicio (según el rol) · Cerrar sesión e ingresar con otra cuenta |
| **500** | Algo salió mal de nuestro lado | Intenta de nuevo en unos minutos. Si sigue pasando, escríbenos. | Volver al inicio · Contacto |

- El 403 se configura en `SeguridadConfig` con `accessDeniedPage("/acceso-denegado")`; ejemplo: un CLIENTE que escribe `/admin`.

---

## A10 — Páginas informativas (enlaces del footer y de las casillas de términos)

Páginas simples de texto con la barra del portal y el footer; el mismo texto se reutiliza en las ventanas modales de A5 y B5 (fragmento Thymeleaf).

- **Términos y condiciones (`/terminos`):** compra en línea, pasajes sin devolución, reprogramación por fuerza mayor, presentarse 45 minutos antes, documento original obligatorio, pasajero que no se presenta queda como ausente, equipaje (20 kg en bodega y 5 kg de mano, valores ficticios).
- **Política de privacidad (`/privacidad`):** qué datos se piden (documento, nombre, correo, celular), para qué (emitir pasajes y comprobantes, avisos del viaje), que los nombres se validan con RENIEC, que no se guardan datos de tarjeta y cómo pedir cambios.
- **Preguntas frecuentes (`/preguntas-frecuentes`):** acordeón Bootstrap con 6 preguntas: ¿cómo encuentro mi compra?, ¿qué documento llevo?, ¿cuánto equipaje puedo llevar?, ¿qué pasa si reprograman mi viaje?, ¿puedo pedir devolución?, ¿cómo recupero mi contraseña?
- **Libro de reclamaciones (`/libro-reclamaciones`):** página informativa (sin formulario) con teléfono, correo y dirección de los counters.

---

## B1 — Iniciar sesión (`GET /login`)

Una sola vista de inicio de sesión para CLIENTE, ADMIN y EMBARQUE (`formLogin` de Spring Security, usuarios en BD con BCrypt).

### Estructura
1. **Sin la barra completa del portal:** solo el logo (enlace a `/`).
2. **Dos columnas** (en móvil, solo el formulario con el logo arriba):
   - **Izquierda:** foto `login-fondo.jpg` con capa azul profundo, logo dorado y lema.
   - **Derecha (blanco):** el formulario.
3. **Título:** «Inicia sesión».
4. **Campos:** Correo electrónico y Contraseña (con ojo para mostrar u ocultar).
5. **Fila:** casilla «Recordarme» (remember-me de Spring Security) y enlace **¿Olvidaste tu contraseña?** → B2.
6. **Botón Iniciar sesión** (dorado).
7. **¿No tienes cuenta? Crear cuenta** → B5.

### Mensajes
- Error: «Correo o contraseña incorrectos» (no dice cuál de los dos falló).
- Cuenta desactivada: «Tu cuenta está desactivada. Comunícate con nosotros».
- Al cerrar sesión: «Cerraste sesión».
- Al restablecer contraseña: «Tu contraseña se cambió. Inicia sesión con la nueva».
- Al intentar entrar a una página protegida: «Inicia sesión para continuar».

### Después de entrar
- CLIENTE: vuelve a la página de la que venía (A4 con la compra y el reloj intactos) o a `/mi-cuenta`. En A4 se llenan solos los datos de contacto.
- ADMIN → `/admin`. EMBARQUE → `/embarque`.
- Las cuentas de ADMIN y EMBARQUE **no se registran desde el portal**: las crea el ADMIN en **Usuarios y roles** y reciben un correo de activación (token de tipo ACTIVACION, 48 h) para crear su contraseña con la misma vista de B3.

---

## B2 y B3 — Recuperar contraseña (patrón S13–S14 del docente: correo + token UUID)

Sirve para los tres roles. Mismo diseño de dos columnas que B1.

### Por qué no se «envía la contraseña»
La contraseña se guarda cifrada con BCrypt (un solo sentido): no se puede leer ni recuperar. Por eso el sistema permite **crear una nueva**, después de comprobar que la persona es dueña del correo.

### B2 — Pedir el enlace (`GET /recuperar`)
- Título «¿Olvidaste tu contraseña?», texto «Escribe tu correo y te enviaremos un enlace para crear una nueva».
- Campo **Correo electrónico**, botón **Enviar enlace**, enlace «← Volver a iniciar sesión».
- `POST /recuperar`: si el correo existe, genera `UUID.randomUUID()` y lo guarda en la tabla `token_usuario` (tipo RECUPERACION, `expira_en` = ahora + 30 min, `usado` = falso); envía el correo con el enlace `/restablecer?token=…`.
- **Respuesta siempre igual**, exista o no el correo: «Si el correo está registrado, te enviamos un enlace. Revisa tu bandeja y spam.»

### Correo de recuperación
- Asunto: «Restablece tu contraseña de Los Chaskis».
- Cuerpo: saludo, botón **Crear nueva contraseña**, aviso «El enlace vence en 30 minutos y sirve una sola vez» y «Si no lo pediste, ignora este correo; tu contraseña no cambia».

### B3 — Nueva contraseña (`GET /restablecer?token=…`)
- El servidor valida el token: existe, no venció y no se usó.
  - **Válido:** formulario con **Nueva contraseña** y **Confirmar contraseña** (requisitos con ✓: 8 caracteres, una letra, un número) y botón **Guardar contraseña**.
  - **No válido:** «El enlace venció o ya se usó» y botón **Pedir otro enlace** → B2.
- `POST /restablecer`: vuelve a validar el token → guarda la contraseña con BCrypt → marca el token como usado → redirige a `/login` con «Tu contraseña se cambió. Inicia sesión con la nueva».

---

## B5 — Crear cuenta (`GET /registro`) — solo clientes

Mismo diseño de dos columnas que B1.

### Campos
1. **Tipo de documento** (DNI por defecto; también Carné de extranjería y Pasaporte) y **número**.
2. **Con DNI:** al completar los 8 dígitos se consulta apiperu.dev y se muestran **Nombres** y **Apellidos** traídos de RENIEC, **bloqueados**, con «✓ Datos de RENIEC». Si el DNI no existe: «No encontramos ese DNI, revísalo».
   **Con carné de extranjería o pasaporte:** nombres y apellidos se escriben a mano.
3. **Correo electrónico** (será su usuario) y **Celular.**
4. **Contraseña** y **Confirmar contraseña.** Debajo, requisitos que se marcan con ✓: mínimo 8 caracteres, al menos una letra y al menos un número.
5. **Casilla:** «Acepto los términos y condiciones y la política de privacidad».
6. **Botón Crear cuenta** (dorado).
7. **¿Ya tienes cuenta? Inicia sesión** → B1.

### Reglas
- Validaciones con Bean Validation; mismas reglas de documento y celular que A4.
- El servidor vuelve a consultar el DNI al guardar (no confía en lo que llega del navegador).
- Correo y documento únicos: «Ya existe una cuenta con este correo. ¿Quieres iniciar sesión?».
- La contraseña se guarda con BCrypt; el rol asignado es siempre CLIENTE.
- Al crearla, **inicia sesión automáticamente** y vuelve a donde estaba (A4 con la compra intacta) o a `/mi-cuenta`. Mensaje: «¡Bienvenida, Elsa! Tu cuenta está lista».
- Si viene desde A6, el correo llega lleno y las compras hechas con ese correo se vinculan a la nueva cuenta.

---

## Reprogramación de viajes (acción del ADMIN en Viajes)

Caso de uso: por clima, inundaciones u otra causa, la salida no puede hacerse a la hora prevista. **No se cancela ni se devuelve dinero: se reprograma.**

### Estados de un viaje
**Programado → Reprogramado (si ocurre) → En ruta → Finalizado.** No existe «Cancelado».

### Formulario «Reprogramar salida» (desde el detalle del viaje)
- **Nueva fecha y hora de salida** (la llegada se recalcula sola con la duración del servicio).
- **Motivo** (obligatorio), por ejemplo «Lluvias intensas en la vía Nazca–Abancay».
- **Bus**, **chofer principal** y **chofer de relevo**, ya cargados con los actuales; se pueden cambiar. El bus solo puede cambiarse por otro **del mismo servicio**, para que los números de asiento sigan valiendo.
- Botón **Guardar reprogramación**.

### Reglas
- Solo se reprograma un viaje que **no ha salido**; la nueva hora debe ser posterior a la actual.
- **Los demás viajes no se mueven nunca.** Varios buses pueden salir del mismo terminal a la misma hora.
- **Única validación de choque:** entre la nueva salida y la nueva llegada, el **bus** y **ninguno de los dos choferes** (como principal o como relevo) pueden tener otro viaje asignado. Si chocan, no se guarda y se muestra, por ejemplo: «El bus ABC-123 tiene otro viaje del 25 ene 12:00 al 26 ene 09:00. Elige otra hora o asigna otro bus» (igual para cada chofer).
- Si una inundación afecta toda una ruta, el ADMIN reprograma **uno por uno** los viajes afectados; no hay cambios en cadena.
- Se puede reprogramar más de una vez; siempre se conserva la **primera** salida original.

### Al guardar
- Cambia la salida y la llegada del viaje; estado **Reprogramado**.
- Guarda `salida_original` (solo la primera vez), `motivo_reprogramacion`, `reprogramado_por` y `reprogramado_en` en la tabla `viaje`.
- **No toca los pasajes:** cada pasajero conserva su boleto, su asiento y su QR.
- **Envía un correo** a cada comprador del viaje: «Tu viaje Lima → Cusco fue reprogramado. Nueva salida: domingo 25 ene, 08:00. Motivo: lluvias intensas. Tu pasaje y tu asiento siguen siendo válidos.» con botón **Ver mi compra**.

### Dónde se refleja
- **A2 Resultados:** el viaje aparece en su nueva fecha y hora, con etiqueta «Reprogramado».
- **A7b Detalle / A8 Mi cuenta:** estado ámbar «Reprogramado», nueva hora y la original tachada, con el motivo.
- **Panel de embarque:** el viaje aparece en su nuevo día y hora.
- **PDF de pasajes:** al descargarlo, sale con la salida vigente.
