-- corregir el tema de idrendicion, es inutil así como está. Viajes rendidos por idrendicion puede servir, el otro no.
-- OBTIENE LOS VIAJES X CHOFER AUN NO RENDIDOS
DELIMITER $$
CREATE PROCEDURE GetViajesNoRendidos ( IN p_idChofer INT, IN p_idRendicion BIGINT)
	BEGIN
		SELECT V.*
        FROM VIAJES AS V
        WHERE V.CHOFER = p_idChofer
        AND NOT EXISTS (
			SELECT *
            FROM RENDICIONXVIAJES AS RV
            WHERE RV.VIAJE = V.IDVIAJE
				AND RV.IDRENDICION = p_idRendicion
                );
    END$$
DELIMITER ;

-- OBTIENE LOS VIAJES X CHOFER YA RENDIDOS
DELIMITER $$
CREATE PROCEDURE GetViajesRendidos ( IN p_idChofer INT, IN p_idRendicion BIGINT)
	BEGIN
		SELECT V.*
        FROM VIAJES AS V
        WHERE V.CHOFER = p_idChofer
        AND EXISTS (
			SELECT *
            FROM RENDICIONXVIAJES AS RV
            WHERE RV.VIAJE = V.IDVIAJE
				AND RV.IDRENDICION = p_idRendicion
                );
    END$$
DELIMITER ;