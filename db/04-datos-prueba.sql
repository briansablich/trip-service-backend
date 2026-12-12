USE tripServiceDB;
INSERT INTO SISTEMA (IDSISTEMA, NOMBRE, ESTADO) VALUES
(1, 'AGENCIA 1', TRUE),
(2, 'AGENCIA 2', TRUE),
(3, 'AGENCIA 3', TRUE);

INSERT INTO VEHICULOS (TIPO, MODELO, NOMBREMODELO, MARCA, PATENTE, TAXI, IDSISTEMA, ESTADO) VALUES
(1, 2020, 'FIESTA', 'FORD', 'ABC123', TRUE, 1, TRUE),
(2, 2019, 'GOL', 'VW', 'DEF456', FALSE, 1, TRUE),
(3, 2021, 'GALAXY', 'FORD', 'GHI789', TRUE, 1, FALSE),
(4, 2022, 'KA', 'FORD', 'JKL012', FALSE, 1, TRUE),
(1, 2023, 'FALCON', 'FORD', 'MNO345', TRUE, 1, TRUE);

-- Primero creo 6 domicilios para cada persona
INSERT INTO DOMICILIOS (DIRECCION, LOCALIDAD, PROVINCIA, UBICACION, OBSERVACIONES, IDSISTEMA)
VALUES
('Av. Corrientes 1234', 'CABA', 1, 'Lat:-34.6037, Long:-58.3816', 'Frente a la plaza', 1),
('Calle San Martín 456', 'Rosario', 20, 'Lat:-32.9468, Long:-60.6393', NULL, 1),
('Ruta 9 Km 45', 'Campana', 2, NULL, 'Galpón grande', 1),
('Belgrano 789', 'Mendoza', 12, 'Lat:-32.8895, Long:-68.8458', NULL, 1),
('Mitre 2345', 'Bahía Blanca', 2, NULL, 'Entrada por calle lateral', 1),
('Av. Libertador 987', 'San Isidro', 2, 'Lat:-34.4721, Long:-58.5281', NULL, 1);

-- Ahora 6 personas
INSERT INTO PERSONAS (NOMBRES, APELLIDOS, DNI, IDSISTEMA)
VALUES
('Juan', 'Pérez', '30111222', 1),
('María', 'Gómez', '30222333', 1),
('Carlos', 'López', '30333444', 1),
('Lucía', 'Martínez', '30444555', 1),
('Pedro', 'Fernández', '30555666', 1),
('Sofía', 'Ramírez', '30666777', 1),
('Jorge', 'Pére', '30111122', 1),
('Marta', 'Góz', '30200333', 1);

-- 3 choferes (Juan, María y Carlos)
-- SALDO en 0: provisorio, sin regla de negocio. El saldo real se calcula desde los
-- movimientos en la Fase 3.4 (D8); hoy el modelo no guarda quién cobró.
INSERT INTO CHOFERES (PERSONA, VEHICULO, OBSERVACIONES, IDSISTEMA, ESTADO, DOMICILIO, TELEFONO, EMAIL)
VALUES
(1, 1, 'Chofer con experiencia en viajes ejecutivos', 1, TRUE, 1, '1160000001', 'juan.perez@mail.com'),
(2, 2, 'Especialista en viajes largos', 1, TRUE, 2, '1160000002', 'maria.gomez@mail.com'),
(3, 5, 'Disponible solo en horario nocturno', 1, TRUE, 3, '1160000003', 'carlos.lopez@mail.com');

-- 3 clientes (Lucía, Pedro y Sofía), los dos primeros asociados a empresas
INSERT INTO EMPRESAS (NOMBRE, DOMICILIO, CUIT, EMAIL, OBSERVACIONES, IDSISTEMA, ESTADO)
VALUES
('Empresa Uno', 1, '30-12345678-9', 'contacto@empresauno.com', 'Cliente corporativo', 1, TRUE),
('Empresa Dos', 2, '30-98765432-1', 'info@empresados.com', 'Cliente frecuente', 1, TRUE);


