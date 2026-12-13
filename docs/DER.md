# Diseño Entidad–Relación de FinanSmart

**Versión:** 1.0 · **Estado:** base lógica para normalización y `schema.sql` · **Moneda:** COP

## 1. Propósito y fuentes

Este DER convierte el catálogo conceptual de [UML.md](../../../docs/UML.md) en relaciones persistentes, claves, restricciones e integridades referenciales. La línea base funcional es RF-001–RF-042 y CU-001–CU-042; las reglas de negocio RN-001–RN-042 concretan validaciones funcionales y RN-043–RN-062 recogen restricciones no funcionales. RNF-001–RNF-020 se aplican transversalmente. CU-043 es un caso de apoyo para auditoría, sin RF independiente.

Las vistas editables son [DER-General.puml](../../../docs/diagramas/der/DER-General.puml) y [DER-General.mmd](../../../docs/diagramas/der/DER-General.mmd). Render del modelo:

![DER — modelo entidad-relación de FinanSmart](../../../docs/diagramas/der/DER-General.svg)

Este diseño es lógico: fija identificadores y dependencias, pero no especifica aún longitudes SQL, índices físicos ni el motor de almacenamiento. No reemplaza el proceso de normalización ni el futuro `schema.sql`.

## 2. Decisiones de transformación

- Cada `id` UML se materializa como PK simple, salvo relaciones de unión y listas de valores, cuyas claves son compuestas. Los identificadores físicos propuestos son enteros positivos; la estrategia de generación se decide en `schema.sql`.
- `Periodo` es un objeto de valor, no una entidad: se descompone en `periodo_inicio`, `periodo_fin_exclusivo` y `periodo_granularidad` dentro de Presupuesto y Reporte.
- `Rol.permisos` se normaliza en `PERMISOS` y `ROLES_PERMISOS`. `Auditoria.detalleSeguro`, `Sesion.contextoCliente`, `Reporte.gastosPorCategoria`, `Reporte.series`, `Recomendacion.evidencias` y `DiagramaGenesis.modulos/baselineRefs` son multivaluados y no se guardan como listas ni documentos JSON en las tablas principales.
- Las asociaciones de Usuario con sus datos no autorizan borrado en cascada. Las bajas de movimientos y metas conservan historia según RNF-018 y reglas de retención; una operación física debe quedar bloqueada si rompe evidencia o referencias.
- `gastadoCOP`, `porcentajeUso`, `estado` de Presupuesto, `ahorradoCOP` y `porcentajeAvance` de Meta son derivados. No se persisten como valores editables; se obtienen de movimientos/aportes. `Reporte` sí es un snapshot: sus totales y agregados representan el resultado al momento `generadoEn`.
- Las dependencias de servicios (ServicioAutenticacion, ServicioReporte, MotorRecomendaciones, ServicioAuditoria y ServicioGenesis) son comportamentales y no se convierten en tablas.
- El tipo e ID del recurso de Auditoria forman una referencia lógica polimórfica: no son FK a todas las entidades. `REQUISITO_CODIGO` en trazabilidad Génesis también referencia códigos documentales externos; solo será FK si se crea un catálogo persistente de requisitos.

## 3. Entidades y atributos

Tipos conceptuales: `Id` se implementará como entero positivo; `Decimal` como decimal exacto; `Instant` como fecha-hora UTC; `LocalDate` como fecha; `Boolean` y estados como dominios controlados (`CHECK`/`ENUM` o catálogo). `?` significa nullable. Las listas de columnas sin marca de nulabilidad son obligatorias.

### Identidad y seguridad

| Relación | Atributos (PK, FK, UK) | Restricciones principales |
|---|---|---|
| **ROLES** | `id` PK; `nombre`; `activo` | `nombre` único y no vacío. Un Usuario tiene exactamente un rol vigente. |
| **PERMISOS** | `codigo` PK; `descripcion` | `codigo` estable y único. La lista válida se deriva de capacidades autorizadas. |
| **ROLES_PERMISOS** | `rol_id` PK/FK → ROLES; `permiso_codigo` PK/FK → PERMISOS | PK compuesta; impide repetir el mismo permiso en un rol. |
| **USUARIOS** | `id` PK; `rol_id` FK → ROLES; `nombre_completo`; `correo_normalizado` UK; `hash_credencial`; `estado_cuenta`; `fecha_registro`; `zona_horaria` | Correo único después de normalización. Nunca almacenar contraseña en claro. `rol_id` y estado obligatorios. |
| **SESIONES** | `id` PK; `usuario_id` FK → USUARIOS; `token_digest` UK; `emitida_en`; `expira_en`; `revocada_en`? | `expira_en > emitida_en`; token digest único. La vigencia se deriva de expiración y revocación. |
| **SESION_CONTEXTO** | `sesion_id` PK/FK → SESIONES; `clave` PK; `tipo_valor`; `valor_escalar` | Una fila por dato escalar aprobado de `ClientContext`; no almacenar tokens ni secretos. Estructura final sujeta al diccionario de datos. |

