-- FinanSmart: esquema relacional derivado de docs/DER.md y
-- docs/DiccionarioDatos.md. Requiere MySQL 8.0.16+ para que CHECK se aplique.
-- Los dominios de estado/código quedan como VARCHAR mientras sus vocabularios
-- no estén aprobados. Instantes DATETIME(6) se almacenan en UTC por convención.

CREATE DATABASE IF NOT EXISTS finansmart
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE finansmart;

-- Roles autorizables; nombre es único según el DER.
CREATE TABLE ROLES (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(30) NOT NULL,
  activo BOOLEAN NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_roles_nombre UNIQUE (nombre),
  CONSTRAINT chk_roles_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
  CONSTRAINT chk_roles_activo CHECK (activo IN (0, 1))
) ENGINE=InnoDB COMMENT='Roles y estado de asignación de capacidades.';

-- Catálogo estable de permisos concedibles a los roles.
CREATE TABLE PERMISOS (
  codigo VARCHAR(64) NOT NULL,
  descripcion VARCHAR(255) NOT NULL,
  PRIMARY KEY (codigo),
  CONSTRAINT chk_permisos_codigo_no_vacio CHECK (CHAR_LENGTH(TRIM(codigo)) > 0),
  CONSTRAINT chk_permisos_descripcion_no_vacia CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0)
) ENGINE=InnoDB COMMENT='Catálogo de permisos del sistema.';

