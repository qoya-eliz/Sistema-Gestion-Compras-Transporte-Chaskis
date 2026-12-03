-- Los Chaskis: procedimientos almacenados
SET NAMES utf8mb4;
USE chaskis;

DROP PROCEDURE IF EXISTS sp_siguiente_correlativo;
DROP PROCEDURE IF EXISTS sp_pasajes_vendidos;
DROP PROCEDURE IF EXISTS sp_generar_datos_demo;

DELIMITER $$

-- Devuelve el siguiente número de una clave sin repetirlo
CREATE PROCEDURE sp_siguiente_correlativo(IN p_clave VARCHAR(20), OUT p_valor INT)
BEGIN
    -- La fila queda bloqueada hasta terminar la transacción
    INSERT INTO correlativo (clave, ultimo_valor)
    VALUES (p_clave, LAST_INSERT_ID(1))
    ON DUPLICATE KEY UPDATE ultimo_valor = LAST_INSERT_ID(ultimo_valor + 1);

    SET p_valor = LAST_INSERT_ID();
END$$

-- Pasajes vendidos y total por día de venta
CREATE PROCEDURE sp_pasajes_vendidos(IN p_desde DATE, IN p_hasta DATE)
BEGIN
    SELECT DATE(v.fecha) AS fecha,
           COUNT(b.id)   AS pasajes,
           SUM(b.precio) AS total
      FROM venta v
     INNER JOIN boleto b ON b.venta_id = v.id
     WHERE v.fecha >= p_desde
       AND v.fecha < p_hasta + INTERVAL 1 DAY
     GROUP BY DATE(v.fecha)
     ORDER BY fecha;
END$$

