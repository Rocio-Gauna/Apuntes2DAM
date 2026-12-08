USE navidad_modelo_03;
DROP PROCEDURE IF EXISTS total_unidades_almacen;
DELIMITER $$
CREATE PROCEDURE total_unidades_almacen(IN p_almacen_id INT, OUT p_total INT)
BEGIN
    SELECT COALESCE(SUM(unidades), 0) INTO p_total FROM existencia WHERE almacen_id = p_almacen_id;
END$$
DELIMITER ;
