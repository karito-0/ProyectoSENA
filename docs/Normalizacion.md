# Normalización de FinanSmart

## Introducción

Este documento evalúa formalmente las relaciones, claves y atributos definidos en el [DER aprobado](../../../docs/DER.md), manteniendo como modelo conceptual el [UML de FinanSmart](../../../docs/UML.md). La normalización reduce redundancia y anomalías de inserción, actualización y eliminación, y define qué relaciones cumplen 1FN, 2FN y 3FN antes de derivar el diccionario de datos y `schema.sql`.

La evaluación no agrega ni elimina entidades. Los nombres y claves corresponden a `docs/diagramas/der/`. `Periodo` se descompone como valor dentro de las relaciones que lo usan; los servicios UML no son datos persistentes. Las dependencias indicadas se derivan de las claves, atributos y restricciones expresas del DER. No se presuponen claves únicas que el DER deja pendientes.

## Modelo Inicial

El modelo inicial es la representación conceptual directa del UML y del DER aprobado antes de aplicar la descomposición relacional de sus colecciones. Sus atributos multivaluados incluyen `Rol.permisos`, `Reporte.gastosPorCategoria`, `Reporte.series`, `Recomendacion.evidencias`, `Auditoria.detalleSeguro`, `DiagramaGenesis.modulos` y `DiagramaGenesis.baselineRefs`. También existen objetos de valor (`Periodo`, `ClientContext`) y estados/valores calculados (`gastadoCOP`, `ahorradoCOP`, balance y tasa de ahorro).

Las dependencias de identidad iniciales son de la forma `id → atributos escalares de la clase`. El modelo contiene además estas dependencias y grupos que deben tratarse al construir relaciones:

| Origen conceptual del DER | Dependencias / grupos repetitivos | Riesgo si se almacena sin descomponer |
|---|---|---|
| Rol y sus permisos | `RoleId → nombre, activo, {permisos}` | Repetir permisos en una columna/lista impide validar cada permiso con FK y provoca anomalías al conceder o retirar uno. |
| Periodo dentro de Presupuesto y Reporte | `(inicio, finExclusivo, granularidad)` | Guardar el objeto como texto opaco hace más difícil validar límites y consultar fechas. |
| Meta y AporteMeta | `GoalId → objetivo, estado, {aportes}`; `ContributionId → metaId, monto, fecha, nota` | Aportes repetidos en una fila dificultan conciliación, historial y consultas individuales. |
| Reporte | `ReportId → propietario, periodo, totales, {gastosPorCategoria}, {series}` | Mapas/listas serializados causan actualización parcial y no permiten claves referenciales por detalle. |
| Recomendacion | `RecommendationId → usuario, explicación, {evidencias}` | La evidencia no se podría validar ni consultar por elemento si se guardara como lista opaca. |
| Auditoria | `AuditEventId → actor, acción, recurso, instante, resultado, {detalleSeguro}` | Un mapa opaco impide filtrar detalles escalares y controlar sus tipos/redacción. |
| DiagramaGenesis | `ArtifactId → metadatos, {modulos}, {baselineRefs}` | Listas embebidas duplican códigos y hacen más difícil verificar su unicidad y correspondencia documental. |

En este modelo aparecen dos dependencias deterministas que importan para la 3FN del DER aprobado:

- La restricción de tipo establece `CATEGORIAS.id → CATEGORIAS.tipo_movimiento` y exige `MOVIMIENTOS.tipo = CATEGORIAS.tipo_movimiento`. Por tanto, en los movimientos, `categoria_id → tipo` además de `id → categoria_id, tipo, ...`.
- La regla del reporte establece `ingresos_cop, gastos_cop → balance_cop` y determina `tasa_ahorro` con la fórmula documentada cuando los ingresos son distintos de cero.

Si esas dependencias se guardan como valores independientes, hay redundancia. En snapshots también hay riesgo de que los totales y sus desgloses queden inconciliables si no se escriben como una misma operación lógica.

## Primera Forma Normal (1FN)

Una relación está en 1FN cuando cada atributo contiene un único valor del dominio previsto, no hay listas/mapas/grupos repetitivos en una celda y cada fila se identifica. El DER descompone colecciones y valores compuestos en atributos atómicos o relaciones de detalle. `tipo_valor` + `valor_escalar` conserva valores escalares; no guarda documentos JSON.

