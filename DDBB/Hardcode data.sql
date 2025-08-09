USE tripServiceDB;
INSERT INTO PROVINCIAS (IDPROVINCIA, NOMBRE) VALUES
(1, 'CABA'),
(2, 'Buenos Aires'),
(3, 'Chaco'),
(4, 'Chubut'),
(5, 'Córdoba'),
(6, 'Corrientes'),
(7, 'Entre Ríos'),
(8, 'Formosa'),
(9, 'Jujuy'),
(10, 'La Pampa'),
(11, 'La Rioja'),
(12, 'Mendoza'),
(13, 'Misiones'),
(14, 'Neuquén'),
(15, 'Río Negro'),
(16, 'Salta'),
(17, 'San Juan'),
(18, 'San Luis'),
(19, 'Santa Cruz'),
(20, 'Santa Fe'),
(21, 'S. del Estero'),
(22, 'Tierra del Fuego'),
(23, 'Catamarca'),
(24, 'Tucumán');

INSERT INTO TIPOS_VEHICULOS (IDTIPO, TIPO, CANT_ASIENTOS) VALUES
(1, 'Ejecutivo', 4),
(2, 'Normal', 4),
(3, 'Camioneta', 4),
(4, 'Amplio', 4);

INSERT INTO ROL (IDROL, NOMBRE) VALUES
(1, 'OWNER'),
(2, 'ADMIN'),
(3, 'CHOFER');

INSERT INTO SISTEMA (IDSISTEMA, NOMBRE, ESTADO) VALUES
(1, 'ROCKY', TRUE),
(2, 'BRIAN', TRUE),
(3, 'ESTEFI', TRUE);

INSERT INTO VEHICULOS (TIPO, MODELO, NOMBREMODELO, MARCA, PATENTE, TAXI, IDSISTEMA, ESTADO) VALUES
(1, 2020, 'FIESTA', 'FORD', 'ABC123', TRUE, 1, TRUE),
(2, 2019, 'GOL', 'VW', 'DEF456', FALSE, 1, TRUE),
(3, 2021, 'GALAXY', 'FORD', 'GHI789', TRUE, 1, FALSE),
(4, 2022, 'KA', 'FORD', 'JKL012', FALSE, 1, TRUE),
(1, 2023, 'FALCON', 'FORD', 'MNO345', TRUE, 1, TRUE);

INSERT INTO VIAJES 
    (TIPOVIAJE, IMPORTE, COMISION, ESTADO, FECHAHORAVIAJE, FECHAHORAPEDIDOVIAJE, FECHAULTIMAMODIFICACION, PAGADO, FACTURA, MEDIODEPAGO, IDSISTEMA)
VALUES
    ('Normal', 1500.00, 150.00, 'ASIGNADO', NOW(), NOW(), NOW(), 0, 1001, 'Efectivo', 1),
    ('Premium', 3000.50, 300.05, 'FINALIZADO', NOW(), NOW(), NOW(), 1, 1002, 'Tarjeta', 1),
    ('Normal', 500.75, 50.08, 'CANCELADO', NOW(), NOW(), NOW(), 0, 1003, 'Efectivo', 1);
