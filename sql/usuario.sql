-- ============================================================
-- Tabla de usuarios para el login.
-- Ejecutar SOLO esto si ya tienes la base "fundacion" con datos
-- (no borra nada). Usuario por defecto: admin / admin123
-- ============================================================
USE fundacion;

CREATE TABLE IF NOT EXISTS usuario (
  usuario    VARCHAR(30) NOT NULL,
  clave_hash CHAR(64)    NOT NULL,  -- SHA-256 de la clave (nunca se guarda en texto plano)
  nombre     VARCHAR(60) NOT NULL,
  PRIMARY KEY (usuario)
);

INSERT IGNORE INTO usuario (usuario, clave_hash, nombre)
VALUES ('admin', SHA2('admin123', 256), 'Administrador');
