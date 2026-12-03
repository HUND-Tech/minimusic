-- =====================================================================
-- MiniMusic RCRDS - Script DDL + DML para PostgreSQL / YugabyteDB (YSQL) / Supabase
-- Segundo avance: migracion del modelo E-R (MySQL) a una base de datos en la nube.
--
-- Cambios respecto al primer avance:
--   * Tipos adaptados a PostgreSQL: AUTO_INCREMENT -> SERIAL, YEAR -> SMALLINT,
--     TINYINT(1) -> BOOLEAN, DATETIME -> TIMESTAMP.
--   * persona.email   : necesario para las notificaciones por correo (SMTP Gmail).
--   * demo.portada_link: URL de la imagen de portada del demo.
--   * Nueva tabla archivo: guarda en BYTEA los audios (.mp3), portadas y contratos PDF.
--     demo.dir_link, demo.portada_link y contrato.url_contrato_* apuntan a
--     /api/archivos/{id}, el endpoint que devuelve el archivo.
--   * login_sys.password_h guarda el hash SHA-256 (hexadecimal) de la contrasena.
-- =====================================================================

DROP TABLE IF EXISTS artist_approved CASCADE;
DROP TABLE IF EXISTS logs_estado CASCADE;
DROP TABLE IF EXISTS contrato CASCADE;
DROP TABLE IF EXISTS demo CASCADE;
DROP TABLE IF EXISTS archivo CASCADE;
DROP TABLE IF EXISTS login_sys CASCADE;
DROP TABLE IF EXISTS persona CASCADE;
DROP TABLE IF EXISTS direccion CASCADE;
DROP TABLE IF EXISTS estado CASCADE;
DROP TABLE IF EXISTS rol CASCADE;
DROP TABLE IF EXISTS genero CASCADE;

-- =====================================================================
-- 1. CATALOGOS
-- =====================================================================

CREATE TABLE genero (
    id_genero     SERIAL      PRIMARY KEY,
    nombre_genero VARCHAR(60) NOT NULL,
    CONSTRAINT uq_genero UNIQUE (nombre_genero)
);

CREATE TABLE rol (
    id_rol     SERIAL      PRIMARY KEY,
    nombre_rol VARCHAR(60) NOT NULL,
    CONSTRAINT uq_rol UNIQUE (nombre_rol)
);

CREATE TABLE estado (
    id_estado     SERIAL      PRIMARY KEY,
    nombre_estado VARCHAR(60) NOT NULL,
    CONSTRAINT uq_estado UNIQUE (nombre_estado)
);

-- =====================================================================
-- 2. DIRECCION
-- =====================================================================

CREATE TABLE direccion (
    id_dir            SERIAL       PRIMARY KEY,
    linea_direccion_1 VARCHAR(150) NOT NULL,
    linea_direccion_2 VARCHAR(150),
    codigo_postal     VARCHAR(20)  NOT NULL,
    ciudad_localidad  VARCHAR(100) NOT NULL,
    codigo_pais_iso   CHAR(2)      NOT NULL,
    referencias       VARCHAR(255)
);

-- =====================================================================
-- 3. PERSONA (artista o personal del sello)
-- =====================================================================