| Entidad | Atributos evaluados | Justificación | Resultado |
|---|---|---|---|
| ROLES | id, nombre, activo | Valores simples; permisos están fuera de la fila. | Cumple |
| PERMISOS | codigo, descripcion | Valores simples. | Cumple |
| ROLES_PERMISOS | rol_id, permiso_codigo | Una asignación por fila; sin lista de permisos. | Cumple |
| USUARIOS | id, rol_id, nombre_completo, correo_normalizado, hash_credencial, estado_cuenta, fecha_registro, zona_horaria | Campos escalares; `rol_id` sustituye el objeto Rol. | Cumple |
| SESIONES | id, usuario_id, token_digest, emitida_en, expira_en, revocada_en | Valores escalares y nulabilidad explícita. | Cumple |
| SESION_CONTEXTO | sesion_id, clave, tipo_valor, valor_escalar | Cada dato de ClientContext va en una fila escalar. | Cumple |
| CATEGORIAS | id, nombre, tipo_movimiento, descripcion, color, activa | Valores escalares; descripción puede ser nula. | Cumple |
| MOVIMIENTOS | id, usuario_id, categoria_id, tipo, fecha, monto_cop, descripcion, creado_en, actualizado_en, estado | Cada movimiento es una fila con atributos atómicos. | Cumple |
| PRESUPUESTOS | id, usuario_id, categoria_id, monto_limite_cop, periodo_inicio, periodo_fin_exclusivo, periodo_granularidad, actualizado_en | Periodo se descompone en límites y granularidad. | Cumple |
| METAS | id, usuario_id, nombre, objetivo_cop, fecha_objetivo, estado | El saldo se deriva de aportes y no se guarda como grupo/repetición. | Cumple |
| APORTES_META | id, meta_id, monto_cop, fecha, nota | Un aporte por fila; nota es escalar nullable. | Cumple |
| REPORTES | id, usuario_id, periodo_inicio, periodo_fin_exclusivo, periodo_granularidad, generado_en, ingresos_cop, gastos_cop, balance_cop, tasa_ahorro | Periodo escalarizado; mapas y puntos se separan en sus relaciones propias. | Cumple |
| REPORTE_GASTOS_CATEGORIA | reporte_id, categoria_id, gasto_cop | Un total por categoría y reporte. | Cumple |
| REPORTE_SERIES | reporte_id, serie_codigo, punto_inicio, punto_fin_exclusivo, valor | Un punto por fila; no se guarda `List<PuntoSerie>` en REPORTES. | Cumple |
| RECOMENDACIONES | id, usuario_id, tipo, titulo, explicacion, prioridad, generada_en, vigente_hasta | La evidencia queda separada. | Cumple |
| RECOMENDACION_EVIDENCIAS | recomendacion_id, orden, indicador_codigo, tipo_valor, valor_escalar, unidad, descripcion | Una evidencia escalar por fila; unidad y descripción pueden ser nulas. | Cumple |
| CURSOS | id, titulo, descripcion, nivel, duracion_minutos, uri_contenido, estado_publicacion | Valores simples. | Cumple |
| CONSEJOS | id, titulo, contenido, tema, vigencia_desde, vigencia_hasta, estado_publicacion | Valores simples; fecha final nullable. | Cumple |
| AUDITORIAS | id, actor_usuario_id, accion, tipo_recurso, id_recurso, instante, resultado, correlacion_id | `id_recurso` es referencia lógica escalar, no una lista de FKs. | Cumple |
| AUDITORIA_DETALLES | auditoria_id, clave, tipo_valor, valor_escalar | Un par detalle/valor por fila. | Cumple |
| DOCUMENTOS_GENESIS | id, titulo, tipo_documento, version, uri_fuente, actualizado_en, estado | Valores simples. | Cumple |
| DIAGRAMAS_GENESIS | documento_id, tipo_diagrama, formato_fuente, uri_fuente_editable, uri_render | Extensión 1:1 con PK/FK; campos escalares. | Cumple |
| DIAGRAMA_MODULOS | documento_id, modulo | Un módulo por fila, sin conjunto embebido. | Cumple |
| DIAGRAMA_REQUISITOS | documento_id, requisito_codigo | Un código trazado por fila. | Cumple |