INSERT INTO CLIENTES (PERSONA, EMPRESA, OBSERVACIONES, IDSISTEMA, ESTADO, DOMICILIO, TELEFONO, EMAIL)
VALUES
(4, 1, 'Cliente VIP', 1, TRUE, 4, '1160000004', 'lucia.martinez@mail.com'),
(5, 2, 'Cliente con pagos diferidos', 1, TRUE, 5, '1160000005', 'pedro.fernandez@mail.com'),
(6, NULL, 'Cliente particular', 1, TRUE, 6, '1160000006', 'sofia.ramirez@mail.com'),
(7, 1, 'Cliente Bueno', 1, TRUE, 1, '1160002201', 'jorge.pere@mail.com'),
(8, 2, 'Cliente con pagos diferidos', 1, TRUE, 2, '1160022002', 'Marta.goz@mail.com');

INSERT INTO VIAJES 
    (CLIENTE, EMPRESAPAGADORA, CLIENTEPAGADOR, TIPOVIAJE, IMPORTE, COMISION, ESTADO, FECHA, HORABUSQUEDA, ZONAORIGEN, ZONADESTINO, FECHAHORACREACION, FECHAHORAACTUALIZACION, MEDIODEPAGO, LLEVAFACTURA, NUMEROFACTURA, FACTURAHECHA, EMISORFACTURA, CHOFERFACTURA, COBRADO, FECHACOBRO, COBRADOR, CHOFERCOBRO, IDSISTEMA)