CREATE TABLE persona (
    id_persona  SERIAL       PRIMARY KEY,
    nombre      VARCHAR(80)  NOT NULL,
    apellido_p  VARCHAR(80)  NOT NULL,
    apellido_m  VARCHAR(80),
    nombre_arts VARCHAR(100),
    email       VARCHAR(120) NOT NULL,
    telefono    VARCHAR(20),
    tel_code    VARCHAR(6),
    id_dir      INTEGER,
    id_rol      INTEGER      NOT NULL,
    CONSTRAINT uq_persona_email UNIQUE (email),
    CONSTRAINT fk_persona_dir FOREIGN KEY (id_dir) REFERENCES direccion (id_dir)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_persona_rol FOREIGN KEY (id_rol) REFERENCES rol (id_rol)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- =====================================================================
-- 4. LOGIN_SYS (relacion 1:1 con persona)
-- =====================================================================

CREATE TABLE login_sys (
    id_login   SERIAL       PRIMARY KEY,
    usuario    VARCHAR(60)  NOT NULL,
    password_h VARCHAR(255) NOT NULL,
    id_persona INTEGER      NOT NULL,
    CONSTRAINT uq_login_usuario UNIQUE (usuario),
    CONSTRAINT uq_login_persona UNIQUE (id_persona),
    CONSTRAINT fk_login_persona FOREIGN KEY (id_persona) REFERENCES persona (id_persona)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- =====================================================================
-- 5. ARCHIVO (binarios: audio, portada, contrato)
-- =====================================================================

CREATE TABLE archivo (
    id_archivo      SERIAL       PRIMARY KEY,
    nombre_original VARCHAR(255) NOT NULL,
    tipo_mime       VARCHAR(100) NOT NULL,
    tamanio_bytes   BIGINT       NOT NULL,
    categoria       VARCHAR(20)  NOT NULL,
    datos           BYTEA        NOT NULL,
    fecha_subida    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_archivo_categoria CHECK (categoria IN ('AUDIO', 'PORTADA', 'CONTRATO', 'OTRO'))
);

-- =====================================================================
-- 6. DEMO (el estado actual se deriva del ultimo registro de logs_estado)
-- =====================================================================

CREATE TABLE demo (
    id_demo       SERIAL       PRIMARY KEY,
    nombre_demo   VARCHAR(150) NOT NULL,
    album         VARCHAR(150),
    n_pista       SMALLINT,
    n_disco       SMALLINT,
    anio          SMALLINT     NOT NULL,
    fecha_subida  DATE         NOT NULL,
    bpm           SMALLINT,
    dir_link      VARCHAR(255) NOT NULL,
    portada_link  VARCHAR(255),
    compartir_y_n BOOLEAN      NOT NULL DEFAULT FALSE,
    id_genero     INTEGER      NOT NULL,
    id_persona    INTEGER      NOT NULL,
    CONSTRAINT fk_demo_genero FOREIGN KEY (id_genero) REFERENCES genero (id_genero)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_demo_persona FOREIGN KEY (id_persona) REFERENCES persona (id_persona)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_bpm CHECK (bpm > 0),
    CONSTRAINT chk_pista CHECK (n_pista > 0),
    CONSTRAINT chk_disco CHECK (n_disco > 0),
    CONSTRAINT chk_anio CHECK (anio BETWEEN 1900 AND 2100)
);

-- =====================================================================
-- 7. CONTRATO (1:1 con demo)
-- =====================================================================

CREATE TABLE contrato (
    id_contrato    SERIAL       PRIMARY KEY,
    url_contrato_g VARCHAR(255) NOT NULL,
    url_contrato_f VARCHAR(255),
    id_demo        INTEGER      NOT NULL,
    CONSTRAINT uq_contrato_demo UNIQUE (id_demo),
    CONSTRAINT fk_contrato_demo FOREIGN KEY (id_demo) REFERENCES demo (id_demo)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- =====================================================================
-- 8. LOGS_ESTADO (bitacora: unica fuente de verdad del estado actual)
-- =====================================================================

CREATE TABLE logs_estado (
    id_log        SERIAL       PRIMARY KEY,
    fecha_cambio  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observaciones VARCHAR(500),
    id_demo       INTEGER      NOT NULL,
    id_persona    INTEGER      NOT NULL,
    id_estado     INTEGER      NOT NULL,
    CONSTRAINT fk_log_demo FOREIGN KEY (id_demo) REFERENCES demo (id_demo)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_log_persona FOREIGN KEY (id_persona) REFERENCES persona (id_persona)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_log_estado FOREIGN KEY (id_estado) REFERENCES estado (id_estado)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE INDEX idx_logs_demo_fecha ON logs_estado (id_demo, fecha_cambio);

-- =====================================================================
-- 9. ARTIST_APPROVED (autorizacion formal del artista)
-- =====================================================================

CREATE TABLE artist_approved (
    id_artist_appr SERIAL  PRIMARY KEY,
    fecha_autoriz  DATE    NOT NULL,
    yes_no         BOOLEAN NOT NULL DEFAULT FALSE,
    id_demo        INTEGER NOT NULL,
    id_persona     INTEGER NOT NULL,
    CONSTRAINT uq_appr_demo UNIQUE (id_demo),
    CONSTRAINT fk_appr_demo FOREIGN KEY (id_demo) REFERENCES demo (id_demo)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_appr_persona FOREIGN KEY (id_persona) REFERENCES persona (id_persona)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- =====================================================================
-- POBLADO DE DATOS (DML)
-- =====================================================================

INSERT INTO genero (nombre_genero) VALUES
('Pop'), ('Rock'), ('Hip-Hop'), ('Electronica'), ('Jazz');

INSERT INTO rol (nombre_rol) VALUES
('Artista'), ('Evaluador A&R'), ('Administrador');

INSERT INTO estado (nombre_estado) VALUES
('Pendiente'), ('En revision'), ('Aprobado'), ('Rechazado');

INSERT INTO direccion (linea_direccion_1, linea_direccion_2, codigo_postal, ciudad_localidad, codigo_pais_iso, referencias) VALUES
('Av. Insurgentes Sur 1234', 'Piso 3',   '06600', 'Ciudad de Mexico', 'MX', 'Edificio azul'),
('Calle Corrientes 456',     NULL,       'C1043', 'Buenos Aires',     'AR', 'Frente al parque'),
('Providencia 789',          'Depto 12', '7500',  'Santiago',         'CL', NULL),
('Av. Reforma 100',          NULL,       '06600', 'Ciudad de Mexico', 'MX', 'Torre norte');

-- Los correos son de ejemplo: cambialos por cuentas reales para recibir las notificaciones.
INSERT INTO persona (nombre, apellido_p, apellido_m, nombre_arts, email, telefono, tel_code, id_dir, id_rol) VALUES
('Renata',   'Ibarra',        'Solis',   'Nova Ray',        'nova.ray@example.com',        '3312345678', '+52', 1, 1),
('Emiliano', 'Cortes',        'Vega',    'Kilo Beats',      'kilo.beats@example.com',      '5523456789', '+52', 4, 1),
('Sofia',    'Rios',          'Mendoza', 'The Velvet Owls', 'velvet.owls@example.com',     '5491123456', '+54', 2, 1),
('Diego',    'Marroquin',     'Alva',    NULL,              'diego.marroquin@example.com', '5598765432', '+52', 4, 2),
('Fernanda', 'Ochoa',         'Leyva',   NULL,              'fernanda.ochoa@example.com',  '5512345678', '+52', 4, 2),
('Carlos',   'Administrador', 'Lopez',   NULL,              'admin.carlos@example.com',    '5500000001', '+52', 4, 3);

-- Hash SHA-256 (hex) de: pass1234, pass5678, pass9012, eval1234, eval5678, admin000
-- Equivale a encode(sha256('pass1234'::bytea), 'hex') en PostgreSQL.
INSERT INTO login_sys (usuario, password_h, id_persona) VALUES
('nova.ray',        'bd94dcda26fccb4e68d6a31f9b5aac0b571ae266d822620e901ef7ebe3a11d4f', 1),
('kilo.beats',      'e8fa823a76f3aaf7068fd2068ba81d1fcb3b680bd854276ddc42d6139754240b', 2),
('velvet.owls',     '9122bac9877a33812b6dfb843b05ae512a0e05e48a007c1d4d1bcd1b03a96968', 3),
('diego.marroquin', '47fedd5e6f50f23c060cde9eed9e6c5e4ce0c0ff5db343d8549be00132b7449d', 4),
('fernanda.ochoa',  '995cf6cb6aae029bb5567afb886ebbe0ac7a4cebe060ff6fb4738e6ee59163db', 5),
('admin.carlos',    'acc505a1a9d9d3cfd7a9f2cc7237dc77a25aafc74502bcef541a79b3192e9fb3', 6);

-- Demos de prueba: sus rutas de audio son simbolicas (no hay binario cargado).
-- Los demos subidos desde la API guardan el audio en la tabla archivo.
INSERT INTO demo (nombre_demo, album, n_pista, n_disco, anio, fecha_subida, bpm, dir_link, compartir_y_n, id_genero, id_persona) VALUES
('Luz de Neon',      'Neon EP',      1, 1, 2026, '2026-05-01', 120, '/demos/luz_neon.mp3',       TRUE,  1, 1),
('Concreto y Fuego', 'Urbano Vol.1', 1, 1, 2026, '2026-05-03',  95, '/demos/concreto.mp3',       FALSE, 3, 2),
('Noches sin Ti',    'Acoustic',     2, 1, 2026, '2026-05-06', 110, '/demos/noches_sin_ti.mp3',  TRUE,  2, 3),
('Pulso Digital',    NULL,           1, 1, 2026, '2026-05-09', 140, '/demos/pulso_digital.mp3',  FALSE, 4, 1),
('Eco de Verano',    'Verano EP',    1, 1, 2026, '2026-05-11', 105, '/demos/eco_verano.mp3',     TRUE,  2, 2);

INSERT INTO logs_estado (fecha_cambio, observaciones, id_demo, id_persona, id_estado) VALUES
('2026-05-01 09:00:00', 'Demo recibido, en espera de asignacion',  1, 6, 1),
('2026-05-02 10:00:00', 'Asignado a evaluador Diego',              1, 4, 2),
('2026-05-04 15:30:00', 'Excelente produccion, se aprueba',        1, 4, 3),
('2026-05-03 09:00:00', 'Demo recibido',                           2, 6, 1),
('2026-05-05 11:00:00', 'Buen flow, aprobado con observaciones',   2, 4, 3),
('2026-05-06 09:00:00', 'Demo recibido',                           3, 6, 1),
('2026-05-08 14:00:00', 'En revision por Fernanda',                3, 5, 2),
('2026-05-09 09:00:00', 'Demo recibido',                           4, 6, 1),
('2026-05-10 16:00:00', 'Produccion insuficiente para el mercado', 4, 5, 4),
('2026-05-11 09:00:00', 'Demo recibido, en espera de asignacion',  5, 6, 1);

INSERT INTO contrato (url_contrato_g, url_contrato_f, id_demo) VALUES
('/contratos/generados/contrato_demo1.pdf', '/contratos/firmados/contrato_demo1_firmado.pdf', 1),
('/contratos/generados/contrato_demo2.pdf', NULL,                                              2);

-- La autorizacion la registra el propio artista del demo.
INSERT INTO artist_approved (fecha_autoriz, yes_no, id_demo, id_persona) VALUES
('2026-05-05', TRUE,  1, 1),
('2026-05-06', TRUE,  2, 2),
('2026-05-08', FALSE, 3, 3);

-- =====================================================================
-- CONSULTAS DE VALIDACION (comentadas para que el script se pueda ejecutar
-- tambien desde la aplicacion; descomentalas en la consola SQL de la nube)
-- =====================================================================
-- 1. Estado actual de cada demo
-- SELECT d.id_demo, d.nombre_demo, p.nombre_arts AS artista, g.nombre_genero AS genero,
--        e.nombre_estado AS estado_actual, l.fecha_cambio AS ultima_actualizacion
-- FROM demo d
-- JOIN persona p     ON d.id_persona = p.id_persona
-- JOIN genero g      ON d.id_genero  = g.id_genero
-- JOIN logs_estado l ON l.id_demo    = d.id_demo
-- JOIN estado e      ON l.id_estado  = e.id_estado
-- WHERE l.fecha_cambio = (SELECT MAX(l2.fecha_cambio) FROM logs_estado l2 WHERE l2.id_demo = d.id_demo)
-- ORDER BY d.id_demo;
--
-- 2. Conteo de demos por estado actual
-- SELECT e.nombre_estado, COUNT(*) AS total
-- FROM logs_estado l JOIN estado e ON l.id_estado = e.id_estado
-- WHERE l.fecha_cambio = (SELECT MAX(l2.fecha_cambio) FROM logs_estado l2 WHERE l2.id_demo = l.id_demo)
-- GROUP BY e.nombre_estado;
