-- Los Chaskis: datos de demostración con fechas relativas a hoy
-- Ejecutar al crear la base y otra vez la mañana de la exposición
-- ATENCIÓN: borra todos los viajes, ventas, boletos, comprobantes y reservas
SET NAMES utf8mb4;
USE chaskis;
SET time_zone = '-05:00';
SET SQL_SAFE_UPDATES = 0;

DELETE FROM comprobante;
DELETE FROM boleto;
DELETE FROM venta;
DELETE FROM reserva_temporal;
DELETE FROM viaje;
DELETE FROM correlativo;

ALTER TABLE comprobante AUTO_INCREMENT = 1;
ALTER TABLE boleto AUTO_INCREMENT = 1;
ALTER TABLE venta AUTO_INCREMENT = 1;
ALTER TABLE reserva_temporal AUTO_INCREMENT = 1;
ALTER TABLE viaje AUTO_INCREMENT = 1;

-- El chofer de reserva vuelve a vencer en 20 días (alerta del dashboard)
UPDATE chofer SET licencia_vence = CURDATE() + INTERVAL 20 DAY WHERE dni = '41100043';

-- 30 días hacia atrás y 14 hacia adelante
CALL sp_generar_datos_demo(30, 14);

SET SQL_SAFE_UPDATES = 1;
