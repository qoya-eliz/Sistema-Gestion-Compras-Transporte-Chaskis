# Decisiones sobre dudas de la especificación — Los Chaskis

Resuelven contradicciones y datos faltantes de los documentos 00 a 11. **Si otro documento dice algo distinto, vale este.**

## Generales y Fase 1
| N.° | Tema | Decisión |
|---|---|---|
| — | Reglas de trabajo | Solo vale el `CLAUDE.md` de la raíz de este proyecto. Commits sin menciones a herramientas de IA. |
| 2 | Lecturas de la Fase 1 | Además de 07, 08 y 09 se usan 01, 02 y 03. |
| 3 | Cuentas de prueba | La contraseña común no se escribe en el repositorio, solo su hash BCrypt en `03-catalogo.sql`. El correo real del grupo va en ese mismo script. |
| 4 | Nombres y apellidos | Son dos campos separados en todas las pantallas (incluida A4). |
| 5 | Categoría de licencia | Se guarda `A_IIIA` / `A_IIIC` y se muestra «A-IIIa» / «A-IIIc». |
| 6 | Datos de demostración | `04-datos-demo.sql` también reinicia la tabla `correlativo`. |
| 7 | Comprobación de cantidades | Cifras exactas solo en catálogo y viajes. En ventas se revisan rangos y coherencia. |
| 8 | Zona horaria | `America/Lima` en la aplicación y `-05:00` en los scripts y en la conexión. |
| 9 | Prueba del estilo | Página temporal `/prueba`, que se borra en la Fase 5. |

## Cambios en los datos iniciales
| Tema | Decisión |
|---|---|
| Cliente de prueba | La cuenta de cliente con el correo real del grupo es **Angeles Abril Aguilar Vila** y reemplaza a «Ana Pérez García». Tiene las 3 compras de demostración. El nombre «Ana Pérez» o «Elsa» en los ejemplos de pantallas y respuestas (03, 05, 06) es solo ilustrativo. |
| Licencia por vencer | `04-datos-demo.sql` deja la licencia del chofer de reserva (DNI 41100043) venciendo 20 días después de cada ejecución. |

## Fases siguientes
| N.° | Tema | Decisión |
|---|---|---|
| 10 | Viaje sin salida registrada | Al cumplirse la llegada pasa a Finalizado y los pasajeros pendientes quedan como Ausente. |
| 11 | Cierre de venta | Se vende hasta la hora de salida. Un viaje «salió» si pasó esa hora o si tiene `salida_real`. |
| 12 | Rutas nuevas | Se mantienen los formularios; al crear una ruta se crean sus 3 tarifas. |
| 13 | Documento en la boleta | Se permite DNI, carné de extranjería o pasaporte. |
| 14 | Correo de contacto | El formulario de contacto envía a la variable `CORREO_CONTACTO`. |
| 15 | Correos a datos ficticios | No se envían correos a `@correo-demo.pe` ni a compradores ficticios. |
| 16 | WhatsApp y redes | Datos ficticios: WhatsApp 987 654 321 y redes con enlace `#`. |
| 17 | Compras anteriores al registro | **No** se vinculan por correo. Al registrarse solo se vincula la compra de la misma sesión (cuando la cuenta se crea desde A6). |
| 18 | Rutas del panel | `/admin/{modulo}` y `/admin/{modulo}/listar` muestran el listado. |
| 19 | Ubicación de clases | Los DTO de reportes van en `dto/` y la configuración CORS en `SeguridadConfig`. |
| 20 | Saludo neutro | Los textos dicen «¡Te damos la bienvenida…!» (sin género). |
| 21 | Lector de boletos | La cámara QR **no** está implementada: el lector del panel de embarque funciona por teclado (se escribe o se pega el código). |
| 22 | API de viajes | Se agrega `GET /api/viajes/listar?fecha=` para elegir el viaje del manifiesto. |
| 23 | DTO en la API | La API reutiliza los mismos DTO de los reportes del panel, sin crear otros. |
| 24 | Detalle de ruta | Se agrega la pantalla `/admin/rutas/ver/{id}` con la ficha y las tarifas de la ruta. |
| 25 | Servicios | Los servicios solo se editan: no se crean ni se eliminan. |
| 26 | Enlaces de los correos | Los correos de compra y reprogramación enlazan a `/mis-reservas/{codigo}`. «Reenviar correo» de Ventas envía el mismo correo de la compra, con los PDF de pasajes y comprobante. |
| 27 | Clases adicionales | Sobre la estructura de `00-guia-construccion.md` se añadieron: `VentaServicio` (consulta y reenvío de ventas), `FiltroCuentaActiva` (cierra la sesión de cuentas desactivadas y registra el acceso por «Recordarme»), `UsuarioSesion` (datos del usuario en sesión) y `ViajePortalControlador` (resultados de búsqueda y elección de asientos del portal). |
