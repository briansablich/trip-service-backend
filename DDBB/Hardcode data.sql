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