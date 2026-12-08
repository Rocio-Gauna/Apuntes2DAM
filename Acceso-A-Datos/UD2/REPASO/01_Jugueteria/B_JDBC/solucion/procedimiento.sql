USE navidad_modelo_01;
DROP PROCEDURE IF EXISTS contar_pedidos_cliente;
DELIMITER $$
CREATE PROCEDURE contar_pedidos_cliente(IN p_cliente_id INT, OUT p_total INT)
BEGIN
    SELECT COUNT(*) INTO p_total FROM pedido WHERE cliente_id = p_cliente_id;
END$$
DELIMITER ;
