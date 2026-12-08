-- V3 (Fase 2, paso 2): email único global (D2) y sesiones para el token de renovación (D25).

-- La clave foránea de IDSISTEMA usaba el índice único (IDSISTEMA, EMAIL): primero se le
-- da un índice propio y después se reemplaza el único por agencia por uno global.
ALTER TABLE USUARIOS ADD INDEX IDX_USUARIOS_SISTEMA (IDSISTEMA);
ALTER TABLE USUARIOS DROP INDEX UNIQUE_EMAIL_POR_SISTEMA;
ALTER TABLE USUARIOS ADD CONSTRAINT UNIQUE_EMAIL UNIQUE (EMAIL);

-- Una fila por token de renovación emitido. Se guarda el hash SHA-256 del token, nunca
-- el token. Al renovar, la fila usada se anula y se crea otra con el mismo vencimiento.
CREATE TABLE SESIONES (
    IDSESION BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    USUARIO INT UNSIGNED NOT NULL,
    HASHTOKEN CHAR(64) NOT NULL,
    FECHAHORACREACION DATETIME NOT NULL,
    FECHAHORAVENCIMIENTO DATETIME NOT NULL,
    FECHAHORAANULACION DATETIME NULL,
    CONSTRAINT UNIQUE_HASHTOKEN UNIQUE (HASHTOKEN),
    CONSTRAINT FK_SESIONES_USUARIO FOREIGN KEY (USUARIO) REFERENCES USUARIOS(IDUSUARIO)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
