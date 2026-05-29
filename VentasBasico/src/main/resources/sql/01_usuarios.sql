-- Base: db_ventas_basico
-- Si solo ves "producto" en phpMyAdmin: pulsa F5 o "Actualizar" en el árbol;
-- Hibernate (hbm2ddl.auto=update) crea "usuarios" al arrancar la app.

USE db_ventas_basico;

CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    estado BIT NOT NULL DEFAULT b'1'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Contraseña en texto plano NO sirve con la app (solo BCrypt).
-- Opción A: borra filas de usuarios, reinicia Tomcat y deja que BootstrapUsuarioListener cree admin/123456.
-- Opción B: genera hash en Java: PasswordUtil.hash("123456") y sustituye abajo.

-- Ejemplo (reemplaza EL_HASH por el resultado de PasswordUtil.hash("123456")):
-- INSERT INTO usuarios (username, password, estado) VALUES ('admin', 'EL_HASH', 1);
