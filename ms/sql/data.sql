INSERT INTO rol (nombre, descripcion) VALUES 
('ADMIN', 'Acceso total al sistema'),
('VENTAS', 'Acceso a interfaz de cobro'),
('SUPERVISOR', 'Validación de mercadería'),
('ALMACEN', 'Gestión de stock físico');

INSERT INTO usuario (id_rol, username, password_hash, nombres, apellidos) VALUES 
(1, 'admin_perez', 'hash_secret_123', 'Roberto', 'Pérez'), 
(2, 'cajero_ana', 'hash_secret_456', 'Ana', 'López'),      
(3, 'sup_marcos', 'hash_secret_789', 'Marcos', 'Ruiz'),    
(4, 'almacen_juan', 'hash_secret_000', 'Juan', 'Torres');  

INSERT INTO cliente (dni, nombres, apellidos, correo, telefono) VALUES
('74130628', 'Alexis Giampiers', 'Fernandez Carrasco', 'fernandezcarrascoalexis401@gmail.com', '914238658'),
('33648391', 'Raquel', 'Zarate Tarrillo', 'Raquel33@gmail.com', '920390594');

INSERT INTO categoria (nombre) VALUES ('Lácteos'), ('Limpieza'), ('Snacks'), ('Bebidas');

INSERT INTO producto (id_categoria, codigo_barras, nombre, precio_compra, precio_venta, url_imagen, activo) VALUES
(1, '1234567890123', 'Laptop Dell', 800.00, 1200.00, 'https://example.com/laptop.jpg', TRUE),
(1, '1234567890124', 'Mouse Logitech', 10.00, 25.00, 'https://example.com/mouse.jpg', TRUE),



INSERT INTO producto_daniado (id_producto, id_usuario_admin, cantidad, justificacion)
VALUES (1, 1, 2, 'Tarros chancados durante la descarga del camión');

INSERT INTO venta (id_cliente, id_usuario_vendedor, fecha_venta, metodo_pago, codigo_validacion, total) VALUES
(1, 1, CURRENT_TIMESTAMP, 'Tarjeta de Crédito', 'VAL123456', 1225.00),  
(2, 2, CURRENT_TIMESTAMP, 'Efectivo', 'VAL123457', 100.00); 

INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario) VALUES
(1, 1, 1, 1200.00),  
(1, 2, 1, 25.00),   
(2, 1, 1, 40.00),   
(2, 2, 1, 60.00);    

INSERT INTO solicitud_reabastecimiento (id_producto, id_usuario_supervisor, cantidad, estado)
VALUES 
(1, 3, 20, 'PENDIENTE'),
(3, 3, 50, 'DESPACHADO');
INSERT INTO stock (id_producto, id_categoria, cantidad, fecha_actualizacion) VALUES
(1, 1, 50, CURRENT_TIMESTAMP),  
(2, 1, 100, CURRENT_TIMESTAMP), 
(3, 2, 75, CURRENT_TIMESTAMP),  
(4, 2, 60, CURRENT_TIMESTAMP); 