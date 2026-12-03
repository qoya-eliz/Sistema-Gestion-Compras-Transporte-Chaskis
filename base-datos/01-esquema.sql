-- Los Chaskis: esquema de la base de datos (MySQL 8)
-- Se ejecuta una sola vez, sobre un servidor sin la base «chaskis»

SET NAMES utf8mb4;
CREATE DATABASE chaskis CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE chaskis;

CREATE TABLE usuario (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    tipo_documento   VARCHAR(20)  NOT NULL,
    numero_documento VARCHAR(12)  NOT NULL,
    nombres          VARCHAR(80)  NOT NULL,
    apellidos        VARCHAR(80)  NOT NULL,
    correo           VARCHAR(120) NOT NULL,
    celular          VARCHAR(9)   NULL,
    contrasena       VARCHAR(60)  NULL,
    rol              VARCHAR(10)  NOT NULL,
    activo           BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en        DATETIME     NOT NULL,
    ultimo_acceso    DATETIME     NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_correo (correo),
    UNIQUE KEY uk_usuario_documento (tipo_documento, numero_documento)
) ENGINE = InnoDB;

CREATE TABLE token_usuario (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT      NOT NULL,
    token      CHAR(36)    NOT NULL,
    tipo       VARCHAR(15) NOT NULL,
    expira_en  DATETIME    NOT NULL,
    usado      BOOLEAN     NOT NULL DEFAULT FALSE,
    creado_en  DATETIME    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_token_usuario_token (token),
    CONSTRAINT fk_token_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
) ENGINE = InnoDB;

CREATE TABLE terminal (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    codigo    VARCHAR(3)   NOT NULL,
    nombre    VARCHAR(100) NOT NULL,
    ciudad    VARCHAR(50)  NOT NULL,
    direccion VARCHAR(150) NOT NULL,
    horario   VARCHAR(60)  NOT NULL,
    telefono  VARCHAR(20)  NOT NULL,
    foto      VARCHAR(120) NULL,
    activo    BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_terminal_codigo (codigo)
) ENGINE = InnoDB;

CREATE TABLE servicio (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    nombre             VARCHAR(20)  NOT NULL,
    angulo_asiento     INT          NOT NULL,
    tipo_asiento       VARCHAR(30)  NOT NULL,
    filas              INT          NOT NULL,
    asientos_izquierda INT          NOT NULL,
    asientos_derecha   INT          NOT NULL,
    capacidad          INT          NOT NULL,
    incluye            VARCHAR(255) NOT NULL,
    descripcion        VARCHAR(255) NULL,
    foto               VARCHAR(120) NULL,
    activo             BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_servicio_nombre (nombre)
) ENGINE = InnoDB;

CREATE TABLE ruta (
    id                  BIGINT     NOT NULL AUTO_INCREMENT,
    codigo              VARCHAR(7) NOT NULL,
    terminal_origen_id  BIGINT     NOT NULL,
    terminal_destino_id BIGINT     NOT NULL,
    distancia_km        INT        NOT NULL,
    activo              BOOLEAN    NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ruta_codigo (codigo),
    UNIQUE KEY uk_ruta_tramo (terminal_origen_id, terminal_destino_id),
    CONSTRAINT fk_ruta_origen FOREIGN KEY (terminal_origen_id) REFERENCES terminal (id),
    CONSTRAINT fk_ruta_destino FOREIGN KEY (terminal_destino_id) REFERENCES terminal (id),
    CONSTRAINT ck_ruta_terminales CHECK (terminal_origen_id <> terminal_destino_id)
) ENGINE = InnoDB;