**Resultado 1FN:** las 24 relaciones del DER cumplen 1FN en su representación relacional. `ClientContext`, `IndicadorFinanciero` y `PuntoSerie` tienen semántica interna pendiente de completar en el diccionario/UML; sus valores se representan escalarmente y esa limitación no autoriza almacenarlos como JSON/listas opacas.

## Segunda Forma Normal (2FN)

Una relación en 1FN cumple 2FN si cada atributo no clave depende funcionalmente de toda clave candidata, no solo de una parte. Para PK simple no puede haber dependencia parcial. Para PK compuesta se comprueba que cada atributo no clave necesite todos sus componentes.

| Entidad | Clave primaria | Dependencias parciales | Justificación y resultado |
|---|---|---|---|
| ROLES | id | No aplica | PK simple; `id → nombre, activo`. Cumple 2FN. |
| PERMISOS | codigo | No aplica | PK simple; `codigo → descripcion`. Cumple 2FN. |
| ROLES_PERMISOS | (rol_id, permiso_codigo) | No hay atributos no clave | La fila representa la asignación completa. Cumple 2FN. |
| USUARIOS | id | No aplica | PK simple; atributos dependen de `id`. `correo_normalizado` es clave alterna. Cumple 2FN. |
| SESIONES | id | No aplica | PK simple; atributos dependen de `id`. `token_digest` es clave alterna. Cumple 2FN. |
| SESION_CONTEXTO | (sesion_id, clave) | No identificada | `tipo_valor` y `valor_escalar` requieren sesión y clave. Cumple 2FN. |
| CATEGORIAS | id | No aplica | PK simple; atributos dependen de `id`. Cumple 2FN. |
| MOVIMIENTOS | id | No aplica | PK simple; atributos dependen de `id`. Cumple 2FN. |
| PRESUPUESTOS | id | No aplica | PK simple; atributos dependen de `id`; la unicidad por usuario/categoría/período es clave candidata. Cumple 2FN. |
| METAS | id | No aplica | PK simple; atributos dependen de `id`. Cumple 2FN. |
| APORTES_META | id | No aplica | PK simple; atributos dependen de `id`. Cumple 2FN. |
| REPORTES | id | No aplica | PK simple; atributos dependen de `id`. Cumple 2FN. |
| REPORTE_GASTOS_CATEGORIA | (reporte_id, categoria_id) | No identificada | `gasto_cop` depende del par reporte/categoría. Cumple 2FN. |
| REPORTE_SERIES | (reporte_id, serie_codigo, punto_inicio) | No identificada | Fin y valor dependen del reporte, métrica y punto de inicio. Cumple 2FN. |
| RECOMENDACIONES | id | No aplica | PK simple; atributos dependen de `id`. Cumple 2FN. |
| RECOMENDACION_EVIDENCIAS | (recomendacion_id, orden) | No identificada | La evidencia se identifica dentro de una recomendación por orden. Cumple 2FN. |
| CURSOS | id | No aplica | PK simple; atributos dependen de `id`. Cumple 2FN. |
| CONSEJOS | id | No aplica | PK simple; atributos dependen de `id`. Cumple 2FN. |
| AUDITORIAS | id | No aplica | PK simple; atributos dependen de `id`. Cumple 2FN. |
| AUDITORIA_DETALLES | (auditoria_id, clave) | No identificada | Tipo y valor dependen del evento y la clave de detalle. Cumple 2FN. |
| DOCUMENTOS_GENESIS | id | No aplica | PK simple; atributos dependen de `id`. Cumple 2FN. |
| DIAGRAMAS_GENESIS | documento_id | No aplica | PK simple que también es FK a DOCUMENTOS_GENESIS. Cumple 2FN. |
| DIAGRAMA_MODULOS | (documento_id, modulo) | No hay atributos no clave | La fila representa un módulo de un diagrama. Cumple 2FN. |
| DIAGRAMA_REQUISITOS | (documento_id, requisito_codigo) | No hay atributos no clave | La fila representa una referencia de requisito de un diagrama. Cumple 2FN. |

