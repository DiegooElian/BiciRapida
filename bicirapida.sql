CREATE DATABASE IF NOT EXISTS bicirapida_db;
USE bicirapida_db;

CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE equipo (
    codigo VARCHAR(7) PRIMARY KEY,
    tipo_equipo VARCHAR(15) NOT NULL,
    modelo VARCHAR(100) NOT NULL,
    peso_kg DECIMAL(5,2) NOT NULL,
    tarifa_base_jornada DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Disponible',
    id_cliente INT NOT NULL,
    cantidad_cambios INT NULL,
    tipo_freno VARCHAR(20) NULL,
    autonomia_km INT NULL,
    potencia_watts INT NULL,
    CONSTRAINT fk_equipo_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
);