CREATE TABLE tarifa (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    ruta_id          BIGINT        NOT NULL,
    servicio_id      BIGINT        NOT NULL,
    precio           DECIMAL(10,2) NOT NULL,
    duracion_minutos INT           NOT NULL,
    actualizado_en   DATETIME      NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tarifa_ruta_servicio (ruta_id, servicio_id),
    CONSTRAINT fk_tarifa_ruta FOREIGN KEY (ruta_id) REFERENCES ruta (id),
    CONSTRAINT fk_tarifa_servicio FOREIGN KEY (servicio_id) REFERENCES servicio (id),
    CONSTRAINT ck_tarifa_precio CHECK (precio > 0)
) ENGINE = InnoDB;

CREATE TABLE bus (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    placa       VARCHAR(7)  NOT NULL,
    servicio_id BIGINT      NOT NULL,
    marca       VARCHAR(40) NOT NULL,
    modelo      VARCHAR(40) NOT NULL,
    anio        INT         NOT NULL,
    estado      VARCHAR(15) NOT NULL,
    activo      BOOLEAN     NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_bus_placa (placa),
    CONSTRAINT fk_bus_servicio FOREIGN KEY (servicio_id) REFERENCES servicio (id)
) ENGINE = InnoDB;

CREATE TABLE chofer (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    dni                VARCHAR(8)  NOT NULL,
    nombres            VARCHAR(80) NOT NULL,
    apellidos          VARCHAR(80) NOT NULL,
    licencia_categoria VARCHAR(6)  NOT NULL,
    licencia_vence     DATE        NOT NULL,
    celular            VARCHAR(9)  NOT NULL,
    activo             BOOLEAN     NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_chofer_dni (dni)
) ENGINE = InnoDB;

CREATE TABLE viaje (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    ruta_id               BIGINT       NOT NULL,
    servicio_id           BIGINT       NOT NULL,
    bus_id                BIGINT       NOT NULL,
    chofer_principal_id   BIGINT       NOT NULL,
    chofer_relevo_id      BIGINT       NOT NULL,
    salida                DATETIME     NOT NULL,
    llegada               DATETIME     NOT NULL,
    estado                VARCHAR(15)  NOT NULL,
    salida_original       DATETIME     NULL,
    motivo_reprogramacion VARCHAR(200) NULL,
    reprogramado_por      BIGINT       NULL,
    reprogramado_en       DATETIME     NULL,
    salida_real           DATETIME     NULL,
    salida_registrada_por BIGINT       NULL,
    creado_por            BIGINT       NOT NULL,
    creado_en             DATETIME     NOT NULL,
    PRIMARY KEY (id),
    KEY ix_viaje_salida (salida),
    KEY ix_viaje_ruta_salida (ruta_id, salida),
    KEY ix_viaje_bus_salida (bus_id, salida),
    KEY ix_viaje_principal_salida (chofer_principal_id, salida),
    KEY ix_viaje_relevo_salida (chofer_relevo_id, salida),
    CONSTRAINT fk_viaje_ruta FOREIGN KEY (ruta_id) REFERENCES ruta (id),
    CONSTRAINT fk_viaje_servicio FOREIGN KEY (servicio_id) REFERENCES servicio (id),
    CONSTRAINT fk_viaje_bus FOREIGN KEY (bus_id) REFERENCES bus (id),
    CONSTRAINT fk_viaje_principal FOREIGN KEY (chofer_principal_id) REFERENCES chofer (id),
    CONSTRAINT fk_viaje_relevo FOREIGN KEY (chofer_relevo_id) REFERENCES chofer (id),
    CONSTRAINT fk_viaje_reprogramado FOREIGN KEY (reprogramado_por) REFERENCES usuario (id),
    CONSTRAINT fk_viaje_salida_registrada FOREIGN KEY (salida_registrada_por) REFERENCES usuario (id),
    CONSTRAINT fk_viaje_creado FOREIGN KEY (creado_por) REFERENCES usuario (id),
    CONSTRAINT ck_viaje_choferes CHECK (chofer_principal_id <> chofer_relevo_id)
) ENGINE = InnoDB;