VALUES
    (1, 1, NULL, 'RESERVA', 1500.00, 150.00, 'ASIGNADO', DATE(DATE_SUB(NOW(), INTERVAL 1 DAY)), TIME(DATE_SUB(NOW(), INTERVAL 1 DAY)), 'Morón', 'Centro', NOW(), NOW(), 'EFECTIVO', TRUE, '1001', FALSE, 'CHOFER', 1, FALSE, NULL, NULL, NULL, 1),
    (2, 2, NULL, 'DE_MOMENTO', 3000.50, 300.05, 'FINALIZADO', DATE(NOW()), TIME(NOW()), 'Berazategui', 'Centro', NOW(), NOW(), 'TARJETA', TRUE, '1002', TRUE, 'CHOFER', 1, TRUE, DATE(NOW()), 'CHOFER', 1, 1),
    (3, NULL, 3, 'RESERVA', 500.75, 50.08, 'CANCELADO', DATE(NOW()), TIME(NOW()), 'Paternal', 'Centro', NOW(), NOW(), 'EFECTIVO', FALSE, NULL, FALSE, NULL, NULL, FALSE, NULL, NULL, NULL, 1),
    (1, 1, NULL, 'RESERVA', 1300.00, 150.00, 'FINALIZADO', DATE(NOW()), TIME(NOW()), 'Quilmes', 'Palermo', NOW(), NOW(), 'EFECTIVO', TRUE, '1004', TRUE, 'CHOFER', 1, FALSE, NULL, NULL, NULL, 1),
    (3, NULL, 3, 'RESERVA', 1800.00, 150.00, 'FINALIZADO', DATE(DATE_SUB(NOW(), INTERVAL 2 DAY)), TIME(DATE_SUB(NOW(), INTERVAL 2 DAY)), 'Lanús', 'Recoleta', NOW(), NOW(), 'EFECTIVO', FALSE, NULL, FALSE, NULL, NULL, FALSE, NULL, NULL, NULL, 1),
    (2, 2, NULL, 'DE_MOMENTO', 2000.50, 300.05, 'FINALIZADO', DATE(NOW()), TIME(NOW()), 'Ramos Mejía', 'Belgrano', NOW(), NOW(), 'TARJETA', TRUE, '1005', TRUE, 'CHOFER', 2, TRUE, DATE(NOW()), 'CHOFER', 2, 1),
    (3, NULL, 3, 'RESERVA', 2500.75, 50.08, 'CANCELADO', DATE(DATE_ADD(NOW(), INTERVAL 1 DAY)), TIME(DATE_ADD(NOW(), INTERVAL 1 DAY)), 'Avellaneda', 'Caballito', NOW(), NOW(), 'EFECTIVO', FALSE, NULL, FALSE, NULL, NULL, FALSE, NULL, NULL, NULL, 1),
    (1, 1, NULL, 'DE_MOMENTO', 2800.00, 280.00, 'ASIGNADO', DATE(NOW()), TIME(NOW()), 'Morón', 'Centro', NOW(), NOW(), 'TARJETA', TRUE, '1007', FALSE, 'CHOFER', 2, TRUE, DATE(NOW()), 'CHOFER', 2, 1),
	(2, 2, NULL, 'RESERVA', 1200.00, 120.00, 'ASIGNADO', DATE(DATE_ADD(NOW(), INTERVAL 3 HOUR)), TIME(DATE_ADD(NOW(), INTERVAL 3 HOUR)), 'Berazategui', 'Centro', NOW(), NOW(), 'EFECTIVO', TRUE, '1008', FALSE, 'CHOFER', 3, FALSE, NULL, NULL, NULL, 1),
    (3, NULL, 3, 'RESERVA', 950.00, 95.00, 'FINALIZADO', DATE(NOW()), TIME(NOW()), 'Paternal', 'Centro', NOW(), NOW(), 'EFECTIVO', FALSE, NULL, FALSE, NULL, NULL, TRUE, DATE(NOW()), 'CHOFER', 1, 1),
    (4, 1, NULL, 'RESERVA', 3500.00, 350.00, 'CANCELADO_CON_COSTO', DATE(DATE_ADD(NOW(), INTERVAL 12 HOUR)), TIME(DATE_ADD(NOW(), INTERVAL 12 HOUR)), 'Quilmes', 'Palermo', NOW(), NOW(), 'TRANSFERENCIA', TRUE, '1010', FALSE, 'CHOFER', 2, FALSE, NULL, NULL, NULL, 1),
    (5, 2, NULL, 'RESERVA', 1750.00, 175.00, 'FINALIZADO', DATE(NOW()), TIME(NOW()), 'Lanús', 'Recoleta', NOW(), NOW(), 'EFECTIVO', TRUE, '1011', TRUE, 'CHOFER', 3, TRUE, DATE(NOW()), 'CHOFER', 3, 1),
    (1, 1, NULL, 'DE_MOMENTO', 4200.00, 420.00, 'FINALIZADO', DATE(NOW()), TIME(NOW()), 'Ramos Mejía', 'Belgrano', NOW(), NOW(), 'TARJETA', TRUE, '1012', TRUE, 'CHOFER', 1, FALSE, NULL, NULL, NULL, 1),
    (3, NULL, 3, 'RESERVA', 600.00, 60.00, 'CANCELADO', DATE(DATE_ADD(NOW(), INTERVAL 1 DAY)), TIME(DATE_ADD(NOW(), INTERVAL 1 DAY)), 'Avellaneda', 'Caballito', NOW(), NOW(), 'EFECTIVO', FALSE, NULL, FALSE, NULL, NULL, FALSE, NULL, NULL, NULL, 1),
    (5, 2, NULL, 'RESERVA', 2200.00, 220.00, 'FINALIZADO', DATE(NOW()), TIME(NOW()), 'Morón', 'Centro', NOW(), NOW(), 'TARJETA', TRUE, '1014', TRUE, 'CHOFER', 1, TRUE, DATE(NOW()), 'CHOFER', 1, 1),
    (4, 1, NULL, 'RESERVA', 1100.00, 110.00, 'ASIGNADO', DATE(DATE_ADD(NOW(), INTERVAL 5 HOUR)), TIME(DATE_ADD(NOW(), INTERVAL 5 HOUR)), 'Berazategui', 'Centro', NOW(), NOW(), 'EFECTIVO', TRUE, '1015', FALSE, 'CHOFER', 3, FALSE, NULL, NULL, NULL, 1),
    (2, 2, NULL, 'DE_MOMENTO', 3100.00, 310.00, 'FINALIZADO', DATE(NOW()), TIME(NOW()), 'Paternal', 'Centro', NOW(), NOW(), 'TRANSFERENCIA', TRUE, '1016', TRUE, 'CHOFER', 2, TRUE, DATE(NOW()), 'AGENCIA', NULL, 1);