### Dominio financiero

| Relación | Atributos (PK, FK, UK) | Restricciones principales |
|---|---|---|
| **CATEGORIAS** | `id` PK; `nombre`; `tipo_movimiento`; `descripcion`?; `color`; `activa` | Tipo limitado a ingreso/gasto. Color validado como token/valor permitido. La baja desactiva y conserva referencias. Unicidad de nombre por tipo es una decisión pendiente, no se asume como regla aprobada. |
| **MOVIMIENTOS** | `id` PK; `usuario_id` FK → USUARIOS; `categoria_id`; `tipo`; `fecha`; `monto_cop`; `descripcion`; `creado_en`; `actualizado_en`; `estado` | `monto_cop > 0`; `tipo` ingreso/gasto; la categoría debe admitir el mismo tipo; COP; fechas y descripción válidas. Para MySQL, evaluar FK compuesta `(categoria_id, tipo)` → `(CATEGORIAS.id, tipo_movimiento)` con clave candidata correspondiente. |
| **PRESUPUESTOS** | `id` PK; `usuario_id` FK → USUARIOS; `categoria_id` FK → CATEGORIAS; `monto_limite_cop`; `periodo_inicio`; `periodo_fin_exclusivo`; `periodo_granularidad`; `actualizado_en` | `monto_limite_cop > 0`; inicio anterior al fin exclusivo; categoría de gasto. UK candidata `(usuario_id, categoria_id, periodo_inicio, periodo_fin_exclusivo, periodo_granularidad)` para impedir dos límites iguales en la misma ventana. |
| **METAS** | `id` PK; `usuario_id` FK → USUARIOS; `nombre`; `objetivo_cop`; `fecha_objetivo`; `estado` | `objetivo_cop > 0`; nombre obligatorio. Estado de cierre/cancelación preserva historia. El ahorro no se duplica aquí. |
| **APORTES_META** | `id` PK; `meta_id` FK → METAS; `monto_cop`; `fecha`; `nota`? | `monto_cop > 0`; cada aporte pertenece a exactamente una meta. No mantener un saldo editable en la fila de Meta. |

### Reportes y recomendaciones

| Relación | Atributos (PK, FK, UK) | Restricciones principales |
|---|---|---|
| **REPORTES** | `id` PK; `usuario_id` FK → USUARIOS; `periodo_inicio`; `periodo_fin_exclusivo`; `periodo_granularidad`; `generado_en`; `ingresos_cop`; `gastos_cop`; `balance_cop`; `tasa_ahorro`? | Snapshot inmutable del usuario y período. `inicio < fin_exclusivo`; importes no negativos; balance = ingresos − gastos. Tasa no definida cuando ingresos = 0. El balance y tasa son resultados del mismo snapshot, no valores modificables por separado. |
| **REPORTE_GASTOS_CATEGORIA** | `reporte_id` PK/FK → REPORTES; `categoria_id` PK/FK → CATEGORIAS; `gasto_cop` | Materializa el mapa Categoria→Decimal. `gasto_cop >= 0`; PK compuesta evita dos importes para la categoría en el mismo reporte. |
| **REPORTE_SERIES** | `reporte_id` PK/FK → REPORTES; `serie_codigo` PK; `punto_inicio` PK; `punto_fin_exclusivo`; `valor` | Descompone cada `PuntoSerie` en un código de métrica, intervalo y valor escalar para que el snapshot sea reproducible. `serie_codigo` determina unidad/semántica; incluir atributos de punto en el diccionario y UML antes de schema.sql. |
| **RECOMENDACIONES** | `id` PK; `usuario_id` FK → USUARIOS; `tipo`; `titulo`; `explicacion`; `prioridad`; `generada_en`; `vigente_hasta`? | Vigencia final posterior o igual a generación. Es información, nunca una transacción financiera. |
| **RECOMENDACION_EVIDENCIAS** | `recomendacion_id` PK/FK → RECOMENDACIONES; `orden` PK; `indicador_codigo`; `tipo_valor`; `valor_escalar`; `unidad`?; `descripcion`? | Normaliza la lista explicativa sin JSON. `IndicadorFinanciero` no define aún su estructura; confirmar los códigos y semántica del valor antes de schema.sql. |

### Educación, auditoría y Génesis

