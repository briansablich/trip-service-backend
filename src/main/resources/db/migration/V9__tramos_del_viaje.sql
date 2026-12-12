-- V9 (Fase 3, paso 3c): tramos del viaje (D5, D34). Un viaje tiene uno o más tramos (ida,
-- vuelta, parada previa), cada uno con su chofer, sus zonas, su parte del importe y la
-- comisión que le toca. El chofer deja de ser un dato del viaje.
-- Como las direcciones del viaje, los tramos no llevan IDSISTEMA: se leen siempre desde su
-- viaje, que es de una agencia.

CREATE TABLE TRAMOS (
    VIAJE BIGINT UNSIGNED NOT NULL,
    ORDEN SMALLINT UNSIGNED NOT NULL,
    CHOFER INT UNSIGNED NULL,
    -- Vacías: las del viaje (un viaje de un solo tramo casi nunca las repite).
    ZONAORIGEN VARCHAR(60) NULL,
    ZONADESTINO VARCHAR(60) NULL,
    IMPORTE DECIMAL(10,2) NULL,
    COMISION DECIMAL(10,2) NULL,
    -- El chofer de este tramo ya recibió su parte de quien cobró el viaje (D34).
    PAGADO BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (VIAJE, ORDEN),
    CONSTRAINT FK_TRAMOS_VIAJE FOREIGN KEY (VIAJE) REFERENCES VIAJES(IDVIAJE),
    CONSTRAINT FK_TRAMOS_CHOFER FOREIGN KEY (CHOFER) REFERENCES CHOFERES(IDCHOFER),
    CONSTRAINT CHK_TRAMOS_ORDEN CHECK (ORDEN >= 1),
    CONSTRAINT CHK_TRAMOS_IMPORTE CHECK (IMPORTE IS NULL OR IMPORTE >= 0),
    CONSTRAINT CHK_TRAMOS_COMISION CHECK (COMISION IS NULL OR COMISION >= 0)
);

-- Los viajes de un chofer se buscan por sus tramos.
CREATE INDEX IDX_TRAMOS_CHOFER ON TRAMOS (CHOFER);

-- Cada viaje existente pasa a tener un solo tramo, con su chofer (o ninguno), todo el
-- importe y toda la comisión.
INSERT INTO TRAMOS (VIAJE, ORDEN, CHOFER, IMPORTE, COMISION)
SELECT IDVIAJE, 1, CHOFER, IMPORTE, COMISION FROM VIAJES;

-- La clave foránea de CHOFER se creó sin nombre en V1: se busca por columna.
SET @fk_chofer = (SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE
                  WHERE TABLE_SCHEMA = DATABASE() AND LOWER(TABLE_NAME) = 'viajes'
                    AND COLUMN_NAME = 'CHOFER' AND REFERENCED_TABLE_NAME IS NOT NULL);
SET @sql = CONCAT('ALTER TABLE VIAJES DROP FOREIGN KEY `', @fk_chofer, '`');
PREPARE quitar FROM @sql;
EXECUTE quitar;
DEALLOCATE PREPARE quitar;

ALTER TABLE VIAJES DROP COLUMN CHOFER;