CREATE TABLE reserva_temporal (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    viaje_id       BIGINT      NOT NULL,
    numero_asiento INT         NOT NULL,
    token_sesion   VARCHAR(64) NOT NULL,
    expira_en      DATETIME    NOT NULL,
    creado_en      DATETIME    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_reserva_asiento (viaje_id, numero_asiento),
    KEY ix_reserva_expira (expira_en),
    CONSTRAINT fk_reserva_viaje FOREIGN KEY (viaje_id) REFERENCES viaje (id)
) ENGINE = InnoDB;

CREATE TABLE venta (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    codigo            VARCHAR(16)   NOT NULL,
    viaje_id          BIGINT        NOT NULL,
    usuario_id        BIGINT        NULL,
    correo_contacto   VARCHAR(120)  NOT NULL,
    celular_contacto  VARCHAR(9)    NOT NULL,
    metodo_pago       VARCHAR(15)   NOT NULL,
    cantidad_pasajes  INT           NOT NULL,
    total             DECIMAL(10,2) NOT NULL,
    fecha             DATETIME      NOT NULL,
    correo_enviado_en DATETIME      NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_venta_codigo (codigo),
    KEY ix_venta_fecha (fecha),
    KEY ix_venta_correo (correo_contacto),
    CONSTRAINT fk_venta_viaje FOREIGN KEY (viaje_id) REFERENCES viaje (id),
    CONSTRAINT fk_venta_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
) ENGINE = InnoDB;

CREATE TABLE boleto (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    venta_id         BIGINT        NOT NULL,
    viaje_id         BIGINT        NOT NULL,
    numero_asiento   INT           NOT NULL,
    codigo           VARCHAR(19)   NOT NULL,
    tipo_documento   VARCHAR(20)   NOT NULL,
    numero_documento VARCHAR(12)   NOT NULL,
    nombres          VARCHAR(80)   NOT NULL,
    apellidos        VARCHAR(80)   NOT NULL,
    precio           DECIMAL(10,2) NOT NULL,
    estado_embarque  VARCHAR(10)   NOT NULL,
    marcado_por      BIGINT        NULL,
    marcado_en       DATETIME      NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_boleto_asiento (viaje_id, numero_asiento),
    UNIQUE KEY uk_boleto_codigo (codigo),
    KEY ix_boleto_documento (numero_documento),
    CONSTRAINT fk_boleto_venta FOREIGN KEY (venta_id) REFERENCES venta (id),
    CONSTRAINT fk_boleto_viaje FOREIGN KEY (viaje_id) REFERENCES viaje (id),
    CONSTRAINT fk_boleto_marcado FOREIGN KEY (marcado_por) REFERENCES usuario (id)
) ENGINE = InnoDB;

CREATE TABLE comprobante (
    id                     BIGINT        NOT NULL AUTO_INCREMENT,
    venta_id               BIGINT        NOT NULL,
    tipo                   VARCHAR(7)    NOT NULL,
    serie                  VARCHAR(4)    NOT NULL,
    numero                 INT           NOT NULL,
    tipo_documento_cliente VARCHAR(4)    NOT NULL,
    documento_cliente      VARCHAR(12)   NOT NULL,
    nombre_cliente         VARCHAR(150)  NOT NULL,
    direccion_fiscal       VARCHAR(200)  NULL,
    subtotal               DECIMAL(10,2) NOT NULL,
    igv                    DECIMAL(10,2) NOT NULL,
    total                  DECIMAL(10,2) NOT NULL,
    emitido_en             DATETIME      NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_comprobante_venta (venta_id),
    UNIQUE KEY uk_comprobante_numero (serie, numero),
    CONSTRAINT fk_comprobante_venta FOREIGN KEY (venta_id) REFERENCES venta (id)
) ENGINE = InnoDB;

CREATE TABLE correlativo (
    clave        VARCHAR(20) NOT NULL,
    ultimo_valor INT         NOT NULL,
    PRIMARY KEY (clave)
) ENGINE = InnoDB;