| Relación | Atributos (PK, FK, UK) | Restricciones principales |
|---|---|---|
| **CURSOS** | `id` PK; `titulo`; `descripcion`; `nivel`; `duracion_minutos`; `uri_contenido`; `estado_publicacion` | Duración no negativa, URI validada y contenido no vacío; publicación controlada por rol. |
| **CONSEJOS** | `id` PK; `titulo`; `contenido`; `tema`; `vigencia_desde`; `vigencia_hasta`?; `estado_publicacion` | Contenido sanitizado; si existe fin, no anterior al inicio; publicación controlada por rol. |
| **AUDITORIAS** | `id` PK; `actor_usuario_id` FK nullable → USUARIOS; `accion`; `tipo_recurso`; `id_recurso`?; `instante`; `resultado`; `correlacion_id` | Append-only; actor opcional para eventos del sistema. `tipo_recurso` + `id_recurso` es referencia lógica, sin FK polimórfica. No registrar secretos ni payload financiero completo. |
| **AUDITORIA_DETALLES** | `auditoria_id` PK/FK → AUDITORIAS; `clave` PK; `tipo_valor`; `valor_escalar` | Un par clave/valor escalar por fila; no usar JSON libre. Reglas de redacción y tipos permitidos se concretan en schema.sql. |
| **DOCUMENTOS_GENESIS** | `id` PK; `titulo`; `tipo_documento`; `version`; `uri_fuente`; `actualizado_en`; `estado` | Cada registro representa una versión del artefacto; formato/tipo/versionado se restringe a catálogos controlados. |
| **DIAGRAMAS_GENESIS** | `documento_id` PK/FK → DOCUMENTOS_GENESIS; `tipo_diagrama`; `formato_fuente`; `uri_fuente_editable`; `uri_render`? | Subtipo 1:1 de DOCUMENTOS_GENESIS. La PK es simultáneamente FK; un documento puede no ser diagrama. |
| **DIAGRAMA_MODULOS** | `documento_id` PK/FK → DIAGRAMAS_GENESIS; `modulo` PK | Tabla de unión para `Set<ModuloSistema>`; no duplica un módulo en un diagrama. |
| **DIAGRAMA_REQUISITOS** | `documento_id` PK/FK → DIAGRAMAS_GENESIS; `requisito_codigo` PK | Tabla de unión para `baselineRefs`. El código se valida contra `docs/RequisitosFuncionales.md`, `docs/RequisitosNoFuncionales.md` y reglas; no es FK hasta existir registro relacional de requisitos. |

## 4. Cardinalidades y claves foráneas

| Relación lógica | Cardinalidad | Implementación |
|---|---|---|
| Rol–Usuario | Rol 1 ↔ Usuario 0..*; cada Usuario 1 Rol | `USUARIOS.rol_id NOT NULL` → `ROLES.id` |
| Rol–Permiso | 0..* ↔ 0..* | `ROLES_PERMISOS` con PK compuesta |
| Usuario–Sesión | Usuario 1 ↔ Sesión 0..* | `SESIONES.usuario_id NOT NULL` |
| Usuario–Movimiento/Presupuesto/Meta/Reporte/Recomendación | Usuario 1 ↔ entidad 0..* | FK `usuario_id` obligatoria; sin borrado en cascada |
| Categoría–Movimiento | Categoría 1 ↔ Movimiento 0..* | FK a categoría; FK compuesta para igualdad de tipo recomendada |
| Categoría–Presupuesto | Categoría 1 ↔ Presupuesto 0..* | FK a categoría; validar que sea categoría de gasto |
| Meta–AporteMeta | Meta 1 ↔ Aporte 0..* | `APORTES_META.meta_id NOT NULL` |
| Reporte–Periodo | Reporte 1 ↔ Periodo 1 | Valor compuesto en REPORTES, no tabla Periodos |
| Reporte–Categoría | 0..* ↔ 0..* (solo categorías presentes en el snapshot) | `REPORTE_GASTOS_CATEGORIA` |
| Reporte–PuntoSerie | Reporte 1 ↔ 0..* puntos | `REPORTE_SERIES`; clave `(reporte_id, serie_codigo, punto_inicio)` |
| Usuario–Auditoría como actor | Usuario 0..1 por evento; Usuario 0..* eventos | `AUDITORIAS.actor_usuario_id NULL` → USUARIOS |
| Auditoría–detalle | Auditoría 1 ↔ detalle 0..* | `AUDITORIA_DETALLES.auditoria_id` |
| Documento–Diagrama | Documento 0..1 subtipo Diagrama; cada Diagrama 1 Documento | `DIAGRAMAS_GENESIS.documento_id PK/FK` |
| Diagrama–Módulo/Requisito | 0..* ↔ 0..* | Tablas de unión `DIAGRAMA_MODULOS` y `DIAGRAMA_REQUISITOS` |

