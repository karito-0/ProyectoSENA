USE finansmart;
DELIMITER $$

-- Resume ingresos, gastos y balance de un usuario dentro de un rango de fechas.
CREATE PROCEDURE sp_resumen_usuario(
  IN p_usuario_id BIGINT UNSIGNED,
  IN p_desde DATE,
  IN p_hasta DATE
)
BEGIN
  IF p_usuario_id IS NULL OR p_desde IS NULL OR p_hasta IS NULL OR p_desde > p_hasta THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Usuario y rango de fechas válidos son obligatorios';
  END IF;

  SELECT
    COALESCE(SUM(CASE WHEN tipo = 'INGRESO' THEN monto_cop ELSE 0 END), 0) AS ingresos,
    COALESCE(SUM(CASE WHEN tipo = 'GASTO' THEN monto_cop ELSE 0 END), 0) AS gastos,
    COALESCE(SUM(CASE WHEN tipo = 'INGRESO' THEN monto_cop ELSE -monto_cop END), 0) AS balance
  FROM MOVIMIENTOS
  WHERE usuario_id = p_usuario_id
    AND UPPER(estado) <> 'ANULADO'
    AND fecha BETWEEN p_desde AND p_hasta;
END$$

-- Registra un aporte como fila histórica, validando que la meta pertenezca
-- al usuario indicado. El saldo de la meta se deriva de APORTES_META.
CREATE PROCEDURE sp_aportar_meta(
  IN p_usuario_id BIGINT UNSIGNED,
  IN p_meta_id BIGINT UNSIGNED,
  IN p_monto DECIMAL(15,2),
  IN p_fecha DATE
)
BEGIN
  IF p_usuario_id IS NULL OR p_meta_id IS NULL OR p_monto IS NULL OR p_monto <= 0 OR p_fecha IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Usuario, meta, fecha e importe positivo son obligatorios';
  END IF;

  INSERT INTO APORTES_META (meta_id, monto_cop, fecha)
  SELECT m.id, p_monto, p_fecha
  FROM METAS AS m
  WHERE m.id = p_meta_id
    AND m.usuario_id = p_usuario_id
    AND UPPER(m.estado) = 'ACTIVA';

  IF ROW_COUNT() = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Meta inexistente, inactiva o no perteneciente al usuario';
  END IF;
END$$

DELIMITER ;