-- Un tramo por viaje, con todo el importe y toda la comisión (D34).
INSERT INTO TRAMOS (VIAJE, ORDEN, CHOFER, IMPORTE, COMISION) VALUES
    (1, 1, 1, 1500.00, 150.00),
    (2, 1, 1, 3000.50, 300.05),
    (3, 1, 3, 500.75, 50.08),
    (4, 1, 1, 1300.00, 150.00),
    (5, 1, 1, 1800.00, 150.00),
    (6, 1, 2, 2000.50, 300.05),
    (7, 1, 3, 2500.75, 50.08),
    (8, 1, 2, 2800.00, 280.00),
    (9, 1, 3, 1200.00, 120.00),
    (10, 1, 1, 950.00, 95.00),
    (11, 1, 2, 3500.00, 350.00),
    (12, 1, 3, 1750.00, 175.00),
    (13, 1, 1, 4200.00, 420.00),
    (14, 1, 2, 600.00, 60.00),
    (15, 1, 1, 2200.00, 220.00),
    (16, 1, 3, 1100.00, 110.00),
    (17, 1, 2, 3100.00, 310.00);
    
-- TOTALRENDIDO provisorio, sin regla de negocio: suma de los importes de los viajes
-- rendidos (1, 2 y 4): 1500.00 + 3000.50 + 1300.00 = 5800.50. El total real lo
-- calcula el sistema en la Fase 3.4 (D8).
INSERT INTO RENDICIONESXCHOFER
    (CHOFER, FECHAHORACREACION, FECHAHORAACTUALIZACION, TOTALRENDIDO, OBSERVACIONES, IDSISTEMA)
VALUES
    (1, NOW(), NOW(), 5800.50,'SIN OBSERVACIONES', 1);
    
-- Rendidos al chofer 1 antes del cálculo del sistema: sin importe (D36).
INSERT INTO RENDICIONXVIAJES
	(VIAJE, CHOFER, IDRENDICION, IDSISTEMA)
VALUES
	(1, 1, 1, 1),
    (2, 1, 1, 1),
    (4, 1, 1, 1);
-- Cuentas de prueba (D28). Todas tienen la clave "clave-de-prueba" (hash bcrypt).
INSERT INTO USUARIOS (EMAIL, CONTRASENIA) VALUES
    ('duenio@agencia1.test', '$2a$10$7IcwzhiUXWlMMNC8f5xoX.jsEksigRhZ9L9XmYP1fvUWPT2TJs0D6'),   -- usuario 1
    ('admin@agencia1.test',  '$2a$10$7IcwzhiUXWlMMNC8f5xoX.jsEksigRhZ9L9XmYP1fvUWPT2TJs0D6'),   -- usuario 2
    ('chofer@agencia1.test', '$2a$10$7IcwzhiUXWlMMNC8f5xoX.jsEksigRhZ9L9XmYP1fvUWPT2TJs0D6'),   -- usuario 3
    ('duenio@agencia2.test', '$2a$10$7IcwzhiUXWlMMNC8f5xoX.jsEksigRhZ9L9XmYP1fvUWPT2TJs0D6');   -- usuario 4

-- Membresías: agencia 1, dueño, admin y un chofer (ficha 1); agencia 2, su dueño.
-- ROL: 1 OWNER, 2 ADMIN, 3 CHOFER.
INSERT INTO MEMBRESIAS (USUARIO, IDSISTEMA, ROL, CHOFER, FECHAHORACREACION) VALUES
    (1, 1, 1, NULL, NOW()),                                                        -- membresía 1
    (2, 1, 2, NULL, NOW()),                                                        -- membresía 2
    (3, 1, 3, 1, NOW()),                                                           -- membresía 3
    (4, 2, 1, NULL, NOW());                                                        -- membresía 4
