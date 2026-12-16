-- =====================================================================
-- ElectroTech - Base de datos (MySQL)
-- =====================================================================

DROP DATABASE IF EXISTS electrotech;
CREATE DATABASE electrotech CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE electrotech;

CREATE TABLE tipo_producto (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_producto PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_producto_descripcion UNIQUE (descripcion)
);

-- Estados del producto; el id respeta el orden: En Stock -> Reservado -> Vendido
CREATE TABLE estado_producto (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_estado_producto PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_producto_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
    rut              VARCHAR(10)   NOT NULL,   -- normalizado: 12345678-5
    nombre_completo  VARCHAR(120)  NOT NULL,
    region           VARCHAR(60)   NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

-- ---------------------------------------------------------------------

CREATE TABLE producto (
    codigo             CHAR(6)        NOT NULL,   -- AAA111
    id_tipo            INT            NOT NULL,
    id_estado          INT            NOT NULL,
    rut_cliente        VARCHAR(10)    NULL,
    marca              VARCHAR(60)    NOT NULL,
    modelo             VARCHAR(60)    NOT NULL,
    precio_base        DECIMAL(12,2)  NOT NULL,
    memoria_ram        INT            NULL,
    procesador         VARCHAR(20)    NULL,
    pulgadas           INT            NULL,
    panel              VARCHAR(3)     NULL,
    almacenamiento     INT            NULL,
    sistema_operativo  VARCHAR(10)    NULL,
    CONSTRAINT pk_producto PRIMARY KEY (codigo),
    CONSTRAINT fk_producto_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_producto (id_tipo),
    CONSTRAINT fk_producto_estado FOREIGN KEY (id_estado) REFERENCES estado_producto (id_estado),
    CONSTRAINT fk_producto_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut)
);

-- =====================================================================
-- Datos iniciales
-- =====================================================================

-- Catálogos (necesarios para que la aplicación funcione)
INSERT INTO tipo_producto (id_tipo, descripcion) VALUES (1, 'Laptop'), (2, 'Monitor'), (3, 'Smartphone');
INSERT INTO estado_producto (id_estado, descripcion) VALUES (1, 'En Stock'), (2, 'Reservado'), (3, 'Vendido');

-- 1) Clientes (RUT con dígito verificador válido)
INSERT INTO cliente (rut, nombre_completo, region) VALUES
    ('12345678-5', 'María Fernanda Soto Rojas', 'Metropolitana de Santiago'),
    ('18765432-7', 'Javier Andrés Pérez Muñoz', 'Valparaíso');

-- 2) Laptop Reservado por el cliente 12345678-5
--    Precio final: 450.000 + 40.000 (RAM 32 GB) + 30.000 (AMD Ryzen 7) = 520.000
INSERT INTO producto (codigo, id_tipo, id_estado, rut_cliente, marca, modelo, precio_base, memoria_ram, procesador)
VALUES ('LAP101', 1, 2, '12345678-5', 'Lenovo', 'IdeaPad 5', 450000, 32, 'AMD Ryzen 7');

-- 3) Monitor Vendido al cliente 12345678-5 
--    Precio final: 180.000 + 80.000 (27" = 8 pulgadas sobre 19) + 30.000 (IPS) = 290.000
INSERT INTO producto (codigo, id_tipo, id_estado, rut_cliente, marca, modelo, precio_base, pulgadas, panel)
VALUES ('MON301', 2, 3, '12345678-5', 'Samsung', 'Odyssey G5', 180000, 27, 'IPS');

-- 4) Smartphone En Stock, aún sin cliente
--    Precio final: 650.000 + 25.000 (256 GB) + 15.000 (iOS) = 690.000
INSERT INTO producto (codigo, id_tipo, id_estado, rut_cliente, marca, modelo, precio_base, almacenamiento, sistema_operativo)
VALUES ('PHO502', 3, 1, NULL, 'Apple', 'iPhone 14', 650000, 256, 'iOS');
