-- =====================================================================
-- Base de datos: cooperativa_agraria
-- Proyecto: Sistema de trazabilidad de cosechas para una cooperativa agraria de Piura
-- SGBD: MySQL 8.x
-- Uso: ejecutar este script completo una vez (MySQL Workbench: File > Open SQL Script > Execute).
-- La aplicación Java se conecta a esta base mediante JDBC (ver db.properties en la carpeta del proyecto).
-- =====================================================================
CREATE DATABASE IF NOT EXISTS cooperativa_agraria
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE cooperativa_agraria;

CREATE TABLE productor (
    dni       CHAR(8)      NOT NULL,
    nombre    VARCHAR(60)  NOT NULL,
    distrito  VARCHAR(40)  NOT NULL,
    CONSTRAINT pk_productor PRIMARY KEY (dni),
    CONSTRAINT ck_productor_dni CHECK (dni REGEXP '^[0-9]{8}$')
) ENGINE = InnoDB;

CREATE TABLE despacho (
    id_despacho  INT          NOT NULL AUTO_INCREMENT,
    fecha        DATE         NOT NULL,
    destino      VARCHAR(60)  NOT NULL,
    CONSTRAINT pk_despacho PRIMARY KEY (id_despacho)
) ENGINE = InnoDB;

CREATE TABLE lote (
    codigo           VARCHAR(10)    NOT NULL,
    dni_productor    CHAR(8)        NOT NULL,
    producto         VARCHAR(10)    NOT NULL,
    fecha_cosecha    DATE           NOT NULL,
    peso_kg          DECIMAL(9,2)   NOT NULL,
    organico         BOOLEAN        NOT NULL DEFAULT FALSE,
    estado           VARCHAR(10)    NOT NULL DEFAULT 'RECIBIDO',
    variedad         VARCHAR(20)    NULL,
    calibre          VARCHAR(10)    NULL,
    grado_maduracion TINYINT        NULL,
    id_despacho      INT            NULL,
    CONSTRAINT pk_lote PRIMARY KEY (codigo),
    CONSTRAINT fk_lote_productor FOREIGN KEY (dni_productor) REFERENCES productor (dni),
    CONSTRAINT fk_lote_despacho FOREIGN KEY (id_despacho) REFERENCES despacho (id_despacho),
    CONSTRAINT ck_lote_peso CHECK (peso_kg > 0 AND peso_kg <= 100000),
    CONSTRAINT ck_lote_producto CHECK (producto IN ('MANGO', 'LIMON', 'BANANO')),
    CONSTRAINT ck_lote_estado CHECK (estado IN ('RECIBIDO', 'DESPACHADO')),
    CONSTRAINT ck_lote_grado CHECK (grado_maduracion IS NULL OR grado_maduracion BETWEEN 1 AND 7),
    -- Solo se llena la columna de detalle que corresponde al producto del lote.
    CONSTRAINT ck_lote_detalle CHECK (
        (producto = 'MANGO'  AND variedad IN ('KENT', 'TOMMY_ATKINS', 'EDWARD', 'HADEN')
                             AND calibre IS NULL AND grado_maduracion IS NULL) OR
        (producto = 'LIMON'  AND calibre IN ('PEQUENO', 'MEDIANO', 'GRANDE')
                             AND variedad IS NULL AND grado_maduracion IS NULL) OR
        (producto = 'BANANO' AND grado_maduracion IS NOT NULL
                             AND variedad IS NULL AND calibre IS NULL)
    )
) ENGINE = InnoDB;

CREATE INDEX idx_lote_productor ON lote (dni_productor);
CREATE INDEX idx_lote_despacho  ON lote (id_despacho);
