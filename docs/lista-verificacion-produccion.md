# Lista de verificación en producción

Marca cada punto después de probarlo en las direcciones publicadas. Para las cuentas, usa la contraseña de demostración (está en el informe).

- URL de la aplicación (Render): `________________________`
- URL de React (Cloudflare Pages): `________________________`

## 0. Arranque
- [ ] Render: los *Logs* muestran `profile ... "produccion"` y `Started LosChaskisAplicacion`.
- [ ] Render: no aparece el aviso «BREVO_CLAVE o BREVO_REMITENTE no están definidas».
- [ ] Render: no aparece el aviso «JWT_CLAVE no está definida».
- [ ] La página de inicio carga con viajes (la primera visita puede tardar ~1 min si Render estaba dormido).

## 1. Ingreso con los 3 roles
- [ ] ADMIN `carlos.diaz@loschaskis.pe` entra a `/admin` (dashboard con datos).
- [ ] EMBARQUE `rosa.huaman@loschaskis.pe` entra a `/embarque`.
- [ ] CLIENTE (correo real del grupo) entra a «Mi cuenta».
- [ ] Un cliente que abre `/admin` ve la página de acceso denegado.
- [ ] Una contraseña errada muestra el mensaje de error (sin revelar si el correo existe).

## 2. Compra completa
- [ ] Buscar Lima → Cusco en una fecha futura: aparecen salidas.
- [ ] Elegir 2 asientos, completar datos de pasajeros (un DNI real llena los nombres).
- [ ] Pagar (simulado) y llegar a la confirmación con el código de reserva.
- [ ] «Mis reservas» muestra la compra; el PDF de pasajes con QR se descarga.
- [ ] El comprobante (boleta o factura) se descarga.

## 3. Correo recibido
- [ ] Llegó el correo de confirmación de la compra con los PDF adjuntos (revisar también *Spam*).
- [ ] «Recuperar contraseña» envía el correo y el enlace abre en el dominio de Render (no en `localhost`).
- [ ] El formulario de contacto llega a `CORREO_CONTACTO`.
- [ ] Si algo no llega: Brevo → *Transactional → Logs* muestra el motivo.

## 4. Embarque
- [ ] Selector de terminal cambia las salidas del día.
- [ ] Abrir la ficha de una salida dentro de la ventana de 1 hora: marcar Abordó, Ausente y Deshacer.
- [ ] El lector acepta un código de boleto y muestra «✓ nombre · asiento N · Abordó».
- [ ] Registrar salida: los pendientes pasan a Ausente y la ficha queda «Cerrado».
- [ ] Las horas coinciden con la hora de Lima (no hay desfase de 5 horas).

## 5. PDF
- [ ] Manifiesto PDF de una salida (bus, dos choferes, pasajeros).
- [ ] Un reporte en PDF del panel de administración.

## 6. API con Thunder Client apuntando a producción
- [ ] Entorno **Produccion** con `urlBase` = URL de Render y `claveDemo` escrita.
- [ ] Las 30 peticiones de la colección dan el código esperado (200, 201, 400, 401, 403, 404, 409).
- [ ] La petición «Listar buses con supervisor → 403» confirma que el token de otro rol no entra.

## 7. React
- [ ] Abrir el dominio de Cloudflare: aparece la pantalla de Ingreso con el logo.
- [ ] Un supervisor ve «Tu cuenta no tiene acceso a este panel».
- [ ] ADMIN entra: indicadores, comparativo y 3 gráficos con datos.
- [ ] Gestión de flota: crear, editar y desactivar un bus; ver el error de placa repetida (409).
- [ ] Manifiesto: elegir un viaje y ver pasajeros y los dos choferes.
- [ ] La consola del navegador (F12) no muestra errores de CORS.