**Resultado 2FN:** las 24 relaciones cumplen 2FN. Las relaciones puente con PK compuesta no guardan atributos que dependan de un solo componente.

## Tercera Forma Normal (3FN)

Una relación en 2FN cumple 3FN cuando, para cada dependencia funcional no trivial `X → A`, `X` es superclave o `A` es atributo primo. Se revisan dependencias entre atributos no clave; las FK a otras relaciones no duplican atributos descriptivos del destino.

| Entidad | Dependencias transitivas / determinantes no clave | Justificación | Resultado |
|---|---|---|---|
| ROLES | Ninguna identificada | `id → nombre, activo`; nombre es clave alterna, no un determinante no clave. | Cumple |
| PERMISOS | Ninguna identificada | `codigo → descripcion`. | Cumple |
| ROLES_PERMISOS | Ninguna | Solo contiene los componentes de su clave. | Cumple |
| USUARIOS | Ninguna identificada | `id → rol_id` y no replica nombre/estado del rol. El correo único es clave alterna. | Cumple |
| SESIONES | Ninguna identificada | `id → usuario_id, token_digest, marcas de tiempo`; no replica atributos del usuario. | Cumple |
| SESION_CONTEXTO | Ninguna identificada en la relación | `(sesion_id, clave) → tipo_valor, valor_escalar`; el DER no establece que `clave` por sí sola determine otros atributos. | Cumple |
| CATEGORIAS | Ninguna identificada | `id → atributos de categoría`; no se presume unicidad de nombre. | Cumple |
| MOVIMIENTOS | `categoria_id → tipo` por la regla `MOVIMIENTOS.tipo = CATEGORIAS.tipo_movimiento`; además `id → categoria_id, tipo, ...`. | El `tipo` almacenado depende del identificador de la categoría además de la PK del movimiento; la FK compuesta asegura igualdad, pero no elimina esta dependencia. | **No cumple con el DER actual** |
| PRESUPUESTOS | Ninguna identificada | `id → atributos`; la FK de categoría no replica nombre ni tipo. La categoría de gasto se valida como regla. | Cumple |
| METAS | Ninguna identificada dentro de METAS | `id → usuario_id, nombre, objetivo, fecha, estado`; los aportes están en APORTES_META. | Cumple |
| APORTES_META | Ninguna identificada | `id → meta_id, monto, fecha, nota`; no replica atributos de Meta. | Cumple |
| REPORTES | `(ingresos_cop, gastos_cop) → balance_cop` y determina `tasa_ahorro`; `id` también determina todos los atributos. | Balance y tasa son calculados a partir de totales no clave, pero aparecen como atributos del snapshot. | **No cumple estrictamente con el DER actual** |
| REPORTE_GASTOS_CATEGORIA | Ninguna identificada | `(reporte_id, categoria_id) → gasto_cop`; no replica nombre de categoría ni atributos de reporte. | Cumple |
| REPORTE_SERIES | Ninguna identificada según los atributos aprobados | La clave compuesta determina el intervalo final y el valor; el DER no declara dependencias adicionales de `serie_codigo`. | Cumple, sujeto a completar `PuntoSerie` |
| RECOMENDACIONES | Ninguna identificada | `id → atributos`; usuario solo aparece por FK. | Cumple |
| RECOMENDACION_EVIDENCIAS | Ninguna demostrable con el DER actual | `(recomendacion_id, orden) → evidencia`. No existe en el modelo un catálogo que haga `indicador_codigo` determinante. | Cumple según dependencias declaradas |
| CURSOS | Ninguna identificada | `id → atributos`; no se presume título único ni otro determinante. | Cumple |
| CONSEJOS | Ninguna identificada | `id → atributos`; el DER no establece otra clave candidata. | Cumple |
| AUDITORIAS | Ninguna identificada | `id → actor, acción, recurso lógico, instante, resultado`; `tipo_recurso/id_recurso` no es clave declarada. | Cumple |
| AUDITORIA_DETALLES | Ninguna identificada | `(auditoria_id, clave) → tipo_valor, valor_escalar`. | Cumple |
| DOCUMENTOS_GENESIS | Ninguna identificada | `id → atributos`; no se asume unicidad título/versión que el DER no define. | Cumple |
| DIAGRAMAS_GENESIS | Ninguna identificada | `documento_id → atributos del subtipo`; documento es PK y FK, y el supertipo no se duplica. | Cumple |
| DIAGRAMA_MODULOS | Ninguna | Solo contiene los componentes de su clave. | Cumple |
| DIAGRAMA_REQUISITOS | Ninguna | Solo contiene los componentes de su clave. | Cumple |

