-- Los Chaskis: catálogo fijo (se ejecuta una sola vez)
-- La cuenta de cliente 6 usa el correo real del grupo
SET NAMES utf8mb4;
USE chaskis;
SET time_zone = '-05:00';

START TRANSACTION;

-- Todas las cuentas usan la contraseña de demostración (hash BCrypt)
INSERT INTO usuario (id, tipo_documento, numero_documento, nombres, apellidos, correo, celular, contrasena, rol, activo, creado_en) VALUES
    (1, 'DNI', '40100001', 'Carlos', 'Díaz Ramírez', 'carlos.diaz@loschaskis.pe', '951000001', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'ADMIN', TRUE, NOW() - INTERVAL 90 DAY),
    (2, 'DNI', '40100002', 'Mariela', 'Quispe Torres', 'mariela.quispe@loschaskis.pe', '951000002', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'ADMIN', TRUE, NOW() - INTERVAL 90 DAY),
    (3, 'DNI', '40100003', 'Rosa', 'Huamán Flores', 'rosa.huaman@loschaskis.pe', '951000003', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'EMBARQUE', TRUE, NOW() - INTERVAL 90 DAY),
    (4, 'DNI', '40100004', 'Jorge', 'Ccama Mamani', 'jorge.ccama@loschaskis.pe', '951000004', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'EMBARQUE', TRUE, NOW() - INTERVAL 90 DAY),
    (5, 'DNI', '40100005', 'Lucía', 'Paredes Salas', 'lucia.paredes@loschaskis.pe', '951000005', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'EMBARQUE', TRUE, NOW() - INTERVAL 90 DAY),
    (6, 'DNI', '40100006', 'Angeles Abril', 'Aguilar Vila', 'vilaangeles48@gmail.com', '951000006', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', TRUE, NOW() - INTERVAL 90 DAY),
    (7, 'DNI', '40100007', 'Bruno', 'Salazar Ríos', 'bruno.salazar@correo-demo.pe', '951000007', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', TRUE, NOW() - INTERVAL 90 DAY),
    (8, 'DNI', '40100008', 'Daniela', 'Rojas Campos', 'daniela.rojas@correo-demo.pe', '951000008', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', TRUE, NOW() - INTERVAL 90 DAY),
    (9, 'DNI', '40100009', 'Fernando', 'Chávez Luna', 'fernando.chavez@correo-demo.pe', '951000009', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', TRUE, NOW() - INTERVAL 90 DAY),
    (10, 'DNI', '40100010', 'Gloria', 'Mendoza Soto', 'gloria.mendoza@correo-demo.pe', '951000010', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', TRUE, NOW() - INTERVAL 90 DAY),
    (11, 'DNI', '40100011', 'Iván', 'Castillo Vera', 'ivan.castillo@correo-demo.pe', '951000011', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', TRUE, NOW() - INTERVAL 90 DAY),
    (12, 'DNI', '40100012', 'Julissa', 'Ramos Peña', 'julissa.ramos@correo-demo.pe', '951000012', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', TRUE, NOW() - INTERVAL 90 DAY),
    (13, 'DNI', '40100013', 'Kevin', 'Vargas Ortiz', 'kevin.vargas@correo-demo.pe', '951000013', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', TRUE, NOW() - INTERVAL 90 DAY),
    (14, 'DNI', '40100014', 'Liliana', 'Cruz Navarro', 'liliana.cruz@correo-demo.pe', '951000014', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', TRUE, NOW() - INTERVAL 90 DAY),
    (15, 'DNI', '40100015', 'Martín', 'Espinoza Gil', 'martin.espinoza@correo-demo.pe', '951000015', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', TRUE, NOW() - INTERVAL 90 DAY),
    (16, 'DNI', '40100016', 'Noelia', 'Aguilar Bravo', 'noelia.aguilar@correo-demo.pe', '951000016', '$2a$10$ZuhEHV.vj0d1YyqrgPiIhO3P4DaF6kOOkkqt2r3DODbwOdbANq6Cm', 'CLIENTE', FALSE, NOW() - INTERVAL 90 DAY);

INSERT INTO terminal (id, codigo, nombre, ciudad, direccion, horario, telefono, foto) VALUES
    (1, 'LIM', 'Gran Terminal Terrestre Plaza Norte', 'Lima', 'Av. Túpac Amaru 6985, Independencia', 'Lun–Dom, 5:00–23:00', '(01) 615 4444', 'terminal-lima.jpg'),
    (2, 'CUS', 'Terminal Terrestre de Cusco', 'Cusco', 'Vía de Evitamiento 429, Santiago', 'Lun–Dom, 5:00–23:00', '(084) 24 5566', 'terminal-cusco.jpg'),
    (3, 'AQP', 'Terminal Terrestre de Arequipa', 'Arequipa', 'Av. Andrés Avelino Cáceres s/n, Jacobo Hunter', 'Lun–Dom, 5:00–23:00', '(054) 43 7788', 'terminal-arequipa.jpg');

INSERT INTO servicio (id, nombre, angulo_asiento, tipo_asiento, filas, asientos_izquierda, asientos_derecha, capacidad, incluye, descripcion, foto) VALUES
    (1, 'ECONOMICO', 140, 'Reclinable', 11, 2, 2, 44, 'Baño, aire acondicionado, cargador USB', 'Con paradas intermedias', 'servicio-economico.jpg'),
    (2, 'EJECUTIVO', 160, 'Semicama', 10, 2, 2, 40, 'Baño, aire acondicionado, cargador USB, pantalla individual, refrigerio', 'Pocas paradas', 'servicio-ejecutivo.jpg'),
    (3, 'VIP', 180, 'Cama', 9, 2, 1, 27, 'Baño, aire acondicionado, cargador USB, pantalla individual, refrigerio, cena, desayuno, manta', 'Directo, sin paradas', 'servicio-vip.jpg');

INSERT INTO ruta (id, codigo, terminal_origen_id, terminal_destino_id, distancia_km) VALUES
    (1, 'LIM-CUS', 1, 2, 1030),
    (2, 'CUS-LIM', 2, 1, 1030),
    (3, 'LIM-AQP', 1, 3, 1010),
    (4, 'AQP-LIM', 3, 1, 1010),
    (5, 'AQP-CUS', 3, 2, 510),
    (6, 'CUS-AQP', 2, 3, 510);

INSERT INTO tarifa (ruta_id, servicio_id, precio, duracion_minutos, actualizado_en) VALUES
    (1, 1, 90.00, 1380, NOW()),
    (1, 2, 130.00, 1320, NOW()),
    (1, 3, 180.00, 1260, NOW()),
    (2, 1, 90.00, 1380, NOW()),
    (2, 2, 130.00, 1320, NOW()),
    (2, 3, 180.00, 1260, NOW()),
    (3, 1, 70.00, 1020, NOW()),
    (3, 2, 110.00, 960, NOW()),
    (3, 3, 150.00, 930, NOW()),
    (4, 1, 70.00, 1020, NOW()),
    (4, 2, 110.00, 960, NOW()),
    (4, 3, 150.00, 930, NOW()),
    (5, 1, 60.00, 630, NOW()),
    (5, 2, 80.00, 600, NOW()),
    (5, 3, 110.00, 570, NOW()),
    (6, 1, 60.00, 630, NOW()),
    (6, 2, 80.00, 600, NOW()),
    (6, 3, 110.00, 570, NOW());

-- 8 buses por servicio: 7 en rotación y 1 de reserva
INSERT INTO bus (id, placa, servicio_id, marca, modelo, anio, estado) VALUES
    (1, 'AXF-101', 1, 'Marcopolo', 'Paradiso 1200', 2019, 'OPERATIVO'),
    (2, 'BTR-138', 1, 'Irizar', 'i6S', 2022, 'OPERATIVO'),
    (3, 'CKM-175', 1, 'Comil', 'Campione 3.65', 2025, 'OPERATIVO'),
    (4, 'DPL-212', 1, 'Modasa', 'Zeus 3', 2021, 'OPERATIVO'),
    (5, 'F7H-249', 1, 'Neobus', 'New Road N10', 2024, 'OPERATIVO'),
    (6, 'V3K-286', 1, 'Marcopolo', 'Paradiso 1200', 2020, 'OPERATIVO'),
    (7, 'BHN-323', 1, 'Irizar', 'i6S', 2023, 'OPERATIVO'),
    (8, 'C9S-360', 1, 'Comil', 'Campione 3.65', 2019, 'OPERATIVO'),
    (9, 'AXF-397', 2, 'Modasa', 'Zeus 3', 2022, 'OPERATIVO'),
    (10, 'BTR-434', 2, 'Neobus', 'New Road N10', 2025, 'OPERATIVO'),
    (11, 'CKM-471', 2, 'Marcopolo', 'Paradiso 1200', 2021, 'OPERATIVO'),
    (12, 'DPL-508', 2, 'Irizar', 'i6S', 2024, 'OPERATIVO'),
    (13, 'F7H-545', 2, 'Comil', 'Campione 3.65', 2020, 'OPERATIVO'),
    (14, 'V3K-582', 2, 'Modasa', 'Zeus 3', 2023, 'OPERATIVO'),
    (15, 'BHN-619', 2, 'Neobus', 'New Road N10', 2019, 'OPERATIVO'),
    (16, 'C9S-656', 2, 'Marcopolo', 'Paradiso 1200', 2022, 'MANTENIMIENTO'),
    (17, 'AXF-693', 3, 'Marcopolo', 'Paradiso G8 1200', 2025, 'OPERATIVO'),
    (18, 'BTR-730', 3, 'Irizar', 'i6S Efficient', 2021, 'OPERATIVO'),
    (19, 'CKM-767', 3, 'Marcopolo', 'Paradiso G8 1200', 2024, 'OPERATIVO'),
    (20, 'DPL-804', 3, 'Irizar', 'i6S Efficient', 2020, 'OPERATIVO'),
    (21, 'F7H-841', 3, 'Marcopolo', 'Paradiso G8 1200', 2023, 'OPERATIVO'),
    (22, 'V3K-878', 3, 'Irizar', 'i6S Efficient', 2019, 'OPERATIVO'),
    (23, 'BHN-915', 3, 'Marcopolo', 'Paradiso G8 1200', 2022, 'OPERATIVO'),
    (24, 'C9S-952', 3, 'Irizar', 'i6S Efficient', 2025, 'OPERATIVO');

-- Choferes 1 a 42 en parejas fijas; 43 a 46 de reserva
INSERT INTO chofer (id, dni, nombres, apellidos, licencia_categoria, licencia_vence, celular, activo) VALUES
    (1, '41100001', 'Julio', 'Quispe Condori', 'A_IIIC', CURDATE() + INTERVAL 365 DAY, '962000001', TRUE),
    (2, '41100002', 'Wilber', 'Flores Sullca', 'A_IIIA', CURDATE() + INTERVAL 436 DAY, '962000002', TRUE),
    (3, '41100003', 'Óscar', 'Mamani Turpo', 'A_IIIC', CURDATE() + INTERVAL 507 DAY, '962000003', TRUE),
    (4, '41100004', 'Renato', 'Condori Choque', 'A_IIIA', CURDATE() + INTERVAL 578 DAY, '962000004', TRUE),
    (5, '41100005', 'Fredy', 'Huanca Yupanqui', 'A_IIIC', CURDATE() + INTERVAL 649 DAY, '962000005', TRUE),
    (6, '41100006', 'Walter', 'Choque Quispe', 'A_IIIA', CURDATE() + INTERVAL 720 DAY, '962000006', TRUE),
    (7, '41100007', 'Héctor', 'Apaza Ticona', 'A_IIIC', CURDATE() + INTERVAL 791 DAY, '962000007', TRUE),
    (8, '41100008', 'Rubén', 'Ticona Puma', 'A_IIIA', CURDATE() + INTERVAL 862 DAY, '962000008', TRUE),
    (9, '41100009', 'Edwin', 'Vilca Mamani', 'A_IIIC', CURDATE() + INTERVAL 933 DAY, '962000009', TRUE),
    (10, '41100010', 'Nilton', 'Cusi Cusi', 'A_IIIA', CURDATE() + INTERVAL 1004 DAY, '962000010', TRUE),
    (11, '41100011', 'Alberto', 'Sullca Ccori', 'A_IIIC', CURDATE() + INTERVAL 1075 DAY, '962000011', TRUE),
    (12, '41100012', 'Gerardo', 'Paucar Huanca', 'A_IIIA', CURDATE() + INTERVAL 1146 DAY, '962000012', TRUE),
    (13, '41100013', 'Santiago', 'Yupanqui Paucar', 'A_IIIC', CURDATE() + INTERVAL 1217 DAY, '962000013', TRUE),
    (14, '41100014', 'Mario', 'Cutipa Larico', 'A_IIIA', CURDATE() + INTERVAL 1288 DAY, '962000014', TRUE),
    (15, '41100015', 'Ronald', 'Puma Apaza', 'A_IIIC', CURDATE() + INTERVAL 1359 DAY, '962000015', TRUE),
    (16, '41100016', 'Freddy', 'Layme Cutipa', 'A_IIIA', CURDATE() + INTERVAL 1430 DAY, '962000016', TRUE),
    (17, '41100017', 'Enrique', 'Ccori Flores', 'A_IIIC', CURDATE() + INTERVAL 406 DAY, '962000017', TRUE),
    (18, '41100018', 'Rolando', 'Turpo Vilca', 'A_IIIA', CURDATE() + INTERVAL 477 DAY, '962000018', TRUE),
    (19, '41100019', 'Javier', 'Larico Layme', 'A_IIIC', CURDATE() + INTERVAL 548 DAY, '962000019', TRUE),
    (20, '41100020', 'Teodoro', 'Quispe Condori', 'A_IIIA', CURDATE() + INTERVAL 619 DAY, '962000020', TRUE),
    (21, '41100021', 'Elvis', 'Flores Sullca', 'A_IIIC', CURDATE() + INTERVAL 690 DAY, '962000021', TRUE),
    (22, '41100022', 'Sandro', 'Mamani Turpo', 'A_IIIA', CURDATE() + INTERVAL 761 DAY, '962000022', TRUE),
    (23, '41100023', 'Aurelio', 'Condori Choque', 'A_IIIC', CURDATE() + INTERVAL 832 DAY, '962000023', TRUE),
    (24, '41100024', 'Julio', 'Huanca Yupanqui', 'A_IIIA', CURDATE() + INTERVAL 903 DAY, '962000024', TRUE),
    (25, '41100025', 'Wilber', 'Choque Quispe', 'A_IIIC', CURDATE() + INTERVAL 974 DAY, '962000025', TRUE),
    (26, '41100026', 'Óscar', 'Apaza Ticona', 'A_IIIA', CURDATE() + INTERVAL 1045 DAY, '962000026', TRUE),
    (27, '41100027', 'Renato', 'Ticona Puma', 'A_IIIC', CURDATE() + INTERVAL 1116 DAY, '962000027', TRUE),
    (28, '41100028', 'Fredy', 'Vilca Mamani', 'A_IIIA', CURDATE() + INTERVAL 1187 DAY, '962000028', TRUE),
    (29, '41100029', 'Walter', 'Cusi Cusi', 'A_IIIC', CURDATE() + INTERVAL 1258 DAY, '962000029', TRUE),
    (30, '41100030', 'Héctor', 'Sullca Ccori', 'A_IIIA', CURDATE() + INTERVAL 1329 DAY, '962000030', TRUE),
    (31, '41100031', 'Rubén', 'Paucar Huanca', 'A_IIIC', CURDATE() + INTERVAL 1400 DAY, '962000031', TRUE),
    (32, '41100032', 'Edwin', 'Yupanqui Paucar', 'A_IIIA', CURDATE() + INTERVAL 376 DAY, '962000032', TRUE),
    (33, '41100033', 'Nilton', 'Cutipa Larico', 'A_IIIC', CURDATE() + INTERVAL 447 DAY, '962000033', TRUE),
    (34, '41100034', 'Alberto', 'Puma Apaza', 'A_IIIA', CURDATE() + INTERVAL 518 DAY, '962000034', TRUE),
    (35, '41100035', 'Gerardo', 'Layme Cutipa', 'A_IIIC', CURDATE() + INTERVAL 589 DAY, '962000035', TRUE),
    (36, '41100036', 'Santiago', 'Ccori Flores', 'A_IIIA', CURDATE() + INTERVAL 660 DAY, '962000036', TRUE),
    (37, '41100037', 'Mario', 'Turpo Vilca', 'A_IIIC', CURDATE() + INTERVAL 731 DAY, '962000037', TRUE),
    (38, '41100038', 'Ronald', 'Larico Layme', 'A_IIIA', CURDATE() + INTERVAL 802 DAY, '962000038', TRUE),
    (39, '41100039', 'Freddy', 'Quispe Condori', 'A_IIIC', CURDATE() + INTERVAL 873 DAY, '962000039', TRUE),
    (40, '41100040', 'Enrique', 'Flores Sullca', 'A_IIIA', CURDATE() + INTERVAL 944 DAY, '962000040', TRUE),
    (41, '41100041', 'Rolando', 'Mamani Turpo', 'A_IIIC', CURDATE() + INTERVAL 1015 DAY, '962000041', TRUE),
    (42, '41100042', 'Javier', 'Condori Choque', 'A_IIIA', CURDATE() + INTERVAL 1086 DAY, '962000042', TRUE),
    (43, '41100043', 'Teodoro', 'Huanca Yupanqui', 'A_IIIC', CURDATE() + INTERVAL 20 DAY, '962000043', TRUE),
    (44, '41100044', 'Elvis', 'Choque Quispe', 'A_IIIA', CURDATE() + INTERVAL 1228 DAY, '962000044', FALSE),
    (45, '41100045', 'Sandro', 'Apaza Ticona', 'A_IIIC', CURDATE() + INTERVAL 1299 DAY, '962000045', TRUE),
    (46, '41100046', 'Aurelio', 'Ticona Puma', 'A_IIIA', CURDATE() + INTERVAL 1370 DAY, '962000046', TRUE);

INSERT INTO correlativo (clave, ultimo_valor) VALUES
    ('B001', 0),
    ('F001', 0);

COMMIT;
