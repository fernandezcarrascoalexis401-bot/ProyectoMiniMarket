CREATE SCHEMA IF NOT EXISTS auth_schema;

CREATE TABLE IF NOT EXISTS auth_schema.rol (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(32) NOT NULL UNIQUE,
    descripcion TEXT
);

CREATE TABLE IF NOT EXISTS auth_schema.usuario (
    id SERIAL PRIMARY KEY,
    id_rol BIGINT REFERENCES auth_schema.rol(id) ON DELETE SET NULL,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nombres VARCHAR(64) NOT NULL,
    apellidos VARCHAR(64) NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_username ON auth_schema.usuario(username);
CREATE SCHEMA IF NOT EXISTS cliente_schema;

CREATE TABLE IF NOT EXISTS cliente_schema.cliente (
    id SERIAL PRIMARY KEY,
    dni CHAR(8) NOT NULL UNIQUE,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    correo VARCHAR(100) UNIQUE,
    telefono VARCHAR(15),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cliente_dni ON cliente_schema.cliente(dni);
CREATE SCHEMA IF NOT EXISTS producto_schema;

CREATE TABLE IF NOT EXISTS producto_schema.categoria (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(64) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS producto_schema.producto (
    id SERIAL PRIMARY KEY,
    id_categoria BIGINT REFERENCES producto_schema.categoria(id) ON DELETE SET NULL,
    codigo_barras VARCHAR(64) NOT NULL UNIQUE,
    nombre VARCHAR(64) NOT NULL,
    precio_compra DECIMAL(10,2) NOT NULL,
    precio_venta DECIMAL(10,2) NOT NULL,
    url_imagen VARCHAR(255),
    activo BOOLEAN DEFAULT TRUE
);

CREATE INDEX idx_nombre_producto ON producto_schema.producto(nombre);

CREATE TABLE IF NOT EXISTS producto_schema.stock (
    id SERIAL PRIMARY KEY,
    id_producto BIGINT NOT NULL UNIQUE
        REFERENCES producto_schema.producto(id) ON DELETE CASCADE,
    cantidad INT NOT NULL DEFAULT 0,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS producto_schema.producto_daniado (
    id SERIAL PRIMARY KEY,
    id_producto BIGINT REFERENCES producto_schema.producto(id) ON DELETE CASCADE,
    id_usuario_admin BIGINT NOT NULL,
    cantidad INT NOT NULL,
    justificacion TEXT,
    fecha_reporte TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE SCHEMA IF NOT EXISTS venta_schema;

CREATE TABLE IF NOT EXISTS venta_schema.venta (
    id SERIAL PRIMARY KEY,
    id_cliente BIGINT REFERENCES cliente_schema.cliente(id),
    id_usuario_vendedor BIGINT NOT NULL,
    fecha_venta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    metodo_pago VARCHAR(32) NOT NULL,
    codigo_validacion VARCHAR(64),
    total DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS venta_schema.detalle_venta (
    id SERIAL PRIMARY KEY,
    id_venta BIGINT REFERENCES venta_schema.venta(id) ON DELETE CASCADE,
    id_producto BIGINT REFERENCES producto_schema.producto(id) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL
);