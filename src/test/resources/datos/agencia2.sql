-- Agencia 2 (Fase 2, paso 3): un juego chico para probar que las agencias no se ven
-- entre sí. Se carga después de db/04-datos-prueba.sql, solo en AislamientoTests y
-- ConsultasGetConOtraAgenciaTests, para no cambiar ids ni conteos de los demás tests.
-- Los ids de los comentarios suponen que 04 se cargó justo antes.
-- El vehículo repite la patente DEF456 del vehículo 2 de la agencia 1 (A4).
INSERT INTO VEHICULOS (TIPO, MODELO, NOMBREMODELO, MARCA, PATENTE, TAXI, IDSISTEMA, ESTADO) VALUES
(2, 2020, 'ETIOS', 'TOYOTA', 'DEF456', FALSE, 2, TRUE);                        -- vehículo 6

INSERT INTO DOMICILIOS (DIRECCION, LOCALIDAD, PROVINCIA, UBICACION, OBSERVACIONES, IDSISTEMA) VALUES
('Calle Falsa 100', 'Córdoba', 5, NULL, NULL, 2);                             -- domicilio 7

INSERT INTO PERSONAS (NOMBRES, APELLIDOS, DNI, IDSISTEMA) VALUES
('Ana', 'Sosa', '40111222', 2),                                                -- persona 9
('Luis', 'Díaz', '40222333', 2);                                               -- persona 10

INSERT INTO CHOFERES (PERSONA, VEHICULO, SALDO, OBSERVACIONES, IDSISTEMA, ESTADO, DOMICILIO, TELEFONO, EMAIL) VALUES
(9, 6, 0.00, 'Chofer de la agencia 2', 2, TRUE, 7, '1170000001', 'ana.sosa@mail.com');         -- chofer 4

INSERT INTO EMPRESAS (NOMBRE, DOMICILIO, CUIT, EMAIL, OBSERVACIONES, IDSISTEMA, ESTADO) VALUES
('Empresa Agencia Dos', 7, '30-11111111-1', 'info@empresaagencia2.com', NULL, 2, TRUE);      -- empresa 3

INSERT INTO CLIENTES (PERSONA, EMPRESA, OBSERVACIONES, IDSISTEMA, ESTADO, DOMICILIO, TELEFONO, EMAIL) VALUES
(10, 3, 'Cliente de la agencia 2', 2, TRUE, 7, '1170000002', 'luis.diaz@mail.com');          -- cliente 6

INSERT INTO VIAJES
    (CLIENTE, EMPRESAPAGADORA, CLIENTEPAGADOR, TIPOVIAJE, IMPORTE, COMISION, ESTADO, FECHA, HORABUSQUEDA, ZONAORIGEN, ZONADESTINO, FECHAHORACREACION, FECHAHORAACTUALIZACION, MEDIODEPAGO, LLEVAFACTURA, NUMEROFACTURA, FACTURAHECHA, EMISORFACTURA, CHOFERFACTURA, COBRADO, FECHACOBRO, COBRADOR, CHOFERCOBRO, IDSISTEMA)
VALUES
    (6, 3, NULL, 'RESERVA', 5000.00, 1000.00, 'FINALIZADO', DATE(DATE_SUB(NOW(), INTERVAL 3 DAY)), TIME(DATE_SUB(NOW(), INTERVAL 3 DAY)), 'Quilmes', 'Palermo', NOW(), NOW(), 'EFECTIVO', TRUE, '2001', TRUE, 'CHOFER', 4, TRUE, DATE(NOW()), 'CHOFER', 4, 2),  -- viaje 18
    (6, 3, NULL, 'RESERVA', 2500.00, 500.00, 'ASIGNADO', DATE(DATE_ADD(NOW(), INTERVAL 2 DAY)), TIME(DATE_ADD(NOW(), INTERVAL 2 DAY)), 'Lanús', 'Recoleta', NOW(), NOW(), 'EFECTIVO', TRUE, '2002', FALSE, 'CHOFER', 4, FALSE, NULL, NULL, NULL, 2);     -- viaje 19

-- Un tramo por viaje (D34).
INSERT INTO TRAMOS (VIAJE, ORDEN, CHOFER, IMPORTE, COMISION) VALUES
    (18, 1, 4, 5000.00, 1000.00),
    (19, 1, 4, 2500.00, 500.00);

INSERT INTO RENDICIONESXCHOFER
    (CHOFER, FECHAHORACREACION, FECHAHORAACTUALIZACION, TOTALRENDIDO, OBSERVACIONES, IDSISTEMA)
VALUES
    (4, NOW(), NOW(), 5000.00, 'Rendición de la agencia 2', 2);                -- rendición 2

INSERT INTO RENDICIONXVIAJES (VIAJE, IDRENDICION, IDSISTEMA) VALUES
    (18, 2, 2);

-- La cuenta chofer@agencia1.test (usuario 3) también maneja para la agencia 2, con la
-- ficha 4: una cuenta, dos agencias (D28).
INSERT INTO MEMBRESIAS (USUARIO, IDSISTEMA, ROL, CHOFER, FECHAHORACREACION) VALUES
    (3, 2, 3, 4, NOW());                                                           -- membresía 5
