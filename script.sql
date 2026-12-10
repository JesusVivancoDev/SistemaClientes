CREATE DATABASE bd_comercial;
USE bd_comercial;

CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(8) NOT NULL UNIQUE,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo VARCHAR(100),
    direccion VARCHAR(150) NOT NULL,
    estado BOOLEAN DEFAULT TRUE
);