Todas las demás FK son obligatorias salvo las marcadas `?` o nullable. Se recomienda `ON DELETE RESTRICT` como valor inicial para tablas históricas y catálogos; cualquier política de retención/borrado/anónimo debe aprobarse antes de reemplazarla.

## 5. Reglas de integridad y validación

1. **Identidad:** correo se canoniza antes de la restricción UNIQUE; credenciales se almacenan únicamente como hash. Un rol no debe desactivarse si deja usuarios sin rol vigente.
2. **Movimientos:** importe estrictamente positivo; `tipo` coincide con `Categoria.tipoMovimiento`; solo categoría activa admite nuevos registros; estado de baja conserva el rastro. La propiedad se obtiene del usuario autenticado, nunca del ID enviado por cliente.
3. **Presupuestos:** aplican a gasto, monto positivo y ventana válida. Consumo = suma de movimientos de gasto del mismo usuario/categoría cuya fecha esté en `[periodo_inicio, periodo_fin_exclusivo)`. `gastadoCOP`, `porcentajeUso` y `EstadoPresupuesto` se calculan; umbrales 80%/100% proceden de reglas presupuestarias.
4. **Metas:** el saldo es `SUM(APORTES_META.monto_cop)` y el avance se deriva de saldo/objetivo. No debe existir un `ahorrado_cop` concurrente que pueda divergir de los aportes.
5. **Reportes:** snapshots no cambian después de generados; montos son COP exactos. `tasa_ahorro = (ingresos − gastos) / ingresos × 100`; si ingresos = 0, almacenar NULL. Los totales por categoría concilian con el total de gastos cuando la métrica incluye todo el período.
6. **Auditoría:** eventos y detalles son insert-only para funciones de negocio. La eliminación/retención física depende de política aprobada; los detalles excluyen hash, tokens, credenciales y datos personales innecesarios.
7. **Categorías y contenido:** desactivar o retirar conserva referencias históricas. Edición/publicación requiere rol autorizado y produce evento de auditoría.
8. **Valores de conjunto:** `tipo_movimiento`, `estado_cuenta`, estados de registro, prioridad, nivel, tema, acción, resultado y granularidad se restringen a vocabularios acordados; mantenerlos en `CHECK` o tablas catálogo, no texto libre.

## 6. Decisiones pendientes antes de `schema.sql`

- Precisar longitudes, collation/case-fold del correo, dominios de estados, colores, zona horaria y granularidad exacta de `Periodo`.
- Confirmar unicidad de nombre de categoría global o por tipo y la política de categorías globales frente a personales; UML actual modela catálogo compartido.
- Definir `ClientContext`, `IndicadorFinanciero` y `PuntoSerie` como valores atómicos en UML/diccionario. No convertirlos a JSON opaco; decidir si el contexto de sesión o los puntos se persisten.
- Confirmar inmutabilidad y retención de snapshots de Reporte/recomendaciones, junto con la supresión de datos asociados a Usuario.
- Aprobar unicidad presupuesto/periodo, manejo de concurrencia para recalcular presupuesto/metas y transacción/outbox atómica entre mutación y auditoría.
- Definir si requisitos y sus versiones se registran en base de datos o se resuelven desde los documentos versionados; actualmente `DIAGRAMA_REQUISITOS.requisito_codigo` es referencia documental.
- Acordar FK compuesta/trigger para asegurar el tipo de categoría en movimientos y gasto en presupuestos en el motor SQL elegido.

## 7. Trazabilidad funcional por agregado

| Área/tablas | Requisitos funcionales | Reglas principales |
|---|---|---|
| Roles, permisos, usuarios, sesiones | RF-001–RF-003, RF-034, RF-038 | RN-001–RN-003, RN-034, RN-038, RN-043–RN-044, RN-060 |
| Categorías y movimientos | RF-004–RF-010, RF-035 | RN-004–RN-010, RN-035, RN-055, RN-058 |
| Presupuestos | RF-011–RF-016 | RN-011–RN-016 |
| Metas y aportes | RF-017–RF-022 | RN-017–RN-022 |
| Reportes y métricas | RF-023–RF-030, RF-039 | RN-023–RN-030, RN-039 |
| Recomendaciones | RF-033 | RN-033 |
| Cursos y consejos | RF-031–RF-032, RF-036–RF-037 | RN-031–RN-032, RN-036–RN-037 |
| Auditoría | RF-006–RF-007, RF-020, RF-034–RF-038; CU-043 | RNF-018, RNF-020; RN-060, RN-062 |
| Artefactos Génesis | RF-040–RF-042 | RN-040–RN-042 |

Las restricciones de calidad RNF-001–RNF-020 —seguridad, integridad referencial, 3FN, disponibilidad, desempeño, respaldo y mantenibilidad— condicionan todas las relaciones y no generan tablas automáticamente.
