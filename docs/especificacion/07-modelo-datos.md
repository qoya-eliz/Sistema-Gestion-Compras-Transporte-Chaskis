# Modelo de datos — Los Chaskis (MySQL 8)

Nombres en español, minúsculas y guion bajo. Motor InnoDB, `utf8mb4`. Esquema `chaskis`.
Convenciones: `id BIGINT AUTO_INCREMENT` como PK; los estados se guardan como texto (`VARCHAR`) y en Java se mapean con `@Enumerated(EnumType.STRING)`; dinero en `DECIMAL(10,2)`; fechas y horas en `DATETIME` (hora de Lima).

## Resumen (14 tablas + 2 procedimientos del sistema)
| # | Tabla | Para qué existe | Filas esperadas |
|---|---|---|---|
| 1 | `usuario` | Cuentas de los 3 roles (login, Spring Security) | decenas / cientos |
| 2 | `token_usuario` | Enlaces de un solo uso por correo: recuperar contraseña y activar cuenta del personal | pocos |
| 3 | `terminal` | Los 3 counters (portal, rutas, selector de embarque) | 3 |
| 4 | `servicio` | Económico, Ejecutivo, VIP: asiento, plano y lo que incluye | 3 |
| 5 | `ruta` | Los 6 tramos origen → destino | 6 |
| 6 | `tarifa` | Precio y duración por ruta + servicio | 18 |
| 7 | `bus` | Flota (CRUD de la API REST) | 24 |
| 8 | `chofer` | Conductores y su licencia | 46 |
| 9 | `viaje` | Cada salida programada | 18 por día |
| 10 | `reserva_temporal` | Asientos apartados 9 minutos durante la compra | pocos, se borran |
| 11 | `venta` | Cada compra pagada (cabecera) | muchas |
| 12 | `boleto` | Cada pasaje: un pasajero en un asiento de un viaje | muchas |
| 13 | `comprobante` | Boleta o factura de cada venta | una por venta |
| 14 | `correlativo` | Contadores para códigos de venta y series de comprobantes | pocos |
| P1 | `sp_siguiente_correlativo` | Genera el siguiente número de forma segura (patrón S11) | — |
| P2 | `sp_pasajes_vendidos` | Reporte de pasajes vendidos por fecha (patrón S11) | — |

---

## 1. `usuario`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| tipo_documento | VARCHAR(20) | no | DNI, CARNE_EXTRANJERIA, PASAPORTE |
| numero_documento | VARCHAR(12) | no | |
| nombres | VARCHAR(80) | no | De RENIEC si es DNI |
| apellidos | VARCHAR(80) | no | De RENIEC si es DNI |
| correo | VARCHAR(120) | no | Es el usuario de inicio de sesión |
| celular | VARCHAR(9) | sí | Obligatorio para clientes |
| contrasena | VARCHAR(60) | sí | Hash BCrypt. **Nula** mientras el personal no activa su cuenta |
| rol | VARCHAR(10) | no | ADMIN, EMBARQUE, CLIENTE |
| activo | BOOLEAN | no | Eliminación lógica |
| creado_en | DATETIME | no | |
| ultimo_acceso | DATETIME | sí | Se muestra en Usuarios y roles |

Restricciones: `UNIQUE(correo)`, `UNIQUE(tipo_documento, numero_documento)`.

## 2. `token_usuario`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| usuario_id | BIGINT | no | FK → usuario |
| token | CHAR(36) | no | `UUID.randomUUID()` |
| tipo | VARCHAR(15) | no | RECUPERACION (30 min) o ACTIVACION (48 h, personal nuevo) |
| expira_en | DATETIME | no | |
| usado | BOOLEAN | no | |
| creado_en | DATETIME | no | |

Restricciones: `UNIQUE(token)`.

## 3. `terminal`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| codigo | VARCHAR(3) | no | LIM, CUS, AQP |
| nombre | VARCHAR(100) | no | «Gran Terminal Terrestre Plaza Norte» |
| ciudad | VARCHAR(50) | no | |
| direccion | VARCHAR(150) | no | |
| horario | VARCHAR(60) | no | «Lun–Dom, 5:00–23:00» |
| telefono | VARCHAR(20) | no | |
| foto | VARCHAR(120) | sí | Nombre del archivo en `/img/` |
| activo | BOOLEAN | no | |

Restricciones: `UNIQUE(codigo)`.

## 4. `servicio`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| nombre | VARCHAR(20) | no | ECONOMICO, EJECUTIVO, VIP (se muestra «Económico», etc.) |
| angulo_asiento | INT | no | 140, 160, 180 |
| tipo_asiento | VARCHAR(30) | no | «Reclinable», «Semicama», «Cama» |
| filas | INT | no | 11, 10, 9 |
| asientos_izquierda | INT | no | 2 |
| asientos_derecha | INT | no | 2 o 1 |
| capacidad | INT | no | filas × (izquierda + derecha); se calcula al guardar |
| incluye | VARCHAR(255) | no | «Baño, aire acondicionado, cargador USB» |
| descripcion | VARCHAR(255) | sí | «Directo, sin paradas» |
| foto | VARCHAR(120) | sí | |
| activo | BOOLEAN | no | |

