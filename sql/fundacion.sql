-- ============================================================
-- Sistema de Gestión de una Fundación - Script de base de datos
-- Motor: MySQL 8.0.16 o superior (los CHECK requieren esa versión)
-- ============================================================

CREATE DATABASE IF NOT EXISTS fundacion
  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE fundacion;

-- Datos generales de toda persona
CREATE TABLE IF NOT EXISTS persona (
  documento VARCHAR(20)  NOT NULL,
  nombre    VARCHAR(50)  NOT NULL,
  apellido  VARCHAR(50)  NOT NULL,
  edad      INT          NOT NULL,
  direccion VARCHAR(100) NOT NULL,
  PRIMARY KEY (documento)
);

-- Empleado: persona con salario, cargo y horario
CREATE TABLE IF NOT EXISTS empleado (
  documento VARCHAR(20)   NOT NULL,
  salario   DECIMAL(12,2) NOT NULL,
  cargo     VARCHAR(50)   NOT NULL,
  horario   VARCHAR(20)   NOT NULL,
  PRIMARY KEY (documento),
  FOREIGN KEY (documento) REFERENCES persona(documento) ON DELETE CASCADE,
  CHECK (horario IN ('8-5 pm', '2-11 pm'))
);

-- Colaborador: persona con horas trabajadas en el mes (máximo 25) y meta
CREATE TABLE IF NOT EXISTS colaborador (
  documento VARCHAR(20) NOT NULL,
  horas_mes INT NOT NULL,
  meta      INT NOT NULL,
  PRIMARY KEY (documento),
  FOREIGN KEY (documento) REFERENCES persona(documento) ON DELETE CASCADE,
  CHECK (horas_mes BETWEEN 0 AND 25)
);

-- Beneficiario: persona con ayudas recibidas en el mes (máximo 5)
CREATE TABLE IF NOT EXISTS beneficiario (
  documento  VARCHAR(20) NOT NULL,
  ayudas_mes INT NOT NULL,
  PRIMARY KEY (documento),
  FOREIGN KEY (documento) REFERENCES persona(documento) ON DELETE CASCADE,
  CHECK (ayudas_mes BETWEEN 0 AND 5)
);

-- Usuarios del sistema (login). Usuario por defecto: admin / admin123
CREATE TABLE IF NOT EXISTS usuario (
  usuario    VARCHAR(30) NOT NULL,
  clave_hash CHAR(64)    NOT NULL,  -- SHA-256 de la clave (nunca se guarda en texto plano)
  nombre     VARCHAR(60) NOT NULL,
  PRIMARY KEY (usuario)
);

INSERT IGNORE INTO usuario (usuario, clave_hash, nombre)
VALUES ('admin', SHA2('admin123', 256), 'Administrador');