La suma de `REPORTE_GASTOS_CATEGORIA.gasto_cop` y `REPORTES.gastos_cop` tiene una restricción de conciliación entre relaciones. Es una dependencia agregada entre filas, no una dependencia funcional ordinaria de una fila; se debe conservar al generar el snapshot. El estado inmutable del reporte evita edición parcial, pero no convierte una dependencia calculada en una dependencia de clave.

## Resultado Final

| Entidad | 1FN | 2FN | 3FN |
|---|---|---|---|
| ROLES | Sí | Sí | Sí |
| PERMISOS | Sí | Sí | Sí |
| ROLES_PERMISOS | Sí | Sí | Sí |
| USUARIOS | Sí | Sí | Sí |
| SESIONES | Sí | Sí | Sí |
| SESION_CONTEXTO | Sí | Sí | Sí |
| CATEGORIAS | Sí | Sí | Sí |
| MOVIMIENTOS | Sí | Sí | No: `categoria_id → tipo` |
| PRESUPUESTOS | Sí | Sí | Sí |
| METAS | Sí | Sí | Sí |
| APORTES_META | Sí | Sí | Sí |
| REPORTES | Sí | Sí | No: balance/tasa calculados |
| REPORTE_GASTOS_CATEGORIA | Sí | Sí | Sí |
| REPORTE_SERIES | Sí | Sí | Sí* |
| RECOMENDACIONES | Sí | Sí | Sí |
| RECOMENDACION_EVIDENCIAS | Sí | Sí | Sí* |
| CURSOS | Sí | Sí | Sí |
| CONSEJOS | Sí | Sí | Sí |
| AUDITORIAS | Sí | Sí | Sí |
| AUDITORIA_DETALLES | Sí | Sí | Sí |
| DOCUMENTOS_GENESIS | Sí | Sí | Sí |
| DIAGRAMAS_GENESIS | Sí | Sí | Sí |
| DIAGRAMA_MODULOS | Sí | Sí | Sí |
| DIAGRAMA_REQUISITOS | Sí | Sí | Sí |

`*` La calificación asume únicamente las dependencias expresas en el DER. Está pendiente precisar en el diccionario/UML la estructura semántica de `PuntoSerie` y `IndicadorFinanciero`; una dependencia adicional implicaría reevaluar 3FN.

En consecuencia, el DER aprobado es atómico y cumple 2FN, pero **no se puede afirmar que todas sus relaciones cumplan 3FN**: MOVIMIENTOS conserva el tipo determinado por la categoría y REPORTES conserva balance/tasa calculables. Esta conclusión documenta el modelo aprobado y no lo modifica.

## Diagrama de evaluación

Vista renderizada del proceso 1FN → 2FN → 3FN (fuente editable: `docs/diagramas/normalizacion/Normalizacion-General.mmd`):