-- Solo para la demostración: viajes y ventas con fechas relativas a hoy
-- Requiere las tablas de viajes y ventas vacías (ver 04-datos-demo.sql)
CREATE PROCEDURE sp_generar_datos_demo(IN p_dias_atras INT, IN p_dias_adelante INT)
BEGIN
    DECLARE v_ahora DATETIME DEFAULT NOW();
    DECLARE v_hoy DATE DEFAULT CURDATE();
    DECLARE v_ana BIGINT;
    DECLARE v_viaje BIGINT;

    DROP TEMPORARY TABLE IF EXISTS tmp_horario, tmp_ocupacion, tmp_numero, tmp_sorteo,
        tmp_asiento, tmp_compra, tmp_nombre, tmp_apellido,
        tmp_segundo_apellido, tmp_empresa;

    -- ---------- 1. Horario diario y rotación de buses ----------
    -- primer_bus: primer bus del tramo; buses: cuántos rotan; desfase: días desde la ida
    CREATE TEMPORARY TABLE tmp_horario (
        ruta     VARCHAR(7),
        servicio VARCHAR(20),
        hora     TIME,
        primer_bus INT,
        buses    INT,
        desfase  INT
    );

    INSERT INTO tmp_horario VALUES
        ('LIM-CUS', 'ECONOMICO', '12:00', 1, 3, 0),
        ('LIM-CUS', 'EJECUTIVO', '14:30', 1, 3, 0),
        ('LIM-CUS', 'VIP',       '17:00', 1, 3, 0),
        ('CUS-LIM', 'ECONOMICO', '11:00', 1, 3, 2),
        ('CUS-LIM', 'EJECUTIVO', '13:30', 1, 3, 2),
        ('CUS-LIM', 'VIP',       '16:00', 1, 3, 2),
        ('LIM-AQP', 'ECONOMICO', '13:00', 4, 2, 0),
        ('LIM-AQP', 'EJECUTIVO', '16:00', 4, 2, 0),
        ('LIM-AQP', 'VIP',       '19:00', 4, 2, 0),
        ('AQP-LIM', 'ECONOMICO', '12:00', 4, 2, 1),
        ('AQP-LIM', 'EJECUTIVO', '15:00', 4, 2, 1),
        ('AQP-LIM', 'VIP',       '18:00', 4, 2, 1),
        ('AQP-CUS', 'ECONOMICO', '08:00', 6, 2, 0),
        ('AQP-CUS', 'EJECUTIVO', '20:00', 6, 2, 0),
        ('AQP-CUS', 'VIP',       '21:30', 6, 2, 0),
        ('CUS-AQP', 'ECONOMICO', '07:30', 6, 2, 1),
        ('CUS-AQP', 'EJECUTIVO', '20:00', 6, 2, 1),
        ('CUS-AQP', 'VIP',       '21:30', 6, 2, 1);

    -- ---------- 2. Viajes ----------
    -- Bus n (1 a 21) lleva siempre la pareja de choferes 2n-1 y 2n
    INSERT INTO viaje (ruta_id, servicio_id, bus_id, chofer_principal_id, chofer_relevo_id,
                       salida, llegada, estado, creado_por, creado_en)
    WITH RECURSIVE dia (fecha) AS (
        SELECT v_hoy - INTERVAL p_dias_atras DAY
        UNION ALL
        SELECT fecha + INTERVAL 1 DAY FROM dia
         WHERE fecha < v_hoy + INTERVAL p_dias_adelante DAY
    ),
    plan AS (
        SELECT r.id AS ruta_id, s.id AS servicio_id,
               (s.id - 1) * 8 + h.primer_bus + MOD(TO_DAYS(d.fecha) - h.desfase, h.buses) AS bus_id,
               (s.id - 1) * 7 + h.primer_bus + MOD(TO_DAYS(d.fecha) - h.desfase, h.buses) AS pareja,
               TIMESTAMP(d.fecha, h.hora) AS salida,
               TIMESTAMP(d.fecha, h.hora) + INTERVAL t.duracion_minutos MINUTE AS llegada
          FROM dia d
         CROSS JOIN tmp_horario h
         INNER JOIN ruta r ON r.codigo = h.ruta
         INNER JOIN servicio s ON s.nombre = h.servicio
         INNER JOIN tarifa t ON t.ruta_id = r.id AND t.servicio_id = s.id
    )
    SELECT ruta_id, servicio_id, bus_id, pareja * 2 - 1, pareja * 2,
           salida, llegada,
           CASE WHEN llegada <= v_ahora THEN 'FINALIZADO'
                WHEN salida <= v_ahora THEN 'EN_RUTA'
                ELSE 'PROGRAMADO' END,
           1 + MOD(bus_id, 2),
           v_ahora - INTERVAL (p_dias_atras + 15) DAY
      FROM plan
     ORDER BY salida, ruta_id;

    -- Salida real y supervisor del terminal de origen
    UPDATE viaje v
     INNER JOIN ruta r ON r.id = v.ruta_id
     INNER JOIN terminal t ON t.id = r.terminal_origen_id
     INNER JOIN usuario u ON u.correo = CASE t.codigo
                                 WHEN 'LIM' THEN 'rosa.huaman@loschaskis.pe'
                                 WHEN 'CUS' THEN 'jorge.ccama@loschaskis.pe'
                                 ELSE 'lucia.paredes@loschaskis.pe' END
       SET v.salida_real = LEAST(v.salida + INTERVAL FLOOR(RAND() * 11) MINUTE, v_ahora),
           v.salida_registrada_por = u.id
     WHERE v.estado IN ('FINALIZADO', 'EN_RUTA');

    -- Dos viajes futuros reprogramados (el retraso no choca con el siguiente tramo)
    UPDATE viaje v
     INNER JOIN ruta r ON r.id = v.ruta_id
     INNER JOIN servicio s ON s.id = v.servicio_id
       SET v.salida_original = v.salida,
           v.salida = v.salida + INTERVAL 4 HOUR,
           v.llegada = v.llegada + INTERVAL 4 HOUR,
           v.estado = 'REPROGRAMADO',
           v.motivo_reprogramacion = 'Lluvias intensas en la vía',
           v.reprogramado_por = 1,
           v.reprogramado_en = v_ahora
     WHERE r.codigo = 'LIM-CUS' AND s.nombre = 'EJECUTIVO'
       AND DATE(v.salida) = v_hoy + INTERVAL 3 DAY;

    UPDATE viaje v
     INNER JOIN ruta r ON r.id = v.ruta_id
     INNER JOIN servicio s ON s.id = v.servicio_id
       SET v.salida_original = v.salida,
           v.salida = v.salida + INTERVAL 3 HOUR,
           v.llegada = v.llegada + INTERVAL 3 HOUR,
           v.estado = 'REPROGRAMADO',
           v.motivo_reprogramacion = 'Cierre temporal de carretera',
           v.reprogramado_por = 2,
           v.reprogramado_en = v_ahora
     WHERE r.codigo = 'AQP-CUS' AND s.nombre = 'ECONOMICO'
       AND DATE(v.salida) = v_hoy + INTERVAL 5 DAY;

    -- ---------- 3. Asientos vendidos por viaje ----------
    CREATE TEMPORARY TABLE tmp_ocupacion (
        viaje_id  BIGINT PRIMARY KEY,
        capacidad INT,
        minimo    DECIMAL(6,4),
        maximo    DECIMAL(6,4),
        objetivo  DECIMAL(6,4),
        cantidad  INT
    );

    -- Pasados 40-95 %, hoy 50-80 %, futuros bajan con la distancia
    INSERT INTO tmp_ocupacion (viaje_id, capacidad, minimo, maximo, objetivo)
    SELECT v.id, s.capacidad,
           CASE WHEN DATE(v.salida) < v_hoy THEN 0.40
                WHEN DATE(v.salida) = v_hoy THEN 0.50
                ELSE 0 END,
           CASE WHEN DATE(v.salida) < v_hoy THEN 0.95
                WHEN DATE(v.salida) = v_hoy THEN 0.80
                ELSE 1 END,
           CASE WHEN DATE(v.salida) < v_hoy
                     THEN 0.40 + RAND() * 0.40
                          + IF(s.nombre = 'VIP', 0.10, 0)
                          + IF(DAYOFWEEK(v.salida) IN (1, 7), 0.07, 0)
                WHEN DATE(v.salida) = v_hoy
                     THEN 0.50 + RAND() * 0.30
                ELSE GREATEST(0, 0.65 * (1 - DATEDIFF(v.salida, v_hoy) / (p_dias_adelante + 1))
                                 + RAND() * 0.10 - 0.05)
           END
      FROM viaje v
     INNER JOIN servicio s ON s.id = v.servicio_id;

    UPDATE tmp_ocupacion
       SET cantidad = LEAST(FLOOR(capacidad * maximo),
                            GREATEST(CEIL(capacidad * minimo), ROUND(capacidad * objetivo)));

    CREATE TEMPORARY TABLE tmp_numero (numero INT PRIMARY KEY);
    INSERT INTO tmp_numero
    WITH RECURSIVE n (numero) AS (
        SELECT 1
        UNION ALL
        SELECT numero + 1 FROM n WHERE numero < 100
    )
    SELECT numero FROM n;

    -- Orden al azar de los asientos de cada viaje
    CREATE TEMPORARY TABLE tmp_sorteo (
        viaje_id BIGINT,
        numero   INT,
        azar     DOUBLE
    );
    INSERT INTO tmp_sorteo
    SELECT o.viaje_id, n.numero, RAND()
      FROM tmp_ocupacion o
     INNER JOIN tmp_numero n ON n.numero <= o.capacidad;

    -- inicio = 1 abre una compra nueva (como máximo cada 4 asientos)
    CREATE TEMPORARY TABLE tmp_asiento (
        id       BIGINT AUTO_INCREMENT PRIMARY KEY,
        viaje_id BIGINT,
        numero   INT,
        orden    INT,
        inicio   INT,
        grupo    INT,
        KEY (viaje_id, grupo)
    );
    INSERT INTO tmp_asiento (viaje_id, numero, orden, inicio)
    SELECT s.viaje_id, s.numero, s.orden,
           IF(MOD(s.orden - 1, 4) = 0 OR RAND() < 0.40, 1, 0)
      FROM (SELECT viaje_id, numero,
                   ROW_NUMBER() OVER (PARTITION BY viaje_id ORDER BY azar) AS orden
              FROM tmp_sorteo) s
     INNER JOIN tmp_ocupacion o ON o.viaje_id = s.viaje_id
     WHERE s.orden <= o.cantidad
     ORDER BY s.viaje_id, s.orden;

    DROP TEMPORARY TABLE tmp_sorteo;
    CREATE TEMPORARY TABLE tmp_sorteo
    SELECT id, SUM(inicio) OVER (PARTITION BY viaje_id ORDER BY orden) AS grupo
      FROM tmp_asiento;
    ALTER TABLE tmp_sorteo ADD PRIMARY KEY (id);
    UPDATE tmp_asiento a INNER JOIN tmp_sorteo s ON s.id = a.id SET a.grupo = s.grupo;

    -- ---------- 4. Compras ----------
    CREATE TEMPORARY TABLE tmp_compra (
        id         BIGINT AUTO_INCREMENT PRIMARY KEY,
        viaje_id   BIGINT,
        grupo      INT,
        cantidad   INT,
        fecha      DATETIME,
        usuario_id BIGINT NULL,
        metodo     VARCHAR(15),
        tipo       VARCHAR(7),
        codigo     VARCHAR(16),
        azar_metodo  DOUBLE,
        azar_cliente DOUBLE,
        venta_id   BIGINT,
        UNIQUE KEY (viaje_id, grupo)
    );
    INSERT INTO tmp_compra (viaje_id, grupo, cantidad)
    SELECT viaje_id, grupo, COUNT(*) FROM tmp_asiento
     GROUP BY viaje_id, grupo
     ORDER BY viaje_id, grupo;

    -- Fecha: de 1 a 10 días antes de la salida y nunca en el futuro.
    -- Si el viaje sale en más de 10 días, la compra es de los últimos 3 días.
    UPDATE tmp_compra c
     INNER JOIN viaje v ON v.id = c.viaje_id
       SET c.fecha = IF(v.salida - INTERVAL 10 DAY < v_ahora,
               v.salida - INTERVAL 10 DAY + INTERVAL FLOOR(RAND() * TIMESTAMPDIFF(SECOND,
                   v.salida - INTERVAL 10 DAY,
                   LEAST(v.salida - INTERVAL 1 DAY, v_ahora))) SECOND,
               v_ahora - INTERVAL FLOOR(RAND() * 259200) SECOND),
           c.azar_metodo = RAND(),
           c.azar_cliente = RAND();

    UPDATE tmp_compra
       SET metodo = CASE WHEN azar_metodo < 0.40 THEN 'YAPE'
                         WHEN azar_metodo < 0.75 THEN 'TARJETA'
                         WHEN azar_metodo < 0.90 THEN 'PLIN'
                         ELSE 'TRANSFERENCIA' END,
           tipo = IF(RAND() < 0.15, 'FACTURA', 'BOLETA');

    -- 20 % de las compras son de clientes registrados activos (sin contar la cuenta del grupo)
    SELECT id INTO v_ana FROM usuario
     WHERE rol = 'CLIENTE' AND tipo_documento = 'DNI' AND numero_documento = '40100006';

    UPDATE tmp_compra c
     INNER JOIN (SELECT id, ROW_NUMBER() OVER (ORDER BY id) - 1 AS posicion,
                        COUNT(*) OVER () AS total
                   FROM usuario
                  WHERE rol = 'CLIENTE' AND activo = TRUE AND id <> v_ana) u
        ON u.posicion = MOD(c.id, u.total)
       SET c.usuario_id = u.id
     WHERE c.azar_cliente < 0.20;

    -- Cuenta del grupo: una compra pasada, una para hoy y una futura
    SELECT id INTO v_viaje FROM viaje
     WHERE DATE(salida) < v_hoy ORDER BY salida DESC, id LIMIT 1;
    UPDATE tmp_compra SET usuario_id = v_ana WHERE viaje_id = v_viaje AND grupo = 1;

    SELECT v.id INTO v_viaje FROM viaje v
     INNER JOIN ruta r ON r.id = v.ruta_id
     WHERE DATE(v.salida) = v_hoy AND r.codigo LIKE 'LIM-%'
     ORDER BY v.salida DESC, v.id LIMIT 1;
    UPDATE tmp_compra SET usuario_id = v_ana WHERE viaje_id = v_viaje AND grupo = 1;

    SELECT id INTO v_viaje FROM viaje
     WHERE DATE(salida) = v_hoy + INTERVAL LEAST(2, p_dias_adelante) DAY
     ORDER BY salida, id LIMIT 1;
    UPDATE tmp_compra SET usuario_id = v_ana WHERE viaje_id = v_viaje AND grupo = 1;

    -- ---------- 5. Ventas ----------
    DROP TEMPORARY TABLE tmp_sorteo;
    CREATE TEMPORARY TABLE tmp_sorteo
    SELECT id, CONCAT('CHK', DATE_FORMAT(fecha, '%Y%m%d'),
                      LPAD(ROW_NUMBER() OVER (PARTITION BY DATE(fecha) ORDER BY fecha, id), 4, '0')) AS codigo
      FROM tmp_compra;
    ALTER TABLE tmp_sorteo ADD PRIMARY KEY (id);
    UPDATE tmp_compra c INNER JOIN tmp_sorteo s ON s.id = c.id SET c.codigo = s.codigo;

    -- El correo y el total se completan después de crear los boletos
    INSERT INTO venta (codigo, viaje_id, usuario_id, correo_contacto, celular_contacto,
                       metodo_pago, cantidad_pasajes, total, fecha, correo_enviado_en)
    SELECT codigo, viaje_id, usuario_id, '', CONCAT('9', LPAD(MOD(id * 7919, 100000000), 8, '0')),
           metodo, cantidad, 0, fecha, fecha
      FROM tmp_compra
     ORDER BY fecha, id;

    UPDATE tmp_compra c INNER JOIN venta v ON v.codigo = c.codigo SET c.venta_id = v.id;

    -- ---------- 6. Boletos ----------
    CREATE TEMPORARY TABLE tmp_nombre (id INT AUTO_INCREMENT PRIMARY KEY, valor VARCHAR(40));
    INSERT INTO tmp_nombre (valor) VALUES
        ('José'), ('María'), ('Luis'), ('Rosa'), ('Carlos'), ('Carmen'), ('Juan'), ('Elena'),
        ('Miguel'), ('Lucía'), ('Jorge'), ('Patricia'), ('Pedro'), ('Milagros'), ('César'),
        ('Gabriela'), ('Víctor'), ('Karina'), ('Raúl'), ('Fiorella'), ('Diego'), ('Yessenia'),
        ('Andrés'), ('Sofía'), ('Hugo'), ('Claudia'), ('Marco'), ('Vanessa'), ('Percy'),
        ('Roxana'), ('Édgar');

    CREATE TEMPORARY TABLE tmp_apellido (id INT AUTO_INCREMENT PRIMARY KEY, valor VARCHAR(40));
    INSERT INTO tmp_apellido (valor) VALUES
        ('Quispe'), ('Flores'), ('Sánchez'), ('Rodríguez'), ('García'), ('Mamani'), ('Huamán'),
        ('Rojas'), ('Díaz'), ('Torres'), ('López'), ('Chávez'), ('Vásquez'), ('Ramos'),
        ('Condori'), ('Mendoza'), ('Castillo'), ('Espinoza'), ('Vargas'), ('Gutiérrez'),
        ('Ccama'), ('Paredes'), ('Salazar'), ('Cruz'), ('Medina'), ('Aguilar'), ('Palomino'),
        ('Zevallos'), ('Cárdenas');

    -- MySQL no permite usar dos veces la misma tabla temporal
    CREATE TEMPORARY TABLE tmp_segundo_apellido SELECT * FROM tmp_apellido;
    ALTER TABLE tmp_segundo_apellido ADD PRIMARY KEY (id);

    -- El primer pasajero de un cliente registrado es el propio cliente
    INSERT INTO boleto (venta_id, viaje_id, numero_asiento, codigo, tipo_documento,
                        numero_documento, nombres, apellidos, precio, estado_embarque,
                        marcado_por, marcado_en)
    SELECT p.venta_id, p.viaje_id, p.numero, CONCAT(p.codigo, '-', LPAD(p.numero, 2, '0')),
           COALESCE(u.tipo_documento, 'DNI'),
           COALESCE(u.numero_documento, CAST(70000000 + p.id AS CHAR)),
           COALESCE(u.nombres, n.valor),
           COALESCE(u.apellidos, CONCAT(a1.valor, ' ', a2.valor)),
           t.precio, 'PENDIENTE', NULL, NULL
      FROM (SELECT s.id, s.viaje_id, s.numero, c.venta_id, c.codigo,
                   IF(ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY s.numero) = 1,
                      c.usuario_id, NULL) AS usuario_id
              FROM tmp_asiento s
             INNER JOIN tmp_compra c ON c.viaje_id = s.viaje_id AND c.grupo = s.grupo) p
     INNER JOIN viaje v ON v.id = p.viaje_id
     INNER JOIN tarifa t ON t.ruta_id = v.ruta_id AND t.servicio_id = v.servicio_id
     INNER JOIN tmp_nombre n ON n.id = 1 + MOD(p.id * 7, 31)
     INNER JOIN tmp_apellido a1 ON a1.id = 1 + MOD(p.id * 11, 29)
     INNER JOIN tmp_segundo_apellido a2 ON a2.id = 1 + MOD(p.id * 13 + FLOOR(p.id / 29), 29)
      LEFT JOIN usuario u ON u.id = p.usuario_id
     ORDER BY p.venta_id, p.numero;

    -- Embarque de los viajes que ya salieron: 95 % abordó
    UPDATE boleto b
     INNER JOIN viaje v ON v.id = b.viaje_id
       SET b.estado_embarque = IF(RAND() < 0.95, 'ABORDO', 'AUSENTE'),
           b.marcado_por = v.salida_registrada_por,
           b.marcado_en = v.salida_real - INTERVAL FLOOR(1 + RAND() * 45) MINUTE
     WHERE v.estado IN ('FINALIZADO', 'EN_RUTA');

    -- Total y correo de cada venta (compradores sin cuenta: dominio ficticio)
    UPDATE venta ve
     INNER JOIN (SELECT venta_id, SUM(precio) AS total, MIN(id) AS primer_boleto
                   FROM boleto GROUP BY venta_id) r ON r.venta_id = ve.id
     INNER JOIN boleto b ON b.id = r.primer_boleto
      LEFT JOIN usuario u ON u.id = ve.usuario_id
       SET ve.total = r.total,
           ve.correo_contacto = COALESCE(u.correo, CONCAT(
               -- nombre.apellido sin tildes
               REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(
                   LOWER(CONCAT(b.nombres, '.', SUBSTRING_INDEX(b.apellidos, ' ', 1))),
                   'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'),
               ve.id, '@correo-demo.pe')),
           ve.celular_contacto = COALESCE(u.celular, ve.celular_contacto);

    -- ---------- 7. Comprobantes ----------
    CREATE TEMPORARY TABLE tmp_empresa (
        id INT AUTO_INCREMENT PRIMARY KEY,
        ruc VARCHAR(11), razon VARCHAR(150), direccion VARCHAR(200)
    );
    INSERT INTO tmp_empresa (ruc, razon, direccion) VALUES
        ('20600100011', 'Comercial Andina del Sur S.A.C.', 'Av. Los Incas 245, Cusco'),
        ('20600100022', 'Inversiones Misti E.I.R.L.', 'Calle Mercaderes 310, Arequipa'),
        ('20600100033', 'Servicios Generales Rímac S.A.C.', 'Jr. Cusco 521, Lima'),
        ('20600100044', 'Constructora Vilcanota S.A.', 'Av. La Cultura 1180, Cusco'),
        ('20600100055', 'Distribuidora Chachani S.R.L.', 'Av. Ejército 702, Arequipa'),
        ('20600100066', 'Consultores Pachacámac S.A.C.', 'Av. Arequipa 2450, Lima');

    INSERT INTO comprobante (venta_id, tipo, serie, numero, tipo_documento_cliente,
                             documento_cliente, nombre_cliente, direccion_fiscal,
                             subtotal, igv, total, emitido_en)
    SELECT c.venta_id, c.tipo, IF(c.tipo = 'BOLETA', 'B001', 'F001'),
           ROW_NUMBER() OVER (PARTITION BY c.tipo ORDER BY c.fecha, c.venta_id),
           IF(c.tipo = 'FACTURA', 'RUC',
              CASE b.tipo_documento WHEN 'DNI' THEN 'DNI'
                                    WHEN 'CARNE_EXTRANJERIA' THEN 'CE'
                                    ELSE 'PAS' END),
           IF(c.tipo = 'FACTURA', e.ruc, b.numero_documento),
           IF(c.tipo = 'FACTURA', e.razon, CONCAT(b.nombres, ' ', b.apellidos)),
           IF(c.tipo = 'FACTURA', e.direccion, NULL),
           ROUND(v.total / 1.18, 2), v.total - ROUND(v.total / 1.18, 2), v.total, c.fecha
      FROM tmp_compra c
     INNER JOIN venta v ON v.id = c.venta_id
     INNER JOIN (SELECT venta_id, MIN(id) AS primer_boleto FROM boleto GROUP BY venta_id) r
        ON r.venta_id = c.venta_id
     INNER JOIN boleto b ON b.id = r.primer_boleto
     INNER JOIN tmp_empresa e ON e.id = 1 + MOD(c.venta_id, 6)
     ORDER BY c.fecha, c.venta_id;

    -- ---------- 8. Correlativos en el último valor usado ----------
    INSERT INTO correlativo (clave, ultimo_valor)
    SELECT s.serie, COALESCE(MAX(c.numero), 0)
      FROM (SELECT 'B001' AS serie UNION ALL SELECT 'F001') s
      LEFT JOIN comprobante c ON c.serie = s.serie
     GROUP BY s.serie;

    INSERT INTO correlativo (clave, ultimo_valor)
    SELECT CONCAT('VENTA-', DATE_FORMAT(fecha, '%Y%m%d')), COUNT(*)
      FROM venta
     GROUP BY CONCAT('VENTA-', DATE_FORMAT(fecha, '%Y%m%d'));

    DROP TEMPORARY TABLE tmp_horario, tmp_ocupacion, tmp_numero, tmp_sorteo,
        tmp_asiento, tmp_compra, tmp_nombre, tmp_apellido,
        tmp_segundo_apellido, tmp_empresa;
END$$

DELIMITER ;