-- Resolución N:M Rol-Permiso; la PK evita concesiones duplicadas.
CREATE TABLE ROLES_PERMISOS (
  rol_id BIGINT UNSIGNED NOT NULL,
  permiso_codigo VARCHAR(64) NOT NULL,
  PRIMARY KEY (rol_id, permiso_codigo),
  KEY idx_roles_permisos_permiso (permiso_codigo),
  CONSTRAINT fk_roles_permisos_rol FOREIGN KEY (rol_id)
    REFERENCES ROLES (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT fk_roles_permisos_permiso FOREIGN KEY (permiso_codigo)
    REFERENCES PERMISOS (codigo) ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB COMMENT='Permisos asignados a cada rol.';

-- Cuenta personal. El correo debe canonizarse en la aplicación antes del UNIQUE.
CREATE TABLE USUARIOS (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  rol_id BIGINT UNSIGNED NOT NULL,
  nombre_completo VARCHAR(120) NOT NULL,
  correo_normalizado VARCHAR(254) NOT NULL,
  hash_credencial VARCHAR(255) NOT NULL,
  estado_cuenta VARCHAR(32) NOT NULL,
  fecha_registro DATETIME(6) NOT NULL,
  zona_horaria VARCHAR(64) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_usuarios_correo UNIQUE (correo_normalizado),
  KEY idx_usuarios_rol (rol_id),
  CONSTRAINT fk_usuarios_rol FOREIGN KEY (rol_id)
    REFERENCES ROLES (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_usuarios_nombre CHECK (CHAR_LENGTH(TRIM(nombre_completo)) >= 2),
  CONSTRAINT chk_usuarios_estado CHECK (CHAR_LENGTH(TRIM(estado_cuenta)) > 0),
  CONSTRAINT chk_usuarios_zona CHECK (CHAR_LENGTH(TRIM(zona_horaria)) > 0)
) ENGINE=InnoDB COMMENT='Identidad, estado y preferencias de cuenta.';

-- Sesiones autenticadas; se almacena digest, no el token en claro.
CREATE TABLE SESIONES (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  usuario_id BIGINT UNSIGNED NOT NULL,
  token_digest VARCHAR(255) NOT NULL,
  emitida_en DATETIME(6) NOT NULL,
  expira_en DATETIME(6) NOT NULL,
  revocada_en DATETIME(6) NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_sesiones_token_digest UNIQUE (token_digest),
  KEY idx_sesiones_usuario (usuario_id),
  CONSTRAINT fk_sesiones_usuario FOREIGN KEY (usuario_id)
    REFERENCES USUARIOS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_sesiones_vigencia CHECK (expira_en > emitida_en)
) ENGINE=InnoDB COMMENT='Ciclo de vida de sesiones por usuario.';

-- Valores escalares permitidos del contexto de cliente de cada sesión.
CREATE TABLE SESION_CONTEXTO (
  sesion_id BIGINT UNSIGNED NOT NULL,
  clave VARCHAR(64) NOT NULL,
  tipo_valor VARCHAR(32) NOT NULL,
  valor_escalar TEXT NOT NULL,
  PRIMARY KEY (sesion_id, clave),
  CONSTRAINT fk_sesion_contexto_sesion FOREIGN KEY (sesion_id)
    REFERENCES SESIONES (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_sesion_contexto_tipo CHECK (CHAR_LENGTH(TRIM(tipo_valor)) > 0)
) ENGINE=InnoDB COMMENT='Atributos escalares de contexto; excluye tokens y secretos.';

-- Catálogo compartido de categorías; no se impone unicidad de nombre pendiente.
CREATE TABLE CATEGORIAS (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(80) NOT NULL,
  tipo_movimiento ENUM('INGRESO', 'GASTO') NOT NULL,
  descripcion TEXT NULL,
  color VARCHAR(32) NOT NULL,
  activa BOOLEAN NOT NULL,
  PRIMARY KEY (id),
  -- Clave candidata técnica para la FK compuesta del tipo de movimiento.
  CONSTRAINT uq_categorias_id_tipo UNIQUE (id, tipo_movimiento),
  KEY idx_categorias_tipo_activa (tipo_movimiento, activa),
  CONSTRAINT chk_categorias_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
  CONSTRAINT chk_categorias_color CHECK (CHAR_LENGTH(TRIM(color)) > 0),
  CONSTRAINT chk_categorias_activa CHECK (activa IN (0, 1))
) ENGINE=InnoDB COMMENT='Categorías históricas para ingresos y gastos.';

-- Movimientos personales. La correspondencia tipo-categoría es una regla
-- transaccional: DER deja pendiente implementar FK compuesta o equivalente.
CREATE TABLE MOVIMIENTOS (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  usuario_id BIGINT UNSIGNED NOT NULL,
  categoria_id BIGINT UNSIGNED NOT NULL,
  tipo ENUM('INGRESO', 'GASTO') NOT NULL,
  fecha DATE NOT NULL,
  monto_cop DECIMAL(15,2) NOT NULL,
  descripcion VARCHAR(500) NOT NULL,
  creado_en DATETIME(6) NOT NULL,
  actualizado_en DATETIME(6) NOT NULL,
  estado VARCHAR(32) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_movimientos_usuario_fecha (usuario_id, fecha),
  KEY idx_movimientos_categoria_fecha (categoria_id, fecha),
  CONSTRAINT fk_movimientos_usuario FOREIGN KEY (usuario_id)
    REFERENCES USUARIOS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT fk_movimientos_categoria_tipo FOREIGN KEY (categoria_id, tipo)
    REFERENCES CATEGORIAS (id, tipo_movimiento) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_movimientos_monto CHECK (monto_cop > 0),
  CONSTRAINT chk_movimientos_fechas CHECK (actualizado_en >= creado_en),
  CONSTRAINT chk_movimientos_descripcion CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
  CONSTRAINT chk_movimientos_estado CHECK (CHAR_LENGTH(TRIM(estado)) > 0)
) ENGINE=InnoDB COMMENT='Ingresos y gastos registrados por usuario en COP.';

-- Límites por usuario, categoría y ventana temporal exclusiva al final.
CREATE TABLE PRESUPUESTOS (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  usuario_id BIGINT UNSIGNED NOT NULL,
  categoria_id BIGINT UNSIGNED NOT NULL,
  monto_limite_cop DECIMAL(15,2) NOT NULL,
  periodo_inicio DATE NOT NULL,
  periodo_fin_exclusivo DATE NOT NULL,
  periodo_granularidad VARCHAR(32) NOT NULL,
  actualizado_en DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_presupuestos_usuario_periodo (usuario_id, periodo_inicio, periodo_fin_exclusivo),
  KEY idx_presupuestos_categoria (categoria_id),
  CONSTRAINT fk_presupuestos_usuario FOREIGN KEY (usuario_id)
    REFERENCES USUARIOS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT fk_presupuestos_categoria FOREIGN KEY (categoria_id)
    REFERENCES CATEGORIAS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_presupuestos_monto CHECK (monto_limite_cop > 0),
  CONSTRAINT chk_presupuestos_periodo CHECK (periodo_inicio < periodo_fin_exclusivo),
  CONSTRAINT chk_presupuestos_granularidad CHECK (CHAR_LENGTH(TRIM(periodo_granularidad)) > 0)
) ENGINE=InnoDB COMMENT='Límites de gasto por categoría y periodo.';

-- Objetivos de ahorro; saldo y avance se derivan de APORTES_META.
CREATE TABLE METAS (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  usuario_id BIGINT UNSIGNED NOT NULL,
  nombre VARCHAR(120) NOT NULL,
  objetivo_cop DECIMAL(15,2) NOT NULL,
  fecha_objetivo DATE NOT NULL,
  estado VARCHAR(32) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_metas_usuario_estado (usuario_id, estado),
  CONSTRAINT fk_metas_usuario FOREIGN KEY (usuario_id)
    REFERENCES USUARIOS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_metas_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
  CONSTRAINT chk_metas_objetivo CHECK (objetivo_cop > 0),
  CONSTRAINT chk_metas_estado CHECK (CHAR_LENGTH(TRIM(estado)) > 0)
) ENGINE=InnoDB COMMENT='Metas personales; el ahorro se calcula desde sus aportes.';

-- Historial de aportes de ahorro; no almacena saldo duplicado.
CREATE TABLE APORTES_META (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  meta_id BIGINT UNSIGNED NOT NULL,
  monto_cop DECIMAL(15,2) NOT NULL,
  fecha DATE NOT NULL,
  nota VARCHAR(500) NULL,
  PRIMARY KEY (id),
  KEY idx_aportes_meta_fecha (meta_id, fecha),
  CONSTRAINT fk_aportes_meta_meta FOREIGN KEY (meta_id)
    REFERENCES METAS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_aportes_meta_monto CHECK (monto_cop > 0)
) ENGINE=InnoDB COMMENT='Aportes individuales asociados a una meta.';

-- Snapshot generado por usuario y periodo; incluye valores agregados del DER.
CREATE TABLE REPORTES (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  usuario_id BIGINT UNSIGNED NOT NULL,
  periodo_inicio DATE NOT NULL,
  periodo_fin_exclusivo DATE NOT NULL,
  periodo_granularidad VARCHAR(32) NOT NULL,
  generado_en DATETIME(6) NOT NULL,
  ingresos_cop DECIMAL(15,2) NOT NULL,
  gastos_cop DECIMAL(15,2) NOT NULL,
  balance_cop DECIMAL(15,2) NOT NULL,
  tasa_ahorro DECIMAL(9,4) NULL,
  PRIMARY KEY (id),
  KEY idx_reportes_usuario_periodo (usuario_id, periodo_inicio, periodo_fin_exclusivo),
  CONSTRAINT fk_reportes_usuario FOREIGN KEY (usuario_id)
    REFERENCES USUARIOS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_reportes_periodo CHECK (periodo_inicio < periodo_fin_exclusivo),
  CONSTRAINT chk_reportes_importes CHECK (ingresos_cop >= 0 AND gastos_cop >= 0),
  CONSTRAINT chk_reportes_balance CHECK (balance_cop = ingresos_cop - gastos_cop),
  CONSTRAINT chk_reportes_tasa CHECK (
    (ingresos_cop = 0 AND tasa_ahorro IS NULL) OR
    (ingresos_cop > 0 AND tasa_ahorro = ROUND(((ingresos_cop - gastos_cop) / ingresos_cop) * 100, 4))
  ),
  CONSTRAINT chk_reportes_granularidad CHECK (CHAR_LENGTH(TRIM(periodo_granularidad)) > 0)
) ENGINE=InnoDB COMMENT='Snapshot financiero inmutable generado para un periodo.';

-- Desglose del gasto de un reporte por categoría.
CREATE TABLE REPORTE_GASTOS_CATEGORIA (
  reporte_id BIGINT UNSIGNED NOT NULL,
  categoria_id BIGINT UNSIGNED NOT NULL,
  gasto_cop DECIMAL(15,2) NOT NULL,
  PRIMARY KEY (reporte_id, categoria_id),
  KEY idx_reporte_gastos_categoria (categoria_id),
  CONSTRAINT fk_reporte_gastos_reporte FOREIGN KEY (reporte_id)
    REFERENCES REPORTES (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT fk_reporte_gastos_categoria FOREIGN KEY (categoria_id)
    REFERENCES CATEGORIAS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_reporte_gastos_monto CHECK (gasto_cop >= 0)
) ENGINE=InnoDB COMMENT='Agregados del snapshot de reporte por categoría.';

-- Series escalares de un reporte, identificadas por serie e inicio de intervalo.
CREATE TABLE REPORTE_SERIES (
  reporte_id BIGINT UNSIGNED NOT NULL,
  serie_codigo VARCHAR(64) NOT NULL,
  punto_inicio DATE NOT NULL,
  punto_fin_exclusivo DATE NOT NULL,
  valor DECIMAL(18,4) NOT NULL,
  PRIMARY KEY (reporte_id, serie_codigo, punto_inicio),
  CONSTRAINT fk_reporte_series_reporte FOREIGN KEY (reporte_id)
    REFERENCES REPORTES (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_reporte_series_codigo CHECK (CHAR_LENGTH(TRIM(serie_codigo)) > 0),
  CONSTRAINT chk_reporte_series_intervalo CHECK (punto_inicio < punto_fin_exclusivo)
) ENGINE=InnoDB COMMENT='Puntos escalares de series pertenecientes al snapshot.';

-- Recomendaciones informativas explicables, sin efecto transaccional financiero.
CREATE TABLE RECOMENDACIONES (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  usuario_id BIGINT UNSIGNED NOT NULL,
  tipo VARCHAR(32) NOT NULL,
  titulo VARCHAR(160) NOT NULL,
  explicacion TEXT NOT NULL,
  prioridad VARCHAR(32) NOT NULL,
  generada_en DATETIME(6) NOT NULL,
  vigente_hasta DATETIME(6) NULL,
  PRIMARY KEY (id),
  KEY idx_recomendaciones_usuario_generada (usuario_id, generada_en),
  CONSTRAINT fk_recomendaciones_usuario FOREIGN KEY (usuario_id)
    REFERENCES USUARIOS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_recomendaciones_vigencia CHECK (vigente_hasta IS NULL OR vigente_hasta >= generada_en),
  CONSTRAINT chk_recomendaciones_tipo CHECK (CHAR_LENGTH(TRIM(tipo)) > 0),
  CONSTRAINT chk_recomendaciones_titulo CHECK (CHAR_LENGTH(TRIM(titulo)) > 0),
  CONSTRAINT chk_recomendaciones_prioridad CHECK (CHAR_LENGTH(TRIM(prioridad)) > 0)
) ENGINE=InnoDB COMMENT='Recomendaciones personalizadas con vigencia.';

-- Evidencias escalares ordenadas de las recomendaciones.
CREATE TABLE RECOMENDACION_EVIDENCIAS (
  recomendacion_id BIGINT UNSIGNED NOT NULL,
  orden INT UNSIGNED NOT NULL,
  indicador_codigo VARCHAR(64) NOT NULL,
  tipo_valor VARCHAR(32) NOT NULL,
  valor_escalar TEXT NOT NULL,
  unidad VARCHAR(32) NULL,
  descripcion VARCHAR(500) NULL,
  PRIMARY KEY (recomendacion_id, orden),
  CONSTRAINT fk_recomendacion_evidencias_recomendacion FOREIGN KEY (recomendacion_id)
    REFERENCES RECOMENDACIONES (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_recomendacion_evidencias_indicador CHECK (CHAR_LENGTH(TRIM(indicador_codigo)) > 0),
  CONSTRAINT chk_recomendacion_evidencias_tipo CHECK (CHAR_LENGTH(TRIM(tipo_valor)) > 0)
) ENGINE=InnoDB COMMENT='Valores de evidencia escalares, sin estructura JSON opaca.';

-- Catálogo de cursos disponibles; URI apunta al recurso de contenido.
CREATE TABLE CURSOS (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  titulo VARCHAR(160) NOT NULL,
  descripcion TEXT NOT NULL,
  nivel VARCHAR(32) NOT NULL,
  duracion_minutos INT UNSIGNED NOT NULL,
  uri_contenido VARCHAR(2048) NOT NULL,
  estado_publicacion VARCHAR(32) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_cursos_publicacion_nivel (estado_publicacion, nivel),
  CONSTRAINT chk_cursos_titulo CHECK (CHAR_LENGTH(TRIM(titulo)) > 0),
  CONSTRAINT chk_cursos_descripcion CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
  CONSTRAINT chk_cursos_uri CHECK (CHAR_LENGTH(TRIM(uri_contenido)) > 0),
  CONSTRAINT chk_cursos_estado CHECK (CHAR_LENGTH(TRIM(estado_publicacion)) > 0)
) ENGINE=InnoDB COMMENT='Contenido educativo financiero publicado por administración.';

-- Consejos editoriales con periodo de vigencia opcionalmente acotado.
CREATE TABLE CONSEJOS (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  titulo VARCHAR(160) NOT NULL,
  contenido TEXT NOT NULL,
  tema VARCHAR(64) NOT NULL,
  vigencia_desde DATE NOT NULL,
  vigencia_hasta DATE NULL,
  estado_publicacion VARCHAR(32) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_consejos_publicacion_vigencia (estado_publicacion, vigencia_desde, vigencia_hasta),
  CONSTRAINT chk_consejos_titulo CHECK (CHAR_LENGTH(TRIM(titulo)) > 0),
  CONSTRAINT chk_consejos_contenido CHECK (CHAR_LENGTH(TRIM(contenido)) > 0),
  CONSTRAINT chk_consejos_tema CHECK (CHAR_LENGTH(TRIM(tema)) > 0),
  CONSTRAINT chk_consejos_vigencia CHECK (vigencia_hasta IS NULL OR vigencia_hasta >= vigencia_desde),
  CONSTRAINT chk_consejos_estado CHECK (CHAR_LENGTH(TRIM(estado_publicacion)) > 0)
) ENGINE=InnoDB COMMENT='Consejos financieros editoriales con vigencia y publicación.';

-- Eventos append-only por convención de aplicación; recurso polimórfico lógico.
CREATE TABLE AUDITORIAS (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  actor_usuario_id BIGINT UNSIGNED NULL,
  accion VARCHAR(32) NOT NULL,
  tipo_recurso VARCHAR(64) NOT NULL,
  id_recurso VARCHAR(128) NULL,
  instante DATETIME(6) NOT NULL,
  resultado VARCHAR(32) NOT NULL,
  correlacion_id VARCHAR(64) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_auditorias_actor_instante (actor_usuario_id, instante),
  KEY idx_auditorias_instante (instante),
  KEY idx_auditorias_recurso (tipo_recurso, id_recurso),
  CONSTRAINT fk_auditorias_actor FOREIGN KEY (actor_usuario_id)
    REFERENCES USUARIOS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_auditorias_accion CHECK (CHAR_LENGTH(TRIM(accion)) > 0),
  CONSTRAINT chk_auditorias_tipo_recurso CHECK (CHAR_LENGTH(TRIM(tipo_recurso)) > 0),
  CONSTRAINT chk_auditorias_resultado CHECK (CHAR_LENGTH(TRIM(resultado)) > 0),
  CONSTRAINT chk_auditorias_correlacion CHECK (CHAR_LENGTH(TRIM(correlacion_id)) > 0)
) ENGINE=InnoDB COMMENT='Evidencia de acciones; id_recurso no es una FK polimórfica.';

-- Atributos escalares seguros asociados a cada evento de auditoría.
CREATE TABLE AUDITORIA_DETALLES (
  auditoria_id BIGINT UNSIGNED NOT NULL,
  clave VARCHAR(64) NOT NULL,
  tipo_valor VARCHAR(32) NOT NULL,
  valor_escalar TEXT NOT NULL,
  PRIMARY KEY (auditoria_id, clave),
  CONSTRAINT fk_auditoria_detalles_auditoria FOREIGN KEY (auditoria_id)
    REFERENCES AUDITORIAS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_auditoria_detalles_tipo CHECK (CHAR_LENGTH(TRIM(tipo_valor)) > 0)
) ENGINE=InnoDB COMMENT='Detalles escalares sujetos a políticas de redacción.';

-- Catálogo versionado de artefactos documentales de Génesis.
CREATE TABLE DOCUMENTOS_GENESIS (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  titulo VARCHAR(200) NOT NULL,
  tipo_documento VARCHAR(32) NOT NULL,
  version VARCHAR(32) NOT NULL,
  uri_fuente VARCHAR(2048) NOT NULL,
  actualizado_en DATETIME(6) NOT NULL,
  estado VARCHAR(32) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_documentos_genesis_tipo_estado (tipo_documento, estado),
  CONSTRAINT chk_documentos_genesis_titulo CHECK (CHAR_LENGTH(TRIM(titulo)) > 0),
  CONSTRAINT chk_documentos_genesis_tipo CHECK (CHAR_LENGTH(TRIM(tipo_documento)) > 0),
  CONSTRAINT chk_documentos_genesis_version CHECK (CHAR_LENGTH(TRIM(version)) > 0),
  CONSTRAINT chk_documentos_genesis_uri CHECK (CHAR_LENGTH(TRIM(uri_fuente)) > 0),
  CONSTRAINT chk_documentos_genesis_estado CHECK (CHAR_LENGTH(TRIM(estado)) > 0)
) ENGINE=InnoDB COMMENT='Artefactos documentales versionados consultables por Génesis.';

-- Subtipo 1:1; PK también es FK al documento padre.
CREATE TABLE DIAGRAMAS_GENESIS (
  documento_id BIGINT UNSIGNED NOT NULL,
  tipo_diagrama VARCHAR(32) NOT NULL,
  formato_fuente VARCHAR(16) NOT NULL,
  uri_fuente_editable VARCHAR(2048) NOT NULL,
  uri_render VARCHAR(2048) NULL,
  PRIMARY KEY (documento_id),
  CONSTRAINT fk_diagramas_genesis_documento FOREIGN KEY (documento_id)
    REFERENCES DOCUMENTOS_GENESIS (id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_diagramas_genesis_tipo CHECK (CHAR_LENGTH(TRIM(tipo_diagrama)) > 0),
  CONSTRAINT chk_diagramas_genesis_formato CHECK (CHAR_LENGTH(TRIM(formato_fuente)) > 0),
  CONSTRAINT chk_diagramas_genesis_uri CHECK (CHAR_LENGTH(TRIM(uri_fuente_editable)) > 0)
) ENGINE=InnoDB COMMENT='Especialización documental para diagramas y sus recursos.';

-- Conjunto de módulos vinculados a cada diagrama.
CREATE TABLE DIAGRAMA_MODULOS (
  documento_id BIGINT UNSIGNED NOT NULL,
  modulo VARCHAR(32) NOT NULL,
  PRIMARY KEY (documento_id, modulo),
  CONSTRAINT fk_diagrama_modulos_diagrama FOREIGN KEY (documento_id)
    REFERENCES DIAGRAMAS_GENESIS (documento_id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_diagrama_modulos_codigo CHECK (CHAR_LENGTH(TRIM(modulo)) > 0)
) ENGINE=InnoDB COMMENT='Módulos asociados a un diagrama; no duplica códigos.';

-- Códigos trazados contra documentación externa, por eso no hay FK de requisito.
CREATE TABLE DIAGRAMA_REQUISITOS (
  documento_id BIGINT UNSIGNED NOT NULL,
  requisito_codigo VARCHAR(32) NOT NULL,
  PRIMARY KEY (documento_id, requisito_codigo),
  CONSTRAINT fk_diagrama_requisitos_diagrama FOREIGN KEY (documento_id)
    REFERENCES DIAGRAMAS_GENESIS (documento_id) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_diagrama_requisitos_codigo CHECK (CHAR_LENGTH(TRIM(requisito_codigo)) > 0)
) ENGINE=InnoDB COMMENT='Trazabilidad documental a requisitos versionados.';
