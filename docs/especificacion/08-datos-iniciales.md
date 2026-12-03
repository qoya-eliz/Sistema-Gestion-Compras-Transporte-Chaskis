# Datos iniciales (semilla) — Los Chaskis

Complementa `07-modelo-datos.md`. Es una semilla **nueva**: no se reutiliza nada de la base anterior (`los_chaskis_db` de la versión 3.2).

## Archivos en `base-datos/`
| Archivo | Contenido | Cuándo se ejecuta |
|---|---|---|
| `01-esquema.sql` | `CREATE DATABASE chaskis` y `CREATE TABLE` de las 14 tablas con llaves, `UNIQUE`, `CHECK` e índices | Una vez, al crear la base |
| `02-procedimientos.sql` | `sp_siguiente_correlativo`, `sp_pasajes_vendidos` y `sp_generar_datos_demo` | Una vez |
| `03-catalogo.sql` | Datos fijos: usuarios, terminales, servicios, rutas, tarifas, buses, choferes, correlativos | Una vez |
| `04-datos-demo.sql` | Vacía viajes, ventas, boletos, comprobantes y reservas, y llama a `sp_generar_datos_demo(30, 14)` | Al crear la base **y otra vez el día de la exposición** |

- La base se crea con los scripts; Spring usa `spring.jpa.hibernate.ddl-auto=validate` (comprueba que las entidades coinciden con las tablas, no las crea ni las cambia).
- **Por qué los viajes y ventas se generan con fechas relativas a hoy:** con fechas fijas, el día de la exposición todos los viajes estarían en el pasado: el portal no mostraría salidas, el dashboard de «hoy» estaría en cero y el embarque no tendría a quién marcar. Ejecutar `04-datos-demo.sql` esa mañana deja todo al día.

## 1. Catálogo (fijo)

### Usuarios (contraseña de demostración común, guardada con hash BCrypt; el valor lo define el grupo y se escribe solo en el informe)
| Rol | Nombre | Correo |
|---|---|---|
| ADMIN | Carlos Díaz Ramírez | carlos.diaz@loschaskis.pe |
| ADMIN | Mariela Quispe Torres | mariela.quispe@loschaskis.pe |
| EMBARQUE | Rosa Huamán Flores | rosa.huaman@loschaskis.pe (suele elegir Lima) |
| EMBARQUE | Jorge Ccama Mamani | jorge.ccama@loschaskis.pe (suele elegir Cusco) |
| EMBARQUE | Lucía Paredes Salas | lucia.paredes@loschaskis.pe (suele elegir Arequipa) |
| CLIENTE | Angeles Abril Aguilar Vila | correo real del grupo (ya escrito en `03-catalogo.sql`) |
| CLIENTE | 10 clientes ficticios más | `nombre.apellido@correo-demo.pe` |

Uno de los clientes ficticios queda **inactivo** (para mostrar el filtro y que no puede iniciar sesión).

### Terminales (3)
Como en `03-vistas-portal.md`: LIM Gran Terminal Terrestre Plaza Norte · CUS Terminal Terrestre de Cusco · AQP Terminal Terrestre de Arequipa (dirección, horario 5:00–23:00, teléfono y foto `terminal-lima.jpg`, etc.).

### Servicios (3)
Económico 140° reclinable 2+2 × 11 = 44 · Ejecutivo 160° semicama 2+2 × 10 = 40 · VIP 180° cama 2+1 × 9 = 27, con lo que incluye cada uno y su foto.

### Rutas (6) y tarifas (18)
LIM-CUS y CUS-LIM (1,030 km) · LIM-AQP y AQP-LIM (1,010 km) · AQP-CUS y CUS-AQP (510 km), con los precios y duraciones de `03-vistas-portal.md`.

### Buses (24 = 8 por servicio)
- Por cada servicio: **7 en rotación diaria + 1 de reserva**. La reserva del Ejecutivo está en **MANTENIMIENTO** (alerta del dashboard).
- Cálculo: con el horario base, un servicio necesita 3 buses para Lima ↔ Cusco (ida y vuelta toma 3 días), 2 para Lima ↔ Arequipa y 2 para Arequipa ↔ Cusco = 7.
- Placas ficticias con formato ABC-123; marcas y modelos de buses interprovinciales de un piso; años 2019–2025.

### Choferes (46)
- **21 parejas fijas** (42 choferes), una por bus en rotación: la pareja viaja siempre con su bus.
- **4 de reserva**: uno con licencia que vence en 20 días (alerta ámbar), uno **inactivo**, dos disponibles para reprogramaciones.
- DNI ficticios de 8 dígitos, nombres peruanos ficticios, licencia A-IIIa o A-IIIc con vencimiento entre 1 y 4 años.

### Correlativos
`B001` y `F001` empiezan en 0; las claves `VENTA-AAAAMMDD` las crea el procedimiento al generar ventas.

## 2. Datos de demostración (`sp_generar_datos_demo(dias_atras, dias_adelante)`)

### Viajes: de hoy − 30 días a hoy + 14 días (18 por día ≈ 800)
| Momento | Estado | Embarque |
|---|---|---|
| Ya llegaron | FINALIZADO, con `salida_real` y quién registró la salida | ~95 % ABORDO, ~5 % AUSENTE, marcados por el supervisor del terminal de origen |
| Salieron y aún no llegan | EN_RUTA | Igual que arriba |
| Salen hoy más tarde | PROGRAMADO | PENDIENTE (para demostrar el embarque en vivo) |
| Futuros | PROGRAMADO | PENDIENTE |
| 2 viajes futuros | REPROGRAMADO, con salida original, motivo («Lluvias intensas en la vía», «Cierre temporal de carretera») y quién reprogramó | PENDIENTE |

Asignación sin choques: cada bus con su pareja de choferes hace su tramo y vuelve según la rotación; el procedimiento usa el mismo cálculo de llegada que el sistema (salida + duración de la tarifa).

### Ventas, boletos y comprobantes
- **Ocupación:** viajes pasados entre 40 % y 95 % (VIP y fines de semana más llenos); hoy 50–80 %; futuros bajan con la distancia (hoy + 14 casi vacío).
- **Compras de 1 a 4 pasajes**, asientos libres al azar; fecha de compra entre 1 y 10 días antes de la salida (nunca en el futuro).
- **Métodos de pago:** Yape ~40 %, Tarjeta ~35 %, Plin ~15 %, Transferencia ~10 %.
- **Comprobantes:** ~85 % boleta (DNI del comprador) y ~15 % factura (RUC ficticio que empieza con 20, razón social y dirección ficticias). Subtotal = total / 1.18; IGV = total − subtotal.
- **Compradores:** ~80 % sin cuenta; ~20 % de los clientes registrados. **Angeles Abril Aguilar Vila tiene 3 compras**: una pasada, una para hoy y una futura (para mostrar Mi cuenta y Mis reservas).
- Pasajeros con nombres armados de listas de nombres y apellidos peruanos y DNI ficticios. Estos DNI **no** pasan por apiperu.dev; solo se validan los datos ingresados desde la interfaz.
- Códigos y numeración con el mismo formato del sistema (`CHK` + AAAAMMDD + 4 dígitos, boleto `-07`, `B001-000125`), y los correlativos quedan en el último valor usado para que las compras nuevas continúen la numeración.

### Tablas que empiezan vacías
`token_usuario` y `reserva_temporal`.
