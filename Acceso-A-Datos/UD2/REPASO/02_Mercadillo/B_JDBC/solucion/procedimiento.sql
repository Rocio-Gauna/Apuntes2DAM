USE navidad_modelo_02;
DROP PROCEDURE IF EXISTS contar_reservas_taller;
DELIMITER $$
CREATE PROCEDURE contar_reservas_taller(IN p_taller_id INT, OUT p_total INT)
BEGIN
    SELECT COUNT(*) INTO p_total FROM reserva WHERE taller_id = p_taller_id;
END$$
DELIMITER ;
