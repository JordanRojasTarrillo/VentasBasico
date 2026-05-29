-- Base: db_ventas_basico (ajusta el nombre si usas otro esquema)
-- Tabla JPA: producto (nombre, precio, stock, imagen). id es AUTO_INCREMENT.

USE db_ventas_basico;

-- 10 productos básicos con precios modestos para que el inventario sea más realista.
INSERT INTO producto (nombre, precio, stock, imagen) VALUES
('Arroz extra 1 kg', 6.50, 40, NULL),
('Azúcar rubia 1 kg', 4.80, 35, NULL),
('Aceite vegetal 1 L', 9.90, 24, NULL),
('Leche evaporada 400 ml', 3.20, 48, NULL),
('Atún en lata', 5.60, 30, NULL),
('Fideos spaghetti 500 g', 3.10, 50, NULL),
('Jabón de tocador', 2.40, 60, NULL),
('Detergente 1 kg', 12.90, 18, NULL),
('Papel higiénico pack x4', 8.50, 22, NULL),
('Galletas surtidas', 4.30, 28, NULL);

-- Si ya tenías productos cargados, puedes actualizar por id o nombre.
-- Ejemplo:
-- UPDATE producto SET imagen = NULL WHERE imagen IS NOT NULL;

-- Usuario admin (123456) con BCrypt compatible con jBCrypt:
-- Si la tabla usuarios está vacía, al arrancar Tomcat BootstrapUsuarioListener crea admin automáticamente.
-- Para insertar a mano, genera el hash en Java con PasswordUtil.hash("123456") y ejecuta:
-- INSERT INTO usuarios (username, password, estado) VALUES ('admin', 'PEGAR_HASH_AQUI', 1);
