-- V10 (Fase 3, paso 4a): saldo calculado y rendición por viaje y chofer (D8, D36).

-- 1. El saldo del chofer no se guarda: se calcula con sus viajes sin rendir (P1).
ALTER TABLE CHOFERES DROP COLUMN SALDO;

-- 2. La rendición guarda quién la hizo y cómo se liquidó (P4). Las anteriores quedan sin
--    autor ni forma de pago: no se sabe.
ALTER TABLE RENDICIONESXCHOFER
    ADD COLUMN AUTOR INT UNSIGNED NULL,
    ADD COLUMN FORMADEPAGO ENUM('EFECTIVO', 'TRANSFERENCIA') NULL,
    ADD CONSTRAINT FK_RENDICIONES_AUTOR FOREIGN KEY (AUTOR) REFERENCES USUARIOS(IDUSUARIO);

-- 3. Un viaje se rinde una vez por cada chofer que tiene un tramo, no una sola vez (P5).
--    Cada fila guarda lo que ese viaje le sumó o restó al chofer en la rendición; las
--    anteriores quedan sin importe porque el total se cargaba a mano.
ALTER TABLE RENDICIONXVIAJES
    ADD COLUMN CHOFER INT UNSIGNED NULL,
    ADD COLUMN IMPORTE DECIMAL(10,2) NULL;

UPDATE RENDICIONXVIAJES RV
JOIN RENDICIONESXCHOFER R ON R.IDRENDICION = RV.IDRENDICION
SET RV.CHOFER = R.CHOFER;

-- Sin rendición (no debería haber), el chofer del primer tramo.
UPDATE RENDICIONXVIAJES RV
JOIN TRAMOS T ON T.VIAJE = RV.VIAJE AND T.ORDEN = 1
SET RV.CHOFER = T.CHOFER
WHERE RV.CHOFER IS NULL;

ALTER TABLE RENDICIONXVIAJES
    MODIFY CHOFER INT UNSIGNED NOT NULL,
    DROP PRIMARY KEY,
    ADD PRIMARY KEY (VIAJE, CHOFER),
    ADD CONSTRAINT FK_RENDICIONXVIAJES_CHOFER FOREIGN KEY (CHOFER) REFERENCES CHOFERES(IDCHOFER);