```mermaid
flowchart LR
    subgraph MI["Modelo Inicial · valores y colecciones del UML"]
        MI_ROLES["ROLES<br/>permisos como conjunto"]
        MI_SESION["SESIONES<br/>ClientContext"]
        MI_REPORTE["REPORTES<br/>gastosPorCategoria · series"]
        MI_REC["RECOMENDACIONES<br/>evidencias"]
        MI_AUD["AUDITORIAS<br/>detalleSeguro"]
        MI_DIA["DIAGRAMAS_GENESIS<br/>modulos · baselineRefs"]
    end

    subgraph F1["1FN · atributos atómicos y grupos separados"]
        F1_ID["ROLES · PERMISOS · ROLES_PERMISOS<br/>USUARIOS · SESIONES · SESION_CONTEXTO"]
        F1_FIN["CATEGORIAS · MOVIMIENTOS · PRESUPUESTOS<br/>METAS · APORTES_META"]
        F1_REP["REPORTES · REPORTE_GASTOS_CATEGORIA<br/>REPORTE_SERIES"]
        F1_REC["RECOMENDACIONES · RECOMENDACION_EVIDENCIAS"]
        F1_CONT["CURSOS · CONSEJOS"]
        F1_AUD["AUDITORIAS · AUDITORIA_DETALLES"]
        F1_GEN["DOCUMENTOS_GENESIS · DIAGRAMAS_GENESIS<br/>DIAGRAMA_MODULOS · DIAGRAMA_REQUISITOS"]
    end

    subgraph F2["2FN · dependencia de la clave completa"]
        F2_SIMPLE["PK simple: atributos dependen de la PK<br/>Las 16 relaciones simples cumplen 2FN"]
        F2_COMP["PK compuestas sin dependencia parcial:<br/>ROLES_PERMISOS · SESION_CONTEXTO<br/>REPORTE_GASTOS_CATEGORIA · REPORTE_SERIES<br/>RECOMENDACION_EVIDENCIAS · AUDITORIA_DETALLES<br/>DIAGRAMA_MODULOS · DIAGRAMA_REQUISITOS"]
    end

    subgraph F3["3FN · evaluación del DER aprobado"]
        F3_OK["22 relaciones sin dependencia transitiva<br/>declarada en el DER"]
        F3_MOV["MOVIMIENTOS<br/>categoria_id → tipo"]
        F3_REP["REPORTES<br/>(ingresos_cop, gastos_cop) →<br/>balance_cop, tasa_ahorro"]
        F3_RES["El DER actual no alcanza 3FN completa"]
    end

    MI -->|Descomponer colecciones y Periodo| F1
    F1 -->|Verificar claves parciales| F2
    F2 -->|Revisar determinantes no clave| F3
    F2_SIMPLE --> F3_OK
    F2_COMP --> F3_OK
    F3_MOV --> F3_RES
    F3_REP --> F3_RES

    classDef exception fill:#fff1f0,stroke:#b42318,color:#7a271a,stroke-width:2px
    class F3_MOV,F3_REP,F3_RES exception
```

## Beneficios Obtenidos

- **Reducción de redundancia:** permisos, detalles de auditoría, aportes, desglose por categoría, puntos de serie, evidencias y trazas de Génesis quedan en filas identificables, no en listas o mapas opacos. Los atributos descriptivos de usuario, rol y categoría se conservan en una sola relación.
- **Integridad de datos:** PK compuestas evitan repetir elementos de colecciones; las FK preservan propiedad y trazabilidad. Las restricciones de tipo, importe, período y conciliación complementan las formas normales.
- **Escalabilidad:** los detalles repetibles pueden crecer sin añadir columnas por cada elemento; las consultas pueden filtrar y agregar elementos por claves.
- **Mantenibilidad:** las relaciones reflejan entidades y valores del UML/DER y permiten generar diccionario y DDL de forma trazable. Los dos casos que no alcanzan 3FN quedan identificados para que el DDL no los trate como atributos independientes sin control.

## Relación con el Proyecto

- **Requisitos y reglas:** RF, RN y RNF determinan unicidad, propiedad, validación, privacidad, auditoría y restricciones de integridad que se aplican sobre las relaciones normalizadas.
- **Casos de uso:** los flujos de movimientos, presupuestos, metas, reportes, administración y Génesis consultan o actualizan filas con claves estables y relaciones explícitas.
- **UML:** las entidades y colecciones corresponden a clases, atributos, asociaciones y multiplicidades; servicios y objetos de valor no se convierten en tablas independientes.
- **DER:** es la fuente directa de relaciones, claves, atributos y cardinalidades evaluadas aquí. Las limitaciones 3FN reportadas provienen de dependencias funcionales implícitas en sus propias restricciones.
- **Base de datos:** la evaluación sirve de base para `DiccionarioDatos.md`, `schema.sql`, `views.sql`, `procedures.sql` y `triggers.sql`. El DDL debe mantener las restricciones aprobadas, resolver los tipos aún abiertos y asegurar que los snapshots y sus detalles se generen atómicamente.