Restricciones: `UNIQUE(nombre)`.

## 5. `ruta`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| codigo | VARCHAR(7) | no | LIM-CUS |
| terminal_origen_id | BIGINT | no | FK → terminal |
| terminal_destino_id | BIGINT | no | FK → terminal |
| distancia_km | INT | no | |
| activo | BOOLEAN | no | |

Restricciones: `UNIQUE(codigo)`, `UNIQUE(terminal_origen_id, terminal_destino_id)`, `CHECK(terminal_origen_id <> terminal_destino_id)`.

## 6. `tarifa`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| ruta_id | BIGINT | no | FK → ruta |
| servicio_id | BIGINT | no | FK → servicio |
| precio | DECIMAL(10,2) | no | > 0 |
| duracion_minutos | INT | no | 1380 = 23 h |
| actualizado_en | DATETIME | no | |

Restricciones: `UNIQUE(ruta_id, servicio_id)`.

## 7. `bus`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| placa | VARCHAR(7) | no | Formato ABC-123 |
| servicio_id | BIGINT | no | FK → servicio (define plano y capacidad) |
| marca | VARCHAR(40) | no | |
| modelo | VARCHAR(40) | no | |
| anio | INT | no | 2010 a año actual + 1 |
| estado | VARCHAR(15) | no | OPERATIVO, MANTENIMIENTO |
| activo | BOOLEAN | no | |

Restricciones: `UNIQUE(placa)`.

## 8. `chofer`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| dni | VARCHAR(8) | no | Nombres desde RENIEC |
| nombres | VARCHAR(80) | no | |
| apellidos | VARCHAR(80) | no | |
| licencia_categoria | VARCHAR(6) | no | A-IIIa, A-IIIc |
| licencia_vence | DATE | no | |
| celular | VARCHAR(9) | no | |
| activo | BOOLEAN | no | |

Restricciones: `UNIQUE(dni)`.

## 9. `viaje`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| ruta_id | BIGINT | no | FK → ruta |
| servicio_id | BIGINT | no | FK → servicio |
| bus_id | BIGINT | no | FK → bus (del mismo servicio) |
| chofer_principal_id | BIGINT | no | FK → chofer |
| chofer_relevo_id | BIGINT | no | FK → chofer (se turna con el principal) |
| salida | DATETIME | no | Vigente (cambia al reprogramar) |
| llegada | DATETIME | no | salida + duración de la tarifa; sirve para validar choques |
| estado | VARCHAR(15) | no | PROGRAMADO, REPROGRAMADO, EN_RUTA, FINALIZADO |
| salida_original | DATETIME | sí | Primera salida, si se reprogramó |
| motivo_reprogramacion | VARCHAR(200) | sí | |
| reprogramado_por | BIGINT | sí | FK → usuario |
| reprogramado_en | DATETIME | sí | |
| salida_real | DATETIME | sí | Cuando el supervisor registra la salida |
| salida_registrada_por | BIGINT | sí | FK → usuario |
| creado_por | BIGINT | no | FK → usuario |
| creado_en | DATETIME | no | |

Restricciones: `CHECK(chofer_principal_id <> chofer_relevo_id)`.
Índices: `(salida)`, `(ruta_id, salida)`, `(bus_id, salida)`, `(chofer_principal_id, salida)`, `(chofer_relevo_id, salida)`.
El precio **no** se guarda en el viaje: se lee de `tarifa` al vender y se copia en `boleto`.

**Validación de choques (al programar y al reprogramar):** entre `salida` y `llegada` del viaje,
- el **bus** no puede estar en otro viaje;
- **ninguno de los dos choferes** puede estar en otro viaje, **ni como principal ni como relevo**.
Los choferes deben estar activos y con licencia vigente a la fecha del viaje.

## 10. `reserva_temporal`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| viaje_id | BIGINT | no | FK → viaje |
| numero_asiento | INT | no | |
| token_sesion | VARCHAR(64) | no | Identifica la compra en curso |
| expira_en | DATETIME | no | creación + 9 min |
| creado_en | DATETIME | no | |

Restricciones: `UNIQUE(viaje_id, numero_asiento)`. Índice `(expira_en)` para la limpieza.

