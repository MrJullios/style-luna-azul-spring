-- ==========================================================
-- Style Luna Azul - Script de base de datos MySQL
-- Evidencia GA7-220501096-AA3-EV02
-- Crea la base de datos, las tablas clientes y citas,
-- y carga datos de ejemplo para las pruebas.
-- ATENCIÓN: borra las tablas si ya existen (incluida la tabla clientes de la EV01).
-- ==========================================================
CREATE DATABASE IF NOT EXISTS style_luna_azul CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE style_luna_azul;

DROP TABLE IF EXISTS citas;
DROP TABLE IF EXISTS clientes;

CREATE TABLE clientes (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    documento        VARCHAR(12)  UNIQUE,
    nombre           VARCHAR(100) NOT NULL,
    correo           VARCHAR(120) NOT NULL UNIQUE,
    telefono         VARCHAR(20),
    fecha_nacimiento DATE,
    estado           BOOLEAN DEFAULT TRUE
);

CREATE TABLE citas (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id    INT NOT NULL,
    servicio      VARCHAR(30) NOT NULL,
    precio        DECIMAL(10,0) NOT NULL,
    fecha         DATE NOT NULL,
    hora          TIME NOT NULL,
    estado        VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE',
    observaciones VARCHAR(250),
    CONSTRAINT fk_citas_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id)
);

-- Datos de ejemplo
INSERT INTO clientes (documento, nombre, correo, telefono, fecha_nacimiento, estado) VALUES
('1098765432', 'Laura Gómez Pérez',     'laura.gomez@correo.com',   '3104567890', '1995-04-12', TRUE),
('1032456789', 'Andrés Felipe Rojas',   'andres.rojas@correo.com',  '3157894561', '1988-11-03', TRUE),
('52789456',   'María Fernanda Ruiz',   'mafe.ruiz@correo.com',     '3009876543', '1979-07-25', TRUE),
('1144332211', 'Camila Ortiz Núñez',    'camila.ortiz@correo.com',  '3201234567', '2001-02-18', FALSE);

-- Citas a partir de mañana, para que sean válidas el día de la prueba
INSERT INTO citas (cliente_id, servicio, precio, fecha, hora, estado, observaciones) VALUES
(1, 'CORTE_CABELLO',    35000,  DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00', 'CONFIRMADA', 'Corte en capas'),
(2, 'MASAJE_RELAJANTE', 120000, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '15:30', 'PENDIENTE',  NULL),
(3, 'MANICURE',         25000,  DATE_ADD(CURDATE(), INTERVAL 3 DAY), '11:00', 'PENDIENTE',  'Esmalte semipermanente');
