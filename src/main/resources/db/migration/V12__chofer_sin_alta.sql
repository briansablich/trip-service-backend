-- Fase 3, paso 5b (D39): un tramo puede llevar el nombre de un chofer que no está dado de
-- alta en el sistema (alta rápida). Lleva un chofer del sistema o ese nombre, no los dos.
-- Un chofer sin alta no factura, no cobra, no tiene saldo ni rinde.
ALTER TABLE TRAMOS
    ADD COLUMN CHOFERSINALTA VARCHAR(100) NULL AFTER CHOFER,
    ADD CONSTRAINT CHK_TRAMOS_UN_CHOFER CHECK (CHOFER IS NULL OR CHOFERSINALTA IS NULL);
