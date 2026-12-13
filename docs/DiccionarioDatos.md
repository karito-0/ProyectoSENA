
# Diccionario de Datos de FinanSmart

## Introducción

Este diccionario especifica los campos, tipos MySQL propuestos, nulabilidad, claves y restricciones para las 24 relaciones del [DER aprobado](../../../docs/DER.md). Los nombres y relaciones se mantienen según DER y UML; no se añaden entidades ni atributos. Los tamaños físicos se proponen donde el modelo lógico no los determina y deberán ratificarse al preparar `schema.sql`.

`PK`: clave primaria; `FK`: clave foránea; `NN`: obligatorio (`NOT NULL`); `UQ`: único. `UQ candidata` indica la clave candidata señalada en el DER, pendiente de aprobación. En longitud, `VARCHAR(n)` significa caracteres máximos, `DECIMAL(p,s)` precisión y escala, e `INT/BIGINT` tamaño físico. Una celda `—` no agrega una restricción que el DER no declara.

### Convenciones físicas comunes

- Identificadores UML se proponen como `BIGINT UNSIGNED` (64 bits); claves FK deben usar el mismo tipo y signo que la PK referida.
- Importes COP se proponen como `DECIMAL(15,2)`, sin `FLOAT`/`DOUBLE`. Tasas y valores de series admiten más decimales conforme a sus unidades.
- `LocalDate` se representa como `DATE`; `Instant` como `DATETIME(6)` almacenado en UTC por convención de aplicación. `DATETIME` no guarda zona horaria.
- `Boolean` usa `BOOLEAN` (alias MySQL de `TINYINT(1)`) y solo admite 0/1.
- `VARCHAR` y `TEXT` usan `utf8mb4`. Los estados/códigos con vocabularios aún no definidos se dejan como `VARCHAR` con validación de dominio, no como `ENUM` inventado.
- Las FK adoptan `ON DELETE RESTRICT` como opción inicial para preservar historia. No aplicar borrado en cascada. La política para anonimizar o purgar datos se rige por la retención pendiente del DER.
- Para que `CHECK` se aplique, el servidor objetivo debe ser MySQL 8.0.16 o posterior; versiones anteriores aceptaban sintaxis de `CHECK` sin hacerla cumplir ([manual MySQL, CHECK constraints](https://dev.mysql.com/doc/refman/8.0/en/create-table-check-constraints.html)).

---

# TABLA: ROLES

## Descripción

Catálogo de roles que agrupa capacidades autorizadas asignables a usuarios.

## Relaciones

- `ROLES 1:N USUARIOS` mediante `USUARIOS.rol_id`.
- `ROLES N:M PERMISOS` resuelta por `ROLES_PERMISOS`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador del rol. |
| nombre | VARCHAR | 30 | — | — | Sí | Sí | Nombre único del rol. |
| activo | BOOLEAN | 1 bit lógico | — | — | Sí | — | Indica si el rol puede asignarse/autorizar. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** ninguna.
- **UNIQUE:** `nombre`.
- **CHECK:** `activo IN (0,1)`; el nombre no vacío puede validarse con `CHECK`.
- **NOT NULL:** `id`, `nombre`, `activo`.

## Reglas de negocio relacionadas

- **RN:** RN-001, RN-002, RN-034, RN-038, RN-043, RN-044.
- **RF:** RF-001, RF-002, RF-034, RF-038, RF-039.
- **CU:** CU-001, CU-002, CU-034, CU-038, CU-039.

## Observaciones Técnicas

El rol inicial y las capacidades asignables se validan en servidor; impedir desactivar un rol todavía asignado como vigente.

---

# TABLA: PERMISOS

## Descripción

Catálogo de códigos de permiso que pueden concederse a roles.

## Relaciones

- `PERMISOS 1:N ROLES_PERMISOS`; cada permiso puede aparecer en varios roles.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| codigo | VARCHAR | 64 | Sí | — | Sí | — | Código estable del permiso. |
| descripcion | VARCHAR | 255 | — | — | Sí | — | Explicación funcional del permiso. |

## Restricciones

- **PRIMARY KEY:** `codigo`.
- **FOREIGN KEY:** ninguna.
- **UNIQUE:** la PK garantiza unicidad de `codigo`.
- **CHECK:** `codigo` y `descripcion` no vacíos, si se requiere validar contenido no blanco.
- **NOT NULL:** `codigo`, `descripcion`.

## Reglas de negocio relacionadas

- **RN:** RN-001, RN-002, RN-034, RN-038, RN-043, RN-044.
- **RF:** RF-001, RF-002, RF-034, RF-038, RF-039.
- **CU:** CU-001, CU-002, CU-034, CU-038, CU-039.

## Observaciones Técnicas

El conjunto de códigos permitidos debe ser controlado por la aplicación y versionado; no aceptar permisos arbitrarios suministrados por el cliente.

---

# TABLA: ROLES_PERMISOS

## Descripción

Relación asociativa que materializa el conjunto de permisos asignados a cada rol.

## Relaciones

- `ROLES 1:N ROLES_PERMISOS` mediante `rol_id`.
- `PERMISOS 1:N ROLES_PERMISOS` mediante `permiso_codigo`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| rol_id | BIGINT UNSIGNED | 64 bits | Sí | Sí | Sí | — | Rol al que se concede el permiso. |
| permiso_codigo | VARCHAR | 64 | Sí | Sí | Sí | — | Código del permiso concedido. |

## Restricciones

- **PRIMARY KEY:** `(rol_id, permiso_codigo)`.
- **FOREIGN KEY:** `rol_id` → `ROLES.id`; `permiso_codigo` → `PERMISOS.codigo`.
- **UNIQUE:** la PK impide repetir el mismo permiso dentro del rol.
- **CHECK:** ninguno adicional.
- **NOT NULL:** ambos campos (implícito en PK).

## Reglas de negocio relacionadas

- **RN:** RN-001, RN-002, RN-034, RN-038, RN-043, RN-044.
- **RF:** RF-001, RF-002, RF-034, RF-038, RF-039.
- **CU:** CU-001, CU-002, CU-034, CU-038, CU-039.

## Observaciones Técnicas

Usar `RESTRICT` para conservar integridad; retirar una asignación mediante operación autorizada y auditable.

---

# TABLA: USUARIOS

## Descripción

Identidad de una persona usuaria, su cuenta y el rol vigente.

## Relaciones

- Cada usuario pertenece a exactamente un `ROL`; un rol puede asignarse a varios usuarios.
- Un usuario puede tener varias `SESIONES`, `MOVIMIENTOS`, `PRESUPUESTOS`, `METAS`, `REPORTES` y `RECOMENDACIONES`.
- `AUDITORIAS.actor_usuario_id` puede referenciar al usuario.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador del usuario. |
| rol_id | BIGINT UNSIGNED | 64 bits | — | Sí | Sí | — | Rol vigente del usuario. |
| nombre_completo | VARCHAR | 120 | — | — | Sí | — | Nombre completo. |
| correo_normalizado | VARCHAR | 254 | — | — | Sí | Sí | Correo canonizado para autenticación y unicidad. |
| hash_credencial | VARCHAR | 255 | — | — | Sí | — | Hash de la credencial; nunca almacenar secreto en claro. |
| estado_cuenta | VARCHAR | 32 | — | — | Sí | — | Estado controlado de la cuenta. |
| fecha_registro | DATETIME(6) | microsegundos | — | — | Sí | — | Instante de registro UTC. |
| zona_horaria | VARCHAR | 64 | — | — | Sí | — | Zona horaria IANA de preferencia. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** `rol_id` → `ROLES.id`.
- **UNIQUE:** `correo_normalizado` después de canonicalizarlo.
- **CHECK:** `CHAR_LENGTH(nombre_completo) >= 2`; estado dentro del dominio aprobado.
- **NOT NULL:** todos los campos listados.

## Reglas de negocio relacionadas

- **RN:** RN-001–RN-003, RN-034, RN-038, RN-043–RN-044.
- **RF:** RF-001–RF-003, RF-023–RF-034, RF-038–RF-039.
- **CU:** CU-001–CU-003, CU-023–CU-034, CU-038–CU-039.

## Observaciones Técnicas

La canonicalización (espacios, mayúsculas y normalización acordada) debe ejecutarse antes de UNIQUE. La collation por sí sola no sustituye dicha regla. Proteger `hash_credencial` de consultas y exportaciones no autorizadas.

---

# TABLA: SESIONES

## Descripción

Registro de sesiones autenticadas, su expiración y revocación.

## Relaciones

- `USUARIOS 1:N SESIONES` mediante `usuario_id`.
- `SESIONES 1:N SESION_CONTEXTO` mediante `id`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador de sesión. |
| usuario_id | BIGINT UNSIGNED | 64 bits | — | Sí | Sí | — | Usuario propietario. |
| token_digest | VARCHAR | 255 | — | — | Sí | Sí | Digest del token; no almacenar el token en claro. |
| emitida_en | DATETIME(6) | microsegundos | — | — | Sí | — | Instante UTC de emisión. |
| expira_en | DATETIME(6) | microsegundos | — | — | Sí | — | Instante UTC de expiración. |
| revocada_en | DATETIME(6) | microsegundos | — | — | No | — | Instante UTC de revocación; NULL si no está revocada. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** `usuario_id` → `USUARIOS.id`.
- **UNIQUE:** `token_digest`.
- **CHECK:** `expira_en > emitida_en`.
- **NOT NULL:** `id`, `usuario_id`, `token_digest`, `emitida_en`, `expira_en`; `revocada_en` nullable.

## Reglas de negocio relacionadas

- **RN:** RN-001–RN-003, RN-043–RN-044, RN-060–RN-061.
- **RF:** RF-001–RF-003.
- **CU:** CU-001–CU-003.

## Observaciones Técnicas

Las sesiones deben revocarse del lado servidor. Mantener digest y marcas UTC; no registrar credenciales, cookies ni tokens en contexto de sesión o auditoría.

---

# TABLA: SESION_CONTEXTO

## Descripción

Detalle escalar para los valores aprobados de `ClientContext`, separado del registro principal de sesión.

## Relaciones

- `SESIONES 1:N SESION_CONTEXTO`; cada dato de contexto pertenece a una sesión.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| sesion_id | BIGINT UNSIGNED | 64 bits | Sí | Sí | Sí | — | Sesión a la que pertenece el dato. |
| clave | VARCHAR | 64 | Sí | — | Sí | — | Nombre del dato escalar de contexto. |
| tipo_valor | VARCHAR | 32 | — | — | Sí | — | Dominio/tipo del valor serializado. |
| valor_escalar | TEXT | hasta 65 KB | — | — | Sí | — | Representación textual de un único valor escalar. |

## Restricciones

- **PRIMARY KEY:** `(sesion_id, clave)`.
- **FOREIGN KEY:** `sesion_id` → `SESIONES.id`.
- **UNIQUE:** PK compuesta.
- **CHECK:** `clave` y `tipo_valor` no vacíos.
- **NOT NULL:** todos los campos.

## Reglas de negocio relacionadas

- **RN:** RN-001–RN-003, RN-043–RN-044.
- **RF:** RF-001–RF-003.
- **CU:** CU-001–CU-003.

## Observaciones Técnicas

La estructura real de `ClientContext` sigue pendiente de diccionario. Fijar claves y valores permitidos antes de producción y excluir datos secretos o innecesarios.

---

# TABLA: CATEGORIAS

## Descripción

Catálogo compartido que clasifica movimientos por tipo de flujo y sirve como dimensión para presupuestos y reportes.

## Relaciones

- Una categoría puede clasificar muchos `MOVIMIENTOS` y aparecer en varios `PRESUPUESTOS`.
- Una categoría puede integrar muchos `REPORTE_GASTOS_CATEGORIA`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador de categoría. |
| nombre | VARCHAR | 80 | — | — | Sí | — | Nombre visible de la categoría. |
| tipo_movimiento | ENUM | valores: INGRESO, GASTO | — | — | Sí | — | Tipo de movimiento que admite. |
| descripcion | TEXT | hasta 65 KB | — | — | No | — | Descripción opcional. |
| color | VARCHAR | 32 | — | — | Sí | — | Token/valor visual aprobado. |
| activa | BOOLEAN | 1 bit lógico | — | — | Sí | — | Indica si se permite asignación nueva. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** ninguna.
- **UNIQUE:** no se declara unicidad de nombre; queda pendiente definir ámbito global/persona.
- **CHECK:** `activa IN (0,1)`; valores de `tipo_movimiento` limitados al ENUM.
- **NOT NULL:** `id`, `nombre`, `tipo_movimiento`, `color`, `activa`; `descripcion` nullable.

## Reglas de negocio relacionadas

- **RN:** RN-004–RN-005, RN-010–RN-016, RN-026, RN-035, RN-055, RN-058.
- **RF:** RF-004–RF-005, RF-010–RF-016, RF-026, RF-035.
- **CU:** CU-004–CU-005, CU-010–CU-016, CU-026, CU-035.

## Observaciones Técnicas

No borrar categorías usadas históricamente; desactivarlas. La FK compuesta para compatibilidad de tipo requiere clave candidata `(id, tipo_movimiento)` si se implementa en el DDL.

---

# TABLA: MOVIMIENTOS

## Descripción

Ingreso o gasto perteneciente a un usuario, clasificado por categoría y conservado con su estado e historial temporal.

## Relaciones

- `USUARIOS 1:N MOVIMIENTOS` mediante `usuario_id`.
- `CATEGORIAS 1:N MOVIMIENTOS` mediante `categoria_id`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador del movimiento. |
| usuario_id | BIGINT UNSIGNED | 64 bits | — | Sí | Sí | — | Propietario. |
| categoria_id | BIGINT UNSIGNED | 64 bits | — | Sí | Sí | — | Categoría asignada. |
| tipo | ENUM | valores: INGRESO, GASTO | — | —* | Sí | — | Sentido del movimiento. |
| fecha | DATE | — | — | — | Sí | — | Fecha financiera local. |
| monto_cop | DECIMAL | 15,2 | — | — | Sí | — | Monto positivo en pesos colombianos. |
| descripcion | VARCHAR | 500 | — | — | Sí | — | Descripción del movimiento. |
| creado_en | DATETIME(6) | microsegundos | — | — | Sí | — | Instante de creación UTC. |
| actualizado_en | DATETIME(6) | microsegundos | — | — | Sí | — | Instante de última actualización UTC. |
| estado | VARCHAR | 32 | — | — | Sí | — | Estado del registro, incluido el estado de baja lógica acordado. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** `usuario_id` → `USUARIOS.id`; `categoria_id` → `CATEGORIAS.id`.
- **UNIQUE:** no se declara clave única de negocio adicional.
- **CHECK:** `monto_cop > 0`; tipo limitado al ENUM. La categoría debe admitir el mismo tipo y estar activa para nuevas asignaciones.
- **NOT NULL:** todos los campos.

## Reglas de negocio relacionadas

- **RN:** RN-004–RN-010, RN-014, RN-023–RN-030, RN-033, RN-055, RN-058.
- **RF:** RF-004–RF-010, RF-014, RF-023–RF-030, RF-033.
- **CU:** CU-004–CU-010, CU-014, CU-023–CU-030, CU-033.

## Observaciones Técnicas

La aplicación toma el usuario autenticado, no confía en `usuario_id` enviado por cliente. `*` Si se fuerza igualdad de tipo mediante FK compuesta `(categoria_id, tipo)`, `tipo` también será parte de esa FK y CATEGORIAS requerirá clave candidata `(id, tipo_movimiento)`; el DER identifica esta como decisión de implementación. La redundancia de tipo queda identificada en Normalizacion.md. Usar baja lógica para preservar auditoría.

---

# TABLA: PRESUPUESTOS

## Descripción

Límite de gasto definido por usuario, categoría y período.

## Relaciones

- `USUARIOS 1:N PRESUPUESTOS`.
- `CATEGORIAS 1:N PRESUPUESTOS`.
- `Periodo` se almacena como tres columnas atómicas, sin tabla independiente.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador del presupuesto. |
| usuario_id | BIGINT UNSIGNED | 64 bits | — | Sí | Sí | Candidata* | Usuario propietario. |
| categoria_id | BIGINT UNSIGNED | 64 bits | — | Sí | Sí | Candidata* | Categoría de gasto. |
| monto_limite_cop | DECIMAL | 15,2 | — | — | Sí | — | Límite positivo en COP. |
| periodo_inicio | DATE | — | — | — | Sí | Candidata* | Inicio inclusivo. |
| periodo_fin_exclusivo | DATE | — | — | — | Sí | Candidata* | Límite final exclusivo. |
| periodo_granularidad | VARCHAR | 32 | — | — | Sí | Candidata* | Granularidad de Periodo. |
| actualizado_en | DATETIME(6) | microsegundos | — | — | Sí | — | Instante UTC de actualización. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** `usuario_id` → `USUARIOS.id`; `categoria_id` → `CATEGORIAS.id`.
- **UNIQUE:** candidata `(usuario_id, categoria_id, periodo_inicio, periodo_fin_exclusivo, periodo_granularidad)`; confirmar antes de fijarla en DDL.
- **CHECK:** `monto_limite_cop > 0`; `periodo_inicio < periodo_fin_exclusivo`; categoría asociada debe ser de tipo gasto.
- **NOT NULL:** todos los campos.

## Reglas de negocio relacionadas

- **RN:** RN-011–RN-016, RN-025–RN-028, RN-033.
- **RF:** RF-011–RF-016, RF-025–RF-028, RF-033.
- **CU:** CU-011–CU-016, CU-025, CU-027–CU-028, CU-033.

## Observaciones Técnicas

`gastadoCOP`, `porcentajeUso` y `EstadoPresupuesto` son valores derivados, no columnas de esta tabla; calcularlos sobre gastos del mismo usuario/categoría en `[periodo_inicio, periodo_fin_exclusivo)`. La granularidad exacta y la clave candidata siguen pendientes en el DER.

---

# TABLA: METAS

## Descripción

Objetivo de ahorro de un usuario con fecha y estado de cumplimiento.

## Relaciones

- `USUARIOS 1:N METAS`.
- `METAS 1:N APORTES_META`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador de meta. |
| usuario_id | BIGINT UNSIGNED | 64 bits | — | Sí | Sí | — | Usuario propietario. |
| nombre | VARCHAR | 120 | — | — | Sí | — | Nombre de la meta. |
| objetivo_cop | DECIMAL | 15,2 | — | — | Sí | — | Monto objetivo positivo. |
| fecha_objetivo | DATE | — | — | — | Sí | — | Fecha objetivo. |
| estado | VARCHAR | 32 | — | — | Sí | — | Estado acordado de la meta. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** `usuario_id` → `USUARIOS.id`.
- **UNIQUE:** ninguna declarada.
- **CHECK:** `objetivo_cop > 0`; nombre no vacío; estado dentro del dominio aprobado.
- **NOT NULL:** todos los campos.

## Reglas de negocio relacionadas

- **RN:** RN-017–RN-022, RN-023, RN-029, RN-033.
- **RF:** RF-017–RF-022, RF-023, RF-029, RF-033.
- **CU:** CU-017–CU-022, CU-023, CU-029, CU-033.

## Observaciones Técnicas

No almacenar `ahorrado_cop` ni `porcentaje_avance` como valores editables: el ahorro se obtiene de `SUM(APORTES_META.monto_cop)` y el avance se calcula sobre el objetivo. Preservar aportes y estado histórico.

---

# TABLA: APORTES_META

## Descripción

Registro individual de una contribución a una meta de ahorro.

## Relaciones

- Cada aporte pertenece a una `META`; una meta recibe cero o muchos aportes.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador del aporte. |
| meta_id | BIGINT UNSIGNED | 64 bits | — | Sí | Sí | — | Meta beneficiaria. |
| monto_cop | DECIMAL | 15,2 | — | — | Sí | — | Importe positivo en COP. |
| fecha | DATE | — | — | — | Sí | — | Fecha del aporte. |
| nota | VARCHAR | 500 | — | — | No | — | Nota opcional. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** `meta_id` → `METAS.id`.
- **UNIQUE:** ninguna declarada.
- **CHECK:** `monto_cop > 0`.
- **NOT NULL:** `id`, `meta_id`, `monto_cop`, `fecha`; `nota` nullable.

## Reglas de negocio relacionadas

- **RN:** RN-020–RN-022, RN-060.
- **RF:** RF-020–RF-022.
- **CU:** CU-020–CU-022.

## Observaciones Técnicas

El saldo de la meta se deriva de aportes; escribir alta y evidencia de auditoría con la consistencia transaccional definida para el proyecto.

---

# TABLA: REPORTES

## Descripción

Snapshot inmutable de totales y período de consulta financiera de un usuario.

## Relaciones

- `USUARIOS 1:N REPORTES`.
- `REPORTES 1:N REPORTE_GASTOS_CATEGORIA` y `REPORTES 1:N REPORTE_SERIES`.
- `Periodo` se almacena dentro de la fila mediante inicio, fin exclusivo y granularidad.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador de snapshot. |
| usuario_id | BIGINT UNSIGNED | 64 bits | — | Sí | Sí | — | Usuario al que pertenece el reporte. |
| periodo_inicio | DATE | — | — | — | Sí | — | Inicio inclusivo del período. |
| periodo_fin_exclusivo | DATE | — | — | — | Sí | — | Fin exclusivo del período. |
| periodo_granularidad | VARCHAR | 32 | — | — | Sí | — | Granularidad temporal acordada. |
| generado_en | DATETIME(6) | microsegundos | — | — | Sí | — | Instante UTC de generación. |
| ingresos_cop | DECIMAL | 15,2 | — | — | Sí | — | Total de ingresos del snapshot. |
| gastos_cop | DECIMAL | 15,2 | — | — | Sí | — | Total de gastos del snapshot. |
| balance_cop | DECIMAL | 15,2 | — | — | Sí | — | Balance del snapshot. |
| tasa_ahorro | DECIMAL | 9,4 | — | — | No | — | Tasa porcentual; NULL cuando ingreso es cero. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** `usuario_id` → `USUARIOS.id`.
- **UNIQUE:** ninguna declarada.
- **CHECK:** `periodo_inicio < periodo_fin_exclusivo`; `ingresos_cop >= 0`; `gastos_cop >= 0`; `balance_cop = ingresos_cop - gastos_cop`; `ingresos_cop = 0` implica `tasa_ahorro IS NULL`.
- **NOT NULL:** todos salvo `tasa_ahorro`.

## Reglas de negocio relacionadas

- **RN:** RN-023–RN-030, RN-039, RN-055.
- **RF:** RF-023–RF-030, RF-039.
- **CU:** CU-023–CU-030, CU-039.

## Observaciones Técnicas

La tasa es `(ingresos - gastos) / ingresos * 100`; su longitud/escala debe soportar el rango acordado. Normalizacion.md identifica `balance_cop` y `tasa_ahorro` como dependencias derivadas que hacen que REPORTES no alcance estrictamente 3FN; conservarlas por el snapshot aprobado, no actualizarlas independientemente y conciliar el snapshot con sus tablas detalle dentro de una transacción. El balance puede ser negativo.

---

# TABLA: REPORTE_GASTOS_CATEGORIA

## Descripción

Desglose de gasto por categoría para un snapshot de reporte.

## Relaciones

- `REPORTES 1:N REPORTE_GASTOS_CATEGORIA`.
- `CATEGORIAS 1:N REPORTE_GASTOS_CATEGORIA`; cada fila refiere una categoría y un reporte.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| reporte_id | BIGINT UNSIGNED | 64 bits | Sí | Sí | Sí | — | Reporte que contiene el total. |
| categoria_id | BIGINT UNSIGNED | 64 bits | Sí | Sí | Sí | — | Categoría agregada. |
| gasto_cop | DECIMAL | 15,2 | — | — | Sí | — | Gasto total en COP para la categoría. |

## Restricciones

- **PRIMARY KEY:** `(reporte_id, categoria_id)`.
- **FOREIGN KEY:** `reporte_id` → `REPORTES.id`; `categoria_id` → `CATEGORIAS.id`.
- **UNIQUE:** PK compuesta.
- **CHECK:** `gasto_cop >= 0`.
- **NOT NULL:** todos los campos.

## Reglas de negocio relacionadas

- **RN:** RN-026–RN-027, RN-030.
- **RF:** RF-026–RF-027, RF-030.
- **CU:** CU-026–CU-027, CU-030.

## Observaciones Técnicas

La suma de estos totales debe conciliar con `REPORTES.gastos_cop` cuando el desglose cubre todo el período. Es una validación agregada transaccional, no un `CHECK` de fila.

---

# TABLA: REPORTE_SERIES

## Descripción

Puntos escalares por métrica e intervalo que conforman las series de un snapshot de reporte.

## Relaciones

- `REPORTES 1:N REPORTE_SERIES`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| reporte_id | BIGINT UNSIGNED | 64 bits | Sí | Sí | Sí | — | Reporte que contiene el punto. |
| serie_codigo | VARCHAR | 64 | Sí | — | Sí | — | Código que determina la semántica/unidad de la métrica. |
| punto_inicio | DATE | — | Sí | — | Sí | — | Inicio del intervalo del punto. |
| punto_fin_exclusivo | DATE | — | — | — | Sí | — | Fin exclusivo del intervalo del punto. |
| valor | DECIMAL | 18,4 | — | — | Sí | — | Valor numérico del punto. |

## Restricciones

- **PRIMARY KEY:** `(reporte_id, serie_codigo, punto_inicio)`.
- **FOREIGN KEY:** `reporte_id` → `REPORTES.id`.
- **UNIQUE:** PK compuesta.
- **CHECK:** `punto_inicio < punto_fin_exclusivo`; intervalo dentro del período del reporte.
- **NOT NULL:** todos los campos.

## Reglas de negocio relacionadas

- **RN:** RN-028–RN-030.
- **RF:** RF-028–RF-030.
- **CU:** CU-028–CU-030.

## Observaciones Técnicas

`PuntoSerie` aún no define formalmente su granularidad ni los códigos/unidades de serie. Cerrar esos dominios en el diccionario del valor/UML antes de DDL; la escala propuesta para `valor` es provisional.

---

# TABLA: RECOMENDACIONES

## Descripción

Recomendación explicable y vigente generada para un usuario a partir de indicadores financieros.

## Relaciones

- `USUARIOS 1:N RECOMENDACIONES`.
- `RECOMENDACIONES 1:N RECOMENDACION_EVIDENCIAS`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador de recomendación. |
| usuario_id | BIGINT UNSIGNED | 64 bits | — | Sí | Sí | — | Usuario receptor. |
| tipo | VARCHAR | 32 | — | — | Sí | — | Tipo controlado de recomendación. |
| titulo | VARCHAR | 160 | — | — | Sí | — | Título presentado. |
| explicacion | TEXT | hasta 65 KB | — | — | Sí | — | Explicación funcional. |
| prioridad | VARCHAR | 32 | — | — | Sí | — | Prioridad dentro del vocabulario aprobado. |
| generada_en | DATETIME(6) | microsegundos | — | — | Sí | — | Instante UTC de generación. |
| vigente_hasta | DATETIME(6) | microsegundos | — | — | No | — | Fin de vigencia; nullable si no se fija. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** `usuario_id` → `USUARIOS.id`.
- **UNIQUE:** ninguna declarada.
- **CHECK:** si `vigente_hasta` no es NULL, debe ser `>= generada_en`; tipo y prioridad dentro del dominio aprobado.
- **NOT NULL:** todos salvo `vigente_hasta`.

## Reglas de negocio relacionadas

- **RN:** RN-014–RN-015, RN-021–RN-029, RN-033.
- **RF:** RF-014–RF-015, RF-021–RF-029, RF-033.
- **CU:** CU-014–CU-015, CU-021–CU-029, CU-033.

## Observaciones Técnicas

Las recomendaciones son informativas y no modifican finanzas. No almacenar credenciales ni detalles innecesarios de movimientos en su explicación.

---

# TABLA: RECOMENDACION_EVIDENCIAS

## Descripción

Detalle ordenado de los valores escalares que explican una recomendación.

## Relaciones

- `RECOMENDACIONES 1:N RECOMENDACION_EVIDENCIAS`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| recomendacion_id | BIGINT UNSIGNED | 64 bits | Sí | Sí | Sí | — | Recomendación que presenta la evidencia. |
| orden | INT UNSIGNED | 32 bits | Sí | — | Sí | — | Posición de la evidencia dentro de la recomendación. |
| indicador_codigo | VARCHAR | 64 | — | — | Sí | — | Código del indicador. |
| tipo_valor | VARCHAR | 32 | — | — | Sí | — | Tipo del valor escalar. |
| valor_escalar | TEXT | hasta 65 KB | — | — | Sí | — | Representación escalar tipada. |
| unidad | VARCHAR | 32 | — | — | No | — | Unidad opcional. |
| descripcion | VARCHAR | 500 | — | — | No | — | Aclaración opcional de la evidencia. |

## Restricciones

- **PRIMARY KEY:** `(recomendacion_id, orden)`.
- **FOREIGN KEY:** `recomendacion_id` → `RECOMENDACIONES.id`.
- **UNIQUE:** PK compuesta.
- **CHECK:** `orden >= 0`; `indicador_codigo` y `tipo_valor` no vacíos.
- **NOT NULL:** `recomendacion_id`, `orden`, `indicador_codigo`, `tipo_valor`, `valor_escalar`; `unidad`, `descripcion` nullable.

## Reglas de negocio relacionadas

- **RN:** RN-033.
- **RF:** RF-033.
- **CU:** CU-033.

## Observaciones Técnicas

Los códigos y tipos exactos de `IndicadorFinanciero` no están definidos en UML. No agregar un catálogo relacional ni valores permitidos hasta que el modelo los apruebe. Validar la conversión escalar según `tipo_valor`.

---

# TABLA: CURSOS

## Descripción

Catálogo de cursos de educación financiera, contenido y estado de publicación.

## Relaciones

- El DER no define FK de propiedad con usuario; la gestión administrativa se autoriza por rol y se audita en `AUDITORIAS`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador de curso. |
| titulo | VARCHAR | 160 | — | — | Sí | — | Título del curso. |
| descripcion | TEXT | hasta 65 KB | — | — | Sí | — | Descripción del contenido. |
| nivel | VARCHAR | 32 | — | — | Sí | — | Nivel dentro del dominio aprobado. |
| duracion_minutos | INT UNSIGNED | 32 bits | — | — | Sí | — | Duración estimada. |
| uri_contenido | VARCHAR | 2048 | — | — | Sí | — | URI del contenido del curso. |
| estado_publicacion | VARCHAR | 32 | — | — | Sí | — | Estado de publicación controlado. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** ninguna en el DER.
- **UNIQUE:** no se declara título único.
- **CHECK:** `duracion_minutos >= 0`; contenido no vacío; URI validada por aplicación; nivel/estado dentro de sus vocabularios.
- **NOT NULL:** todos los campos.

## Reglas de negocio relacionadas

- **RN:** RN-032, RN-036, RN-057–RN-058.
- **RF:** RF-032, RF-036.
- **CU:** CU-032, CU-036.

## Observaciones Técnicas

La longitud URI propuesta es un máximo físico, no un límite aprobado de negocio. Sanitizar y validar destino/protocolo en la aplicación.

---

# TABLA: CONSEJOS

## Descripción

Contenido editorial de educación financiera con tema, período de vigencia y estado de publicación.

## Relaciones

- No tiene FK con usuario en el DER. Publicación/edición requiere rol autorizado y genera evidencia en `AUDITORIAS`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador de consejo. |
| titulo | VARCHAR | 160 | — | — | Sí | — | Título del consejo. |
| contenido | TEXT | hasta 65 KB | — | — | Sí | — | Cuerpo editorial sanitizado. |
| tema | VARCHAR | 64 | — | — | Sí | — | Tema financiero controlado. |
| vigencia_desde | DATE | — | — | — | Sí | — | Inicio de exposición. |
| vigencia_hasta | DATE | — | — | — | No | — | Fin opcional de exposición. |
| estado_publicacion | VARCHAR | 32 | — | — | Sí | — | Estado editorial controlado. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** ninguna en el DER.
- **UNIQUE:** no se declara unicidad de título.
- **CHECK:** `vigencia_hasta IS NULL OR vigencia_hasta >= vigencia_desde`; contenido no vacío; validar dominio del tema y estado.
- **NOT NULL:** todos salvo `vigencia_hasta`.

## Reglas de negocio relacionadas

- **RN:** RN-031, RN-033, RN-037, RN-057–RN-058.
- **RF:** RF-031, RF-033, RF-037.
- **CU:** CU-031, CU-033, CU-037.

## Observaciones Técnicas

Sanitizar contenido contra XSS almacenado. Desactivar/retirar para conservar referencias e historia en lugar de borrado físico.

---

# TABLA: AUDITORIAS

## Descripción

Evento append-only de una acción sensible, con actor opcional, recurso lógico y correlación.

## Relaciones

- Un `USUARIO` puede actuar en varias auditorías; cada auditoría tiene cero o un actor humano.
- `AUDITORIAS 1:N AUDITORIA_DETALLES`.
- `id_recurso`/`tipo_recurso` no constituyen relación FK polimórfica.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador del evento. |
| actor_usuario_id | BIGINT UNSIGNED | 64 bits | — | Sí | No | — | Usuario actor; NULL para eventos del sistema. |
| accion | VARCHAR | 32 | — | — | Sí | — | Acción auditada. |
| tipo_recurso | VARCHAR | 64 | — | — | Sí | — | Tipo lógico del recurso afectado. |
| id_recurso | VARCHAR | 128 | — | — | No | — | Identificador lógico del recurso; no es FK. |
| instante | DATETIME(6) | microsegundos | — | — | Sí | — | Instante UTC del evento. |
| resultado | VARCHAR | 32 | — | — | Sí | — | Resultado de la operación. |
| correlacion_id | VARCHAR | 64 | — | — | Sí | — | Identificador de correlación. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** `actor_usuario_id` → `USUARIOS.id`, nullable.
- **UNIQUE:** ninguna declarada.
- **CHECK:** validar vocabularios de acción y resultado; no imponer FK a `id_recurso`.
- **NOT NULL:** todos salvo `actor_usuario_id`, `id_recurso`.

## Reglas de negocio relacionadas

- **RN:** RN-006–RN-007, RN-020, RN-034–RN-039, RN-060, RN-062.
- **RF:** RF-006–RF-007, RF-020, RF-034–RF-039.
- **CU:** CU-006–CU-007, CU-020, CU-034–CU-039, CU-043.

## Observaciones Técnicas

Append-only para operaciones funcionales; excluir secretos, hashes, tokens y payload financiero completo. Aplicar permisos de solo inserción/consulta y retención aprobada. Si se anonimiza un usuario, mantener la regla de FK y privacidad mediante procedimiento aprobado; no borrar en cascada.

---

# TABLA: AUDITORIA_DETALLES

## Descripción

Pares clave/valor escalar de detalle seguro de un evento de auditoría.

## Relaciones

- `AUDITORIAS 1:N AUDITORIA_DETALLES`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| auditoria_id | BIGINT UNSIGNED | 64 bits | Sí | Sí | Sí | — | Evento al que pertenece el detalle. |
| clave | VARCHAR | 64 | Sí | — | Sí | — | Nombre del detalle seguro. |
| tipo_valor | VARCHAR | 32 | — | — | Sí | — | Tipo del valor escalar. |
| valor_escalar | TEXT | hasta 65 KB | — | — | Sí | — | Representación escalar correspondiente a `tipo_valor`. |

## Restricciones

- **PRIMARY KEY:** `(auditoria_id, clave)`.
- **FOREIGN KEY:** `auditoria_id` → `AUDITORIAS.id`.
- **UNIQUE:** PK compuesta.
- **CHECK:** validar tipos escalares acordados y claves permitidas.
- **NOT NULL:** todos los campos.

## Reglas de negocio relacionadas

- **RN:** RN-006–RN-007, RN-020, RN-034–RN-038, RN-060, RN-062.
- **RF:** RF-006–RF-007, RF-020, RF-034–RF-038.
- **CU:** CU-006–CU-007, CU-020, CU-034–CU-038, CU-043.

## Observaciones Técnicas

No permitir UPDATE/DELETE desde el flujo de negocio. Redactar datos sensibles antes de insertar; el almacenamiento de valor escalar no habilita payloads JSON.

---

# TABLA: DOCUMENTOS_GENESIS

## Descripción

Artefacto documental versionado publicado o retirado por el módulo Génesis.

## Relaciones

- Superclase lógica de `DIAGRAMAS_GENESIS`; el subtipo se almacena en tabla propia.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| id | BIGINT UNSIGNED | 64 bits | Sí | — | Sí | — | Identificador del artefacto/versionado. |
| titulo | VARCHAR | 200 | — | — | Sí | — | Título visible. |
| tipo_documento | VARCHAR | 32 | — | — | Sí | — | Tipo de documento controlado. |
| version | VARCHAR | 32 | — | — | Sí | — | Versión documental. |
| uri_fuente | VARCHAR | 2048 | — | — | Sí | — | URI de la fuente documental. |
| actualizado_en | DATETIME(6) | microsegundos | — | — | Sí | — | Instante UTC de actualización. |
| estado | VARCHAR | 32 | — | — | Sí | — | Estado de publicación controlado. |

## Restricciones

- **PRIMARY KEY:** `id`.
- **FOREIGN KEY:** ninguna.
- **UNIQUE:** no se declara unicidad para título/versión; se debe acordar si una versión de artefacto es única.
- **CHECK:** validar valores del tipo y estado; URI bien formada.
- **NOT NULL:** todos los campos.

## Reglas de negocio relacionadas

- **RN:** RN-040–RN-042, RN-057.
- **RF:** RF-040–RF-042.
- **CU:** CU-040–CU-042.

## Observaciones Técnicas

El catálogo puede resolverse desde archivos estáticos según decisión arquitectónica; esta relación representa el modelo persistente del DER. Restringir la URI a rutas/recursos autorizados.

---

# TABLA: DIAGRAMAS_GENESIS

## Descripción

Subtipo de documento que describe un diagrama con fuentes editables y render opcional.

## Relaciones

- Cada diagrama es exactamente un `DOCUMENTOS_GENESIS`; un documento tiene cero o un subtipo diagrama.
- Un diagrama puede tener múltiples `DIAGRAMA_MODULOS` y `DIAGRAMA_REQUISITOS`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| documento_id | BIGINT UNSIGNED | 64 bits | Sí | Sí | Sí | — | PK del subtipo y FK al documento. |
| tipo_diagrama | VARCHAR | 32 | — | — | Sí | — | Tipo de diagrama controlado. |
| formato_fuente | VARCHAR | 16 | — | — | Sí | — | Formato de fuente editable. |
| uri_fuente_editable | VARCHAR | 2048 | — | — | Sí | — | URI/ruta autorizada de fuente. |
| uri_render | VARCHAR | 2048 | — | — | No | — | URI/ruta del render, nullable. |

## Restricciones

- **PRIMARY KEY:** `documento_id`.
- **FOREIGN KEY:** `documento_id` → `DOCUMENTOS_GENESIS.id`.
- **UNIQUE:** PK/FK garantiza un subtipo por documento.
- **CHECK:** tipo y formato dentro de dominios aprobados; URI autorizadas.
- **NOT NULL:** `documento_id`, `tipo_diagrama`, `formato_fuente`, `uri_fuente_editable`; `uri_render` nullable.

## Reglas de negocio relacionadas

- **RN:** RN-040–RN-042, RN-057.
- **RF:** RF-040–RF-042.
- **CU:** CU-040–CU-042.

## Observaciones Técnicas

Implementa herencia por tabla de subtipo: `documento_id` comparte identidad con el supertipo; no duplicar títulos, versiones ni estado del documento.

---

# TABLA: DIAGRAMA_MODULOS

## Descripción

Relación asociativa que descompone el conjunto de módulos cubiertos por un diagrama.

## Relaciones

- `DIAGRAMAS_GENESIS 1:N DIAGRAMA_MODULOS`.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| documento_id | BIGINT UNSIGNED | 64 bits | Sí | Sí | Sí | — | Diagrama propietario del módulo. |
| modulo | VARCHAR | 32 | Sí | — | Sí | — | Código de `ModuloSistema`. |

## Restricciones

- **PRIMARY KEY:** `(documento_id, modulo)`.
- **FOREIGN KEY:** `documento_id` → `DIAGRAMAS_GENESIS.documento_id`.
- **UNIQUE:** PK compuesta.
- **CHECK:** `modulo` dentro del vocabulario aprobado.
- **NOT NULL:** ambos campos.

## Reglas de negocio relacionadas

- **RN:** RN-041–RN-042.
- **RF:** RF-041–RF-042.
- **CU:** CU-041–CU-042.

## Observaciones Técnicas

La lista del dominio `ModuloSistema` no está enumerada en el DER; centralizar y validar códigos en aplicación sin añadir una tabla no aprobada.

---

# TABLA: DIAGRAMA_REQUISITOS

## Descripción

Relación asociativa que registra códigos de requisitos trazados por un diagrama.

## Relaciones

- `DIAGRAMAS_GENESIS 1:N DIAGRAMA_REQUISITOS`.
- `requisito_codigo` es una referencia a documentos, no una FK relacional en el DER aprobado.

| Campo | Tipo de Dato | Longitud | PK | FK | NN | UQ | Descripción |
|---|---|---:|:---:|:---:|:---:|:---:|---|
| documento_id | BIGINT UNSIGNED | 64 bits | Sí | Sí | Sí | — | Diagrama con la referencia. |
| requisito_codigo | VARCHAR | 32 | Sí | — | Sí | — | Código RF/RNF/RN trazado desde la documentación versionada. |

## Restricciones

- **PRIMARY KEY:** `(documento_id, requisito_codigo)`.
- **FOREIGN KEY:** `documento_id` → `DIAGRAMAS_GENESIS.documento_id`.
- **UNIQUE:** PK compuesta.
- **CHECK:** validar formato/código contra la línea base documental.
- **NOT NULL:** ambos campos.

## Reglas de negocio relacionadas

- **RN:** RN-040–RN-042.
- **RF:** RF-040–RF-042.
- **CU:** CU-040–CU-042.

## Observaciones Técnicas

No declarar FK para `requisito_codigo` hasta que exista un registro relacional de requisitos, decisión que el DER deja pendiente. Validar contra archivos versionados de requisitos y reglas.

---

## Observaciones técnicas generales para MySQL

- Mantener `utf8mb4`, modo SQL estricto y transacciones InnoDB; evitar valores monetarios `FLOAT`/`DOUBLE`.
- Nombrar PK/FK/UK/CHECK de forma estable y usar exactamente los mismos tipos/signos en columnas relacionadas.
- Las restricciones interrelacionales `MOVIMIENTOS.tipo = CATEGORIAS.tipo_movimiento` y `PRESUPUESTOS` categoría de gasto requieren FK compuesta/clave candidata o validación transaccional equivalente. `CHECK` de fila no debe usarse para consultar otra tabla.
- `REPORTES` y sus detalles deben insertarse en una transacción y quedar inmutables; la conciliación por suma de categorías es agregada y no puede expresarse como CHECK de una fila.
- `balance_cop`/`tasa_ahorro` están en el snapshot del DER aunque Normalizacion.md registra sus dependencias derivadas y el incumplimiento estricto de 3FN. No tratarlos como campos editables independientes.
- `ClientContext`, `IndicadorFinanciero`, `PuntoSerie`, longitudes físicas definitivas, granularidad de Periodo, collation de correo y políticas de retención siguen sujetos a las decisiones pendientes del DER/UML.
