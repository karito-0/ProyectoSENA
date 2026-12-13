USE finansmart;
DELIMITER $$

-- Solo se admiten movimientos nuevos en categorías activas. La FK compuesta
-- del schema garantiza en INSERT/UPDATE que categoría y tipo coincidan.
CREATE TRIGGER trg_movimientos_validar_categoria_insert
BEFORE INSERT ON MOVIMIENTOS
FOR EACH ROW
BEGIN
  DECLARE v_categoria_activa BOOLEAN DEFAULT NULL;

  SELECT activa
    INTO v_categoria_activa
  FROM CATEGORIAS
  WHERE id = NEW.categoria_id;

  IF COALESCE(v_categoria_activa, 0) <> 1 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La categoría del movimiento debe estar activa';
  END IF;
END$$

CREATE TRIGGER trg_movimientos_validar_categoria_update
BEFORE UPDATE ON MOVIMIENTOS
FOR EACH ROW
BEGIN
  DECLARE v_categoria_activa BOOLEAN DEFAULT NULL;

  IF NEW.categoria_id <> OLD.categoria_id OR NEW.tipo <> OLD.tipo THEN
    SELECT activa
      INTO v_categoria_activa
    FROM CATEGORIAS
    WHERE id = NEW.categoria_id;

    IF COALESCE(v_categoria_activa, 0) <> 1 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La nueva categoría del movimiento debe estar activa';
    END IF;
  END IF;
END$$

-- Un presupuesto solo puede referenciar categorías de tipo gasto.
CREATE TRIGGER trg_presupuestos_validar_categoria_insert
BEFORE INSERT ON PRESUPUESTOS
FOR EACH ROW
BEGIN
  DECLARE v_categoria_tipo VARCHAR(16) DEFAULT NULL;

  SELECT tipo_movimiento
    INTO v_categoria_tipo
  FROM CATEGORIAS
  WHERE id = NEW.categoria_id;

  IF v_categoria_tipo IS NULL OR v_categoria_tipo <> 'GASTO' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El presupuesto requiere una categoría de gasto';
  END IF;
END$$

CREATE TRIGGER trg_presupuestos_validar_categoria_update
BEFORE UPDATE ON PRESUPUESTOS
FOR EACH ROW
BEGIN
  DECLARE v_categoria_tipo VARCHAR(16) DEFAULT NULL;

  SELECT tipo_movimiento
    INTO v_categoria_tipo
  FROM CATEGORIAS
  WHERE id = NEW.categoria_id;

  IF v_categoria_tipo IS NULL OR v_categoria_tipo <> 'GASTO' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El presupuesto requiere una categoría de gasto';
  END IF;
END$$

-- Los aportes solo pueden asociarse a metas activas.
CREATE TRIGGER trg_aportes_meta_validar_estado_insert
BEFORE INSERT ON APORTES_META
FOR EACH ROW
BEGIN
  DECLARE v_estado_meta VARCHAR(32) DEFAULT NULL;

  SELECT estado
    INTO v_estado_meta
  FROM METAS
  WHERE id = NEW.meta_id;

  IF v_estado_meta IS NULL OR UPPER(v_estado_meta) <> 'ACTIVA' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El aporte requiere una meta activa';
  END IF;
END$$

-- Impide que un cambio de tipo deje presupuestos existentes ligados a una
-- categoría que ya no sea de gasto. La FK compuesta cubre los movimientos.
CREATE TRIGGER trg_categorias_proteger_tipo_presupuesto
BEFORE UPDATE ON CATEGORIAS
FOR EACH ROW
BEGIN
  DECLARE v_presupuestos INT DEFAULT 0;

  IF NEW.tipo_movimiento <> OLD.tipo_movimiento THEN
    SELECT COUNT(*)
      INTO v_presupuestos
    FROM PRESUPUESTOS
    WHERE categoria_id = OLD.id;

    IF v_presupuestos > 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se puede cambiar el tipo de una categoría referenciada por presupuestos';
    END IF;
  END IF;
END$$

-- Registra cambios de movimientos con el usuario propietario como actor,
-- conforme a la regla de que cada usuario opera sus propios movimientos.
-- No se copian montos ni payload financiero en los detalles de auditoría.
CREATE TRIGGER trg_movimiento_auditoria_insert
AFTER INSERT ON MOVIMIENTOS
FOR EACH ROW
BEGIN
  INSERT INTO AUDITORIAS
    (actor_usuario_id, accion, tipo_recurso, id_recurso, instante, resultado, correlacion_id)
  VALUES
    (NEW.usuario_id, 'INSERT', 'MOVIMIENTO', CAST(NEW.id AS CHAR), CURRENT_TIMESTAMP(6), 'EXITOSO',
     UUID());
END$$

CREATE TRIGGER trg_movimiento_auditoria_update
AFTER UPDATE ON MOVIMIENTOS
FOR EACH ROW
BEGIN
  INSERT INTO AUDITORIAS
    (actor_usuario_id, accion, tipo_recurso, id_recurso, instante, resultado, correlacion_id)
  VALUES
    (NEW.usuario_id, 'UPDATE', 'MOVIMIENTO', CAST(NEW.id AS CHAR), CURRENT_TIMESTAMP(6), 'EXITOSO',
     UUID());
END$$

CREATE TRIGGER trg_movimiento_auditoria_delete
AFTER DELETE ON MOVIMIENTOS
FOR EACH ROW
BEGIN
  INSERT INTO AUDITORIAS
    (actor_usuario_id, accion, tipo_recurso, id_recurso, instante, resultado, correlacion_id)
  VALUES
    (OLD.usuario_id, 'DELETE', 'MOVIMIENTO', CAST(OLD.id AS CHAR), CURRENT_TIMESTAMP(6), 'EXITOSO',
     UUID());
END$$

-- Atribuye el registro de un aporte al propietario de su meta. La regla de
-- negocio exige meta propia activa antes de aceptar el aporte.
CREATE TRIGGER trg_aporte_meta_auditoria_insert
AFTER INSERT ON APORTES_META
FOR EACH ROW
BEGIN
  DECLARE v_actor_usuario_id BIGINT UNSIGNED;

  SELECT usuario_id
    INTO v_actor_usuario_id
  FROM METAS
  WHERE id = NEW.meta_id;

  INSERT INTO AUDITORIAS
    (actor_usuario_id, accion, tipo_recurso, id_recurso, instante, resultado, correlacion_id)
  VALUES
    (v_actor_usuario_id, 'INSERT', 'APORTE_META', CAST(NEW.id AS CHAR), CURRENT_TIMESTAMP(6), 'EXITOSO',
     UUID());
END$$

DELIMITER ;
