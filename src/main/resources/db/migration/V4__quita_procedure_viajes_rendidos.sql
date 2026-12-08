-- V4 (Fase 2, paso 3): el procedure no filtraba por agencia (A6). Lo reemplazan dos
-- consultas JPQL en ViajeRepository, que sí pasan por el filtro de agencia.
DROP PROCEDURE IF EXISTS GetViajesRendidos;