## 11. `venta`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| codigo | VARCHAR(16) | no | CHK + AAAAMMDD + 4 dígitos (CHK202601240001) |
| viaje_id | BIGINT | no | FK → viaje |
| usuario_id | BIGINT | sí | FK → usuario. Nulo si compró sin cuenta |
| correo_contacto | VARCHAR(120) | no | |
| celular_contacto | VARCHAR(9) | no | |
| metodo_pago | VARCHAR(15) | no | TARJETA, YAPE, PLIN, TRANSFERENCIA |
| cantidad_pasajes | INT | no | |
| total | DECIMAL(10,2) | no | Suma de los boletos |
| fecha | DATETIME | no | Momento del pago |
| correo_enviado_en | DATETIME | sí | Para limitar «reenviar correo» a 1 por minuto |

Restricciones: `UNIQUE(codigo)`. Índices: `(fecha)`, `(correo_contacto)`.

## 12. `boleto`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| venta_id | BIGINT | no | FK → venta |
| viaje_id | BIGINT | no | FK → viaje (repetido a propósito para la restricción única) |
| numero_asiento | INT | no | |
| codigo | VARCHAR(19) | no | código de venta + «-» + asiento (CHK202601240001-07); va en el QR |
| tipo_documento | VARCHAR(20) | no | |
| numero_documento | VARCHAR(12) | no | |
| nombres | VARCHAR(80) | no | |
| apellidos | VARCHAR(80) | no | |
| precio | DECIMAL(10,2) | no | Copiado de la tarifa al vender |
| estado_embarque | VARCHAR(10) | no | PENDIENTE, ABORDO, AUSENTE |
| marcado_por | BIGINT | sí | FK → usuario (nulo si lo marcó el sistema al registrar la salida) |
| marcado_en | DATETIME | sí | |

Restricciones: `UNIQUE(viaje_id, numero_asiento)` (**la base de datos impide la doble venta**), `UNIQUE(codigo)`. Índice `(numero_documento)`.

## 13. `comprobante`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| id | BIGINT | no | PK |
| venta_id | BIGINT | no | FK → venta (uno a uno) |
| tipo | VARCHAR(7) | no | BOLETA, FACTURA |
| serie | VARCHAR(4) | no | B001, F001 |
| numero | INT | no | correlativo por serie; se muestra con 6 dígitos (B001-000123) |
| tipo_documento_cliente | VARCHAR(4) | no | DNI, CE, PAS o RUC |
| documento_cliente | VARCHAR(12) | no | |
| nombre_cliente | VARCHAR(150) | no | Nombre o razón social |
| direccion_fiscal | VARCHAR(200) | sí | Solo factura |
| subtotal | DECIMAL(10,2) | no | total / 1.18 |
| igv | DECIMAL(10,2) | no | total − subtotal |
| total | DECIMAL(10,2) | no | |
| emitido_en | DATETIME | no | |

Restricciones: `UNIQUE(venta_id)`, `UNIQUE(serie, numero)`.

## 14. `correlativo`
| Columna | Tipo | Nulo | Detalle |
|---|---|---|---|
| clave | VARCHAR(20) | no | PK. Ej.: `B001`, `F001`, `VENTA-20260124` |
| ultimo_valor | INT | no | |

## Procedimientos
- **`sp_siguiente_correlativo(IN p_clave, OUT p_valor)`**: inserta la clave si no existe, suma 1 dentro de la transacción y devuelve el número (dos compras simultáneas no repiten número). Se llama con `@Procedure` desde el servicio de pago.
- **`sp_pasajes_vendidos(IN p_desde, IN p_hasta)`**: pasajes vendidos y total por día en el rango (Reportes).
- Solo para la demostración: **`sp_generar_datos_demo`** (ver `08-datos-iniciales.md`); el sistema no lo usa.

## Relaciones
- terminal 1—N ruta (como origen y como destino)
- ruta 1—N tarifa N—1 servicio
- servicio 1—N bus; servicio 1—N viaje
- ruta 1—N viaje; bus 1—N viaje; chofer 1—N viaje (como principal) y 1—N viaje (como relevo)
- viaje 1—N reserva_temporal; viaje 1—N venta; viaje 1—N boleto
- venta 1—N boleto; venta 1—1 comprobante
- usuario 1—N venta (opcional); usuario 1—N token_usuario
- usuario (personal) aparece como autor en viaje (creado_por, reprogramado_por, salida_registrada_por) y en boleto (marcado_por)

## Lo que NO es tabla
| Dato | Dónde vive |
|---|---|
| Asientos | Se calculan con el servicio (1…capacidad); ocupado = boleto o reserva vigente |
| Pago | Simulado: solo el método en `venta` |
| Estado de la compra (Confirmada / Reprogramado / Viajó) | Se calcula con el estado y la fecha del viaje |
| Mensajes de contacto | Se envían por correo, no se guardan |
| Terminal elegido por el supervisor | Sesión |
| Intentos fallidos en Mis reservas | Sesión |
| «Recordarme» | Cookie firmada de Spring Security |
| Datos de la empresa para comprobantes (RUC ficticio, razón social) | `application.properties` |
