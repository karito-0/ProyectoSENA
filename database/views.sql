USE finansmart;

-- Balance agregado por usuario usando el esquema persistente aprobado.
CREATE OR REPLACE VIEW v_balance_usuario AS
SELECT
  u.id AS usuario_id,
  u.nombre_completo AS nombre,
  u.correo_normalizado AS correo,
  COALESCE(SUM(CASE WHEN m.tipo = 'INGRESO' THEN m.monto_cop ELSE 0 END), 0) AS ingresos,
  COALESCE(SUM(CASE WHEN m.tipo = 'GASTO' THEN m.monto_cop ELSE 0 END), 0) AS gastos,
  COALESCE(SUM(CASE WHEN m.tipo = 'INGRESO' THEN m.monto_cop ELSE -m.monto_cop END), 0) AS balance
FROM USUARIOS AS u
LEFT JOIN MOVIMIENTOS AS m
  ON m.usuario_id = u.id
 AND UPPER(m.estado) <> 'ANULADO'
GROUP BY u.id, u.nombre_completo, u.correo_normalizado;

-- Consumo de gasto mensual por usuario y categoría.
CREATE OR REPLACE VIEW v_gastos_categoria_mes AS
SELECT
  m.usuario_id,
  m.categoria_id,
  DATE_FORMAT(m.fecha, '%Y-%m') AS periodo,
  SUM(m.monto_cop) AS gastado
FROM MOVIMIENTOS AS m
WHERE m.tipo = 'GASTO'
  AND UPPER(m.estado) <> 'ANULADO'
GROUP BY m.usuario_id, m.categoria_id, DATE_FORMAT(m.fecha, '%Y-%m');

-- Avance derivado de aportes; METAS no almacena un saldo duplicado.
CREATE OR REPLACE VIEW v_progreso_metas AS
SELECT
  m.id,
  m.usuario_id,
  m.nombre,
  m.objetivo_cop AS objetivo,
  COALESCE(SUM(a.monto_cop), 0) AS ahorrado,
  ROUND(100 * COALESCE(SUM(a.monto_cop), 0) / NULLIF(m.objetivo_cop, 0), 2) AS porcentaje
FROM METAS AS m
LEFT JOIN APORTES_META AS a ON a.meta_id = m.id
GROUP BY m.id, m.usuario_id, m.nombre, m.objetivo_cop;
