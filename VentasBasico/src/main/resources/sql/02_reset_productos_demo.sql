-- Resetea el catálogo de demo para que el inventario quede coherente.
-- Ejecuta esto solo si quieres reemplazar los productos actuales por el catálogo básico.

USE db_ventas_basico;

DELETE FROM producto;
ALTER TABLE producto AUTO_INCREMENT = 1;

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
