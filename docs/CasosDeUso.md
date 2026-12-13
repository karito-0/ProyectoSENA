# Casos de Uso — FinanSmart

**Versión:** 1.0 · **Estado:** Borrador trazable · **Moneda:** COP

## Alcance y convenciones

Casos derivados de RF-001–RF-042 y RN-001–RN-042. UC-001…UC-042 corresponden uno a uno a RF/RN con igual sufijo. RNF-001–RNF-020 aplican transversalmente como restricciones de calidad. UC-043 representa el registro técnico de auditoría requerido por RNF-018/RNF-020. <<include>> es obligatorio; <<extend>> agrega comportamiento condicional.

## Actores

- Visitante: registro y consulta documental/contenido público.
- Usuario: administra exclusivamente sus finanzas y consulta aprendizaje.
- Administrador: gestiona cuentas y catálogos según permisos.
- Sistema FinanSmart: realiza cálculos y registros técnicos de auditoría.

## Especificaciones textuales

### UC-001 — Registrar Usuario

**Módulo:** Autenticación · **Actor principal:** Visitante · **Trazabilidad:** RF-001, RN-001.

**Objetivo:** Crear una identidad individual habilitada para usar las funciones personales de FinanSmart.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** nombre completo; correo electrónico; contraseña; confirmación; aceptación de términos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Visitante abre Autenticación y selecciona «Registrar Usuario».
2. El sistema presenta los criterios: nombre completo; correo electrónico; contraseña; confirmación; aceptación de términos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-001.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: identificador de usuario; perfil básico; mensaje de resultado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-001 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-002 — Iniciar Sesión

**Módulo:** Autenticación · **Actor principal:** Usuario · **Trazabilidad:** RF-002, RN-002.

**Objetivo:** Autenticar una cuenta y establecer contexto de sesión limitado al usuario.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** correo; contraseña. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Autenticación y selecciona «Iniciar Sesión».
2. El sistema presenta los criterios: correo; contraseña. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-002.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: sesión autenticada; nombre y rol; destino autorizado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-002 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-003 — Cerrar Sesión

**Módulo:** Autenticación · **Actor principal:** Usuario · **Trazabilidad:** RF-003, RN-003.

**Objetivo:** Finalizar la sesión actual y evitar que el contexto autenticado siga accesible.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** solicitud de cierre; token o cookie de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Autenticación y selecciona «Cerrar Sesión».
2. El sistema presenta los criterios: solicitud de cierre; token o cookie de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-003.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: confirmación; invalidación de sesión; navegación a acceso público. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-003 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-004 — Registrar Ingreso

**Módulo:** Movimientos · **Actor principal:** Usuario · **Trazabilidad:** RF-004, RN-004.

**Objetivo:** Registrar una entrada de dinero atribuida al usuario y reflejarla en sus agregados.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** fecha; categoría de tipo ingreso; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Movimientos y selecciona «Registrar Ingreso».
2. El sistema presenta los criterios: fecha; categoría de tipo ingreso; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-004.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: movimiento persistido; balance e informes recalculables. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-004 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-005 — Registrar Gasto

**Módulo:** Movimientos · **Actor principal:** Usuario · **Trazabilidad:** RF-005, RN-005.

**Objetivo:** Registrar una salida de dinero individual para el análisis financiero personal.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** fecha; categoría de tipo gasto; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Movimientos y selecciona «Registrar Gasto».
2. El sistema presenta los criterios: fecha; categoría de tipo gasto; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-005.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: movimiento persistido; consumo de presupuesto y totales recalculables. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-005 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-006 — Editar Movimiento

**Módulo:** Movimientos · **Actor principal:** Usuario · **Trazabilidad:** RF-006, RN-006.

**Objetivo:** Corregir datos de un movimiento propio preservando su identidad y rastro de auditoría.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** id del movimiento; campos editables; versión vigente. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Movimientos y selecciona «Editar Movimiento».
2. El sistema presenta los criterios: id del movimiento; campos editables; versión vigente. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-006.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: movimiento actualizado; agregados invalidados/recalculados; auditoría. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-006 y RNF transversales pertinentes.

**Relaciones:** include UC-043 — Registrar evento de auditoría

### UC-007 — Eliminar Movimiento

**Módulo:** Movimientos · **Actor principal:** Usuario · **Trazabilidad:** RF-007, RN-007.

**Objetivo:** Eliminar o anular un movimiento propio de manera controlada y recalcular resultados afectados.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** id; confirmación explícita; motivo opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Movimientos y selecciona «Eliminar Movimiento».
2. El sistema presenta los criterios: id; confirmación explícita; motivo opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-007.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: confirmación; estado eliminado/anulado; auditoría; reportes recalculados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-007 y RNF transversales pertinentes.

**Relaciones:** include UC-043 — Registrar evento de auditoría

### UC-008 — Consultar Historial de Movimientos

**Módulo:** Movimientos · **Actor principal:** Usuario · **Trazabilidad:** RF-008, RN-008.

**Objetivo:** Presentar el historial propio de forma paginada y ordenada para revisión.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** usuario de sesión; rango de fechas opcional; página y tamaño. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Movimientos y selecciona «Consultar Historial de Movimientos».
2. El sistema presenta los criterios: usuario de sesión; rango de fechas opcional; página y tamaño. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-008.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: lista de movimientos; totales de página; estado sin resultados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-008 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-009 — Buscar Movimientos

**Módulo:** Movimientos · **Actor principal:** Usuario · **Trazabilidad:** RF-009, RN-009.

**Objetivo:** Localizar movimientos propios mediante texto libre en campos permitidos.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** cadena de búsqueda; parámetros de paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Movimientos y selecciona «Buscar Movimientos».
2. El sistema presenta los criterios: cadena de búsqueda; parámetros de paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-009.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: coincidencias por descripción/categoría; cantidad y paginación. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-009 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-010 — Filtrar Movimientos

**Módulo:** Movimientos · **Actor principal:** Usuario · **Trazabilidad:** RF-010, RN-010.

**Objetivo:** Reducir el historial por criterios financieros combinables.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** fecha inicial/final; tipo; categoría; monto mínimo/máximo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Movimientos y selecciona «Filtrar Movimientos».
2. El sistema presenta los criterios: fecha inicial/final; tipo; categoría; monto mínimo/máximo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-010.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: lista filtrada; criterios activos; conteo. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-010 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-011 — Crear Presupuesto

**Módulo:** Presupuestos · **Actor principal:** Usuario · **Trazabilidad:** RF-011, RN-011.

**Objetivo:** Definir un límite mensual de gasto para una categoría personal.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** categoría; periodo YYYY-MM; monto límite COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Presupuestos y selecciona «Crear Presupuesto».
2. El sistema presenta los criterios: categoría; periodo YYYY-MM; monto límite COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-011.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: presupuesto creado; estado de consumo inicial. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-011 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-012 — Editar Presupuesto

**Módulo:** Presupuestos · **Actor principal:** Usuario · **Trazabilidad:** RF-012, RN-012.

**Objetivo:** Modificar límite, categoría o periodo de un presupuesto propio conforme a reglas de unicidad.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** id; nuevos campos; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Presupuestos y selecciona «Editar Presupuesto».
2. El sistema presenta los criterios: id; nuevos campos; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-012.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: presupuesto actualizado; consumo y estado recalculados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-012 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-013 — Eliminar Presupuesto

**Módulo:** Presupuestos · **Actor principal:** Usuario · **Trazabilidad:** RF-013, RN-013.

**Objetivo:** Retirar un presupuesto propio sin borrar los movimientos asociados.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** id del presupuesto; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Presupuestos y selecciona «Eliminar Presupuesto».
2. El sistema presenta los criterios: id del presupuesto; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-013.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: presupuesto eliminado/inactivo; movimientos intactos. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-013 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-014 — Calcular Consumo de Presupuesto

**Módulo:** Presupuestos · **Actor principal:** Usuario · **Trazabilidad:** RF-014, RN-014.

**Objetivo:** Obtener el valor acumulado de gastos válidos para cada presupuesto.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** presupuesto; gastos del usuario en categoría y periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Presupuestos y selecciona «Calcular Consumo de Presupuesto».
2. El sistema presenta los criterios: presupuesto; gastos del usuario en categoría y periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-014.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: gastado COP; porcentaje de consumo. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-014 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-015 — Generar Estado de Presupuesto

**Módulo:** Presupuestos · **Actor principal:** Usuario · **Trazabilidad:** RF-015, RN-015.

**Objetivo:** Clasificar automáticamente un presupuesto a partir de su porcentaje de consumo.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** porcentaje calculado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Presupuestos y selecciona «Generar Estado de Presupuesto».
2. El sistema presenta los criterios: porcentaje calculado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-015.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: estado OK, ALERTA o EXCEDIDO. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-015 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-016 — Visualizar Estado de Presupuesto

**Módulo:** Presupuestos · **Actor principal:** Usuario · **Trazabilidad:** RF-016, RN-016.

**Objetivo:** Mostrar límites, consumo y estado de cada presupuesto al propietario.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** periodo; presupuestos propios. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Presupuestos y selecciona «Visualizar Estado de Presupuesto».
2. El sistema presenta los criterios: periodo; presupuestos propios. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-016.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: monto límite; gastado; porcentaje; etiqueta y señal visual accesible. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-016 y RNF transversales pertinentes.

**Relaciones:** include UC-014 — Calcular Consumo de Presupuesto; include UC-015 — Generar Estado de Presupuesto

### UC-017 — Crear Meta de Ahorro

**Módulo:** Metas · **Actor principal:** Usuario · **Trazabilidad:** RF-017, RN-017.

**Objetivo:** Registrar un objetivo monetario de ahorro del usuario.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** nombre; monto objetivo COP; fecha límite opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Metas y selecciona «Crear Meta de Ahorro».
2. El sistema presenta los criterios: nombre; monto objetivo COP; fecha límite opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-017.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: meta creada; progreso inicial cero. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-017 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-018 — Editar Meta

**Módulo:** Metas · **Actor principal:** Usuario · **Trazabilidad:** RF-018, RN-018.

**Objetivo:** Modificar datos de una meta propia sin perder aportes previamente registrados.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** id; nombre; objetivo; fecha límite. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Metas y selecciona «Editar Meta».
2. El sistema presenta los criterios: id; nombre; objetivo; fecha límite. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-018.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: meta actualizada; porcentaje recalculado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-018 y RNF transversales pertinentes.

**Relaciones:** include UC-043 — Registrar evento de auditoría

### UC-019 — Eliminar Meta

**Módulo:** Metas · **Actor principal:** Usuario · **Trazabilidad:** RF-019, RN-019.

**Objetivo:** Retirar una meta propia preservando movimientos y registro contable independientes.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** id; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Metas y selecciona «Eliminar Meta».
2. El sistema presenta los criterios: id; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-019.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: meta eliminada/inactiva; confirmación. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-019 y RNF transversales pertinentes.

**Relaciones:** include UC-043 — Registrar evento de auditoría

### UC-020 — Registrar Aporte

**Módulo:** Metas · **Actor principal:** Usuario · **Trazabilidad:** RF-020, RN-020.

**Objetivo:** Incrementar el ahorro acumulado de una meta mediante un aporte validado.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** meta; monto positivo COP; fecha; referencia opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Metas y selecciona «Registrar Aporte».
2. El sistema presenta los criterios: meta; monto positivo COP; fecha; referencia opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-020.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: aporte persistido; nuevo ahorrado; avance recalculado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-020 y RNF transversales pertinentes.

**Relaciones:** include UC-021 — Calcular Avance de Meta

### UC-021 — Calcular Avance de Meta

**Módulo:** Metas · **Actor principal:** Usuario · **Trazabilidad:** RF-021, RN-021.

**Objetivo:** Calcular el porcentaje del objetivo alcanzado en una fecha de corte.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** objetivo; suma de aportes válidos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Metas y selecciona «Calcular Avance de Meta».
2. El sistema presenta los criterios: objetivo; suma de aportes válidos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-021.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: monto ahorrado; porcentaje de avance. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-021 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-022 — Calcular Aporte Mensual

**Módulo:** Metas · **Actor principal:** Usuario · **Trazabilidad:** RF-022, RN-022.

**Objetivo:** Estimar un aporte mensual uniforme para alcanzar una meta en el tiempo restante.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** objetivo; ahorrado; fecha límite; fecha de cálculo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Metas y selecciona «Calcular Aporte Mensual».
2. El sistema presenta los criterios: objetivo; ahorrado; fecha límite; fecha de cálculo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-022.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: COP mensual sugerido; meses restantes. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-022 y RNF transversales pertinentes.

**Relaciones:** extend UC-021 — Calcular Avance de Meta

### UC-023 — Consultar Balance General

**Módulo:** Reportes · **Actor principal:** Usuario · **Trazabilidad:** RF-023, RN-023.

**Objetivo:** Mostrar posición neta calculada para un periodo seleccionado.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** periodo/rango; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Reportes y selecciona «Consultar Balance General».
2. El sistema presenta los criterios: periodo/rango; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-023.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: ingresos, gastos y balance COP. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-023 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-024 — Consultar Ingresos Totales

**Módulo:** Reportes · **Actor principal:** Usuario · **Trazabilidad:** RF-024, RN-024.

**Objetivo:** Consolidar ingresos propios durante un rango.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Reportes y selecciona «Consultar Ingresos Totales».
2. El sistema presenta los criterios: rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-024.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: total ingresos COP y periodo consultado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-024 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-025 — Consultar Gastos Totales

**Módulo:** Reportes · **Actor principal:** Usuario · **Trazabilidad:** RF-025, RN-025.

**Objetivo:** Consolidar gastos propios durante un rango.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Reportes y selecciona «Consultar Gastos Totales».
2. El sistema presenta los criterios: rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-025.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: total gastos COP y periodo consultado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-025 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-026 — Consultar Gastos por Categoría

**Módulo:** Reportes · **Actor principal:** Usuario · **Trazabilidad:** RF-026, RN-026.

**Objetivo:** Desglosar gastos por categoría para analizar distribución.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** periodo; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Reportes y selecciona «Consultar Gastos por Categoría».
2. El sistema presenta los criterios: periodo; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-026.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: categoría; monto; porcentaje del gasto total. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-026 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-027 — Generar Reporte Mensual

**Módulo:** Reportes · **Actor principal:** Usuario · **Trazabilidad:** RF-027, RN-027.

**Objetivo:** Construir un informe consolidado de un mes calendario.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** mes YYYY-MM; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Reportes y selecciona «Generar Reporte Mensual».
2. El sistema presenta los criterios: mes YYYY-MM; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-027.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: ingresos, gastos, balance, distribución y metadatos. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-027 y RNF transversales pertinentes.

**Relaciones:** include UC-023 — Consultar Balance General; include UC-024 — Consultar Ingresos Totales; include UC-025 — Consultar Gastos Totales; include UC-026 — Consultar Gastos por Categoría; include UC-029 — Calcular Tasa de Ahorro

### UC-028 — Generar Gráfica Comparativa

**Módulo:** Reportes · **Actor principal:** Usuario · **Trazabilidad:** RF-028, RN-028.

**Objetivo:** Representar series de ingresos y gastos comparables por periodo y categoría.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** rango; granularidad; serie elegida. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Reportes y selecciona «Generar Gráfica Comparativa».
2. El sistema presenta los criterios: rango; granularidad; serie elegida. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-028.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: datos etiquetados para barras, pastel y línea; leyenda y unidades. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-028 y RNF transversales pertinentes.

**Relaciones:** extend UC-027 — Generar Reporte Mensual

### UC-029 — Calcular Tasa de Ahorro

**Módulo:** Reportes · **Actor principal:** Usuario · **Trazabilidad:** RF-029, RN-029.

**Objetivo:** Calcular proporción del ingreso neto no gastado en el periodo.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** ingresos; gastos; periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Reportes y selecciona «Calcular Tasa de Ahorro».
2. El sistema presenta los criterios: ingresos; gastos; periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-029.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: tasa porcentual; estado sin base cuando ingresos=0. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-029 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-030 — Exportar Reportes

**Módulo:** Reportes · **Actor principal:** Usuario · **Trazabilidad:** RF-030, RN-030.

**Objetivo:** Descargar un reporte autorizado en un formato interoperable.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** reporte; periodo; formato CSV/PDF aprobado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Reportes y selecciona «Exportar Reportes».
2. El sistema presenta los criterios: reporte; periodo; formato CSV/PDF aprobado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-030.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: archivo descargable; nombre; fecha de generación. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-030 y RNF transversales pertinentes.

**Relaciones:** extend UC-027 — Generar Reporte Mensual

### UC-031 — Consultar Consejos Financieros

**Módulo:** Aprendizaje · **Actor principal:** Usuario · **Trazabilidad:** RF-031, RN-031.

**Objetivo:** Presentar consejos editoriales publicados y vigentes.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** tema/filtro opcional; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Aprendizaje y selecciona «Consultar Consejos Financieros».
2. El sistema presenta los criterios: tema/filtro opcional; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-031.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: consejos con título, contenido, tema y fecha. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-031 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-032 — Consultar Cursos

**Módulo:** Aprendizaje · **Actor principal:** Usuario · **Trazabilidad:** RF-032, RN-032.

**Objetivo:** Permitir explorar cursos disponibles por nivel o tema.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** nivel/tema; página. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Aprendizaje y selecciona «Consultar Cursos».
2. El sistema presenta los criterios: nivel/tema; página. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-032.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: catálogo con título, descripción, duración y enlace. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-032 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-033 — Consultar Recomendaciones Inteligentes

**Módulo:** Aprendizaje · **Actor principal:** Usuario · **Trazabilidad:** RF-033, RN-033.

**Objetivo:** Generar sugerencias explicables derivadas de patrones financieros del propio usuario.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** resumen de movimientos, presupuestos y metas; preferencias. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Usuario abre Aprendizaje y selecciona «Consultar Recomendaciones Inteligentes».
2. El sistema presenta los criterios: resumen de movimientos, presupuestos y metas; preferencias. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-033.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: recomendación, motivo, periodo y acción sugerida. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-033 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-034 — Gestionar Usuarios

**Módulo:** Administración · **Actor principal:** Administrador · **Trazabilidad:** RF-034, RN-034.

**Objetivo:** Permitir al administrador consultar, crear, modificar, desactivar y reactivar cuentas.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** filtros; datos de perfil; rol; estado; motivo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Administrador abre Administración y selecciona «Gestionar Usuarios».
2. El sistema presenta los criterios: filtros; datos de perfil; rol; estado; motivo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-034.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: lista paginada; resultado de operación; auditoría. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-034 y RNF transversales pertinentes.

**Relaciones:** include UC-043 — Registrar evento de auditoría

### UC-035 — Gestionar Categorías

**Módulo:** Administración · **Actor principal:** Administrador · **Trazabilidad:** RF-035, RN-035.

**Objetivo:** Mantener catálogo de categorías de ingreso y gasto con estado y color.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** nombre; tipo; color; activo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Administrador abre Administración y selecciona «Gestionar Categorías».
2. El sistema presenta los criterios: nombre; tipo; color; activo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-035.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: categoría persistida; resultado; impacto de uso existente. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-035 y RNF transversales pertinentes.

**Relaciones:** include UC-043 — Registrar evento de auditoría

### UC-036 — Gestionar Cursos

**Módulo:** Administración · **Actor principal:** Administrador · **Trazabilidad:** RF-036, RN-036.

**Objetivo:** Crear, modificar, publicar, despublicar o retirar cursos del catálogo.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** título; descripción; nivel; duración; URL; publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Administrador abre Administración y selecciona «Gestionar Cursos».
2. El sistema presenta los criterios: título; descripción; nivel; duración; URL; publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-036.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: curso actualizado y visible según estado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-036 y RNF transversales pertinentes.

**Relaciones:** include UC-043 — Registrar evento de auditoría

### UC-037 — Gestionar Consejos

**Módulo:** Administración · **Actor principal:** Administrador · **Trazabilidad:** RF-037, RN-037.

**Objetivo:** Administrar contenido de consejos y controlar su publicación.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** título; cuerpo; tema; estado de publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Administrador abre Administración y selecciona «Gestionar Consejos».
2. El sistema presenta los criterios: título; cuerpo; tema; estado de publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-037.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: consejo almacenado; vista previa y estado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-037 y RNF transversales pertinentes.

**Relaciones:** include UC-043 — Registrar evento de auditoría

### UC-038 — Consultar Auditoría

**Módulo:** Administración · **Actor principal:** Administrador · **Trazabilidad:** RF-038, RN-038.

**Objetivo:** Consultar eventos de operaciones sensibles con filtros y trazabilidad.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** rango de tiempo; actor; entidad; acción; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Administrador abre Administración y selecciona «Consultar Auditoría».
2. El sistema presenta los criterios: rango de tiempo; actor; entidad; acción; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-038.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: eventos ordenados; actor; fecha; entidad; resultado y detalle permitido. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-038 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-039 — Consultar Estadísticas Globales

**Módulo:** Administración · **Actor principal:** Administrador · **Trazabilidad:** RF-039, RN-039.

**Objetivo:** Mostrar indicadores agregados del sistema sin revelar finanzas identificables.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** rango temporal; agrupación; filtros globales. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Administrador abre Administración y selecciona «Consultar Estadísticas Globales».
2. El sistema presenta los criterios: rango temporal; agrupación; filtros globales. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-039.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: conteos y agregados anonimizados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-039 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-040 — Visualizar Requisitos del Sistema

**Módulo:** Génesis · **Actor principal:** Visitante/Usuario · **Trazabilidad:** RF-040, RN-040.

**Objetivo:** Presentar requisitos funcionales y no funcionales con identificación y relación trazable.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** selección de sección o búsqueda. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Visitante/Usuario abre Génesis y selecciona «Visualizar Requisitos del Sistema».
2. El sistema presenta los criterios: selección de sección o búsqueda. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-040.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: contenido versionado y navegable; códigos de requisito. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-040 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-041 — Visualizar Modelado del Sistema

**Módulo:** Génesis · **Actor principal:** Visitante/Usuario · **Trazabilidad:** RF-041, RN-041.

**Objetivo:** Presentar casos de uso, clases, entidades y normalización del sistema.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** selección del artefacto UML/DER. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Visitante/Usuario abre Génesis y selecciona «Visualizar Modelado del Sistema».
2. El sistema presenta los criterios: selección del artefacto UML/DER. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-041.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: diagramas legibles y descripción textual equivalente. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-041 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-042 — Visualizar Arquitectura y Base de Datos

**Módulo:** Génesis · **Actor principal:** Visitante/Usuario · **Trazabilidad:** RF-042, RN-042.

**Objetivo:** Exponer la arquitectura lógica y diseño persistente para comprensión y revisión.

**Actores secundarios:** Sistema FinanSmart, persistencia MySQL, autorización y auditoría cuando aplique.

**Disparador:** solicitud explícita desde el módulo.

**Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.

**Entradas:** selección arquitectura/esquema; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

**Flujo principal:**

1. Visitante/Usuario abre Génesis y selecciona «Visualizar Arquitectura y Base de Datos».
2. El sistema presenta los criterios: selección arquitectura/esquema; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
3. El actor confirma; se aplican autorización, propietario y regla RN-042.
4. El servicio realiza consulta/cambio en el conjunto autorizado y actualiza dependencias pertinentes.
5. El sistema devuelve: capas, módulos, entidades y restricciones documentadas. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.

**Flujos alternativos:** A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.

**Flujos de excepción:** E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.

**Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.

**Reglas asociadas:** RN-042 y RNF transversales pertinentes.

**Relaciones:** Sin relación include/extend.

### UC-043 — Registrar evento de auditoría

**Módulo:** Administración/transversal · **Actor principal:** Sistema FinanSmart · **Reglas:** RNF-018; RNF-020.

**Objetivo:** conservar evidencia mínima atribuible de mutaciones críticas.

**Actores secundarios:** Usuario/Administrador sujeto de la acción; almacén append-only.

**Disparador y precondición:** operación crítica confirmada, actor y resultado identificados.

**Entradas:** actor, UTC, acción, entidad/id, resultado y correlation id.

**Flujo principal:** construir evento minimizado; guardarlo con la transacción o outbox; impedir edición; permitir lectura autorizada.

**Excepción:** si no se conserva auditoría requerida, revertir operación crítica; excluir secretos y payload financiero completo.

**Postcondición:** evento íntegro consultable según retención aprobada.

## Relaciones include/extend

| Origen | Tipo | Destino |
|---|---|---|
| UC-016 | <<include>> | UC-014 — Calcular Consumo de Presupuesto |
| UC-016 | <<include>> | UC-015 — Generar Estado de Presupuesto |
| UC-019 | <<include>> | UC-043 — Registrar evento de auditoría |
| UC-006 | <<include>> | UC-043 — Registrar evento de auditoría |
| UC-027 | <<include>> | UC-023 — Consultar Balance General |
| UC-027 | <<include>> | UC-024 — Consultar Ingresos Totales |
| UC-027 | <<include>> | UC-025 — Consultar Gastos Totales |
| UC-027 | <<include>> | UC-026 — Consultar Gastos por Categoría |
| UC-027 | <<include>> | UC-029 — Calcular Tasa de Ahorro |
| UC-035 | <<include>> | UC-043 — Registrar evento de auditoría |
| UC-020 | <<include>> | UC-021 — Calcular Avance de Meta |
| UC-018 | <<include>> | UC-043 — Registrar evento de auditoría |
| UC-034 | <<include>> | UC-043 — Registrar evento de auditoría |
| UC-036 | <<include>> | UC-043 — Registrar evento de auditoría |
| UC-037 | <<include>> | UC-043 — Registrar evento de auditoría |
| UC-022 | <<extend>> | UC-021 — Calcular Avance de Meta |
| UC-030 | <<extend>> | UC-027 — Generar Reporte Mensual |
| UC-007 | <<include>> | UC-043 — Registrar evento de auditoría |
| UC-028 | <<extend>> | UC-027 — Generar Reporte Mensual |

## Manifest modular para Génesis

Fuentes PlantUML editables en docs/diagramas/casos-uso. Génesis podrá presentar SVG generados desde los .puml o renderizar los bloques Mermaid de este documento. El diagrama general resume módulos; no reemplaza los ocho diagramas detallados.

| Vista | Archivo .puml |
|---|---|
| General | general/CU-General.puml |
| Autenticación | autenticacion/CU-Autenticacion.puml |
| Movimientos | movimientos/CU-Movimientos.puml |
| Presupuestos | presupuestos/CU-Presupuestos.puml |
| Metas | metas/CU-Metas.puml |
| Reportes | reportes/CU-Reportes.puml |
| Aprendizaje | aprendizaje/CU-Aprendizaje.puml |
| Administración | administracion/CU-Administracion.puml |
| Génesis | genesis/CU-Genesis.puml |

## Diagrama General

Archivo: docs/diagramas/casos-uso/general/CU-General.puml

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
actor Visitante as V
actor Usuario as U
actor Administrador as A
rectangle "FinanSmart" {
 usecase "Autenticación" as M1
 usecase "Movimientos" as M2
 usecase "Presupuestos" as M3
 usecase "Metas" as M4
 usecase "Reportes" as M5
 usecase "Aprendizaje" as M6
 usecase "Administración" as M7
 usecase "Génesis" as M8
}
V --> M1
V --> M6
V --> M8
U --> M1
U --> M2
U --> M3
U --> M4
U --> M5
U --> M6
U --> M8
A --> M7
@enduml
```

```mermaid
flowchart LR
V["Visitante"]
U["Usuario"]
A["Administrador"]
subgraph MOD["FinanSmart"]
M1(("Autenticación"))
M2(("Movimientos"))
M3(("Presupuestos"))
M4(("Metas"))
M5(("Reportes"))
M6(("Aprendizaje"))
M7(("Administración"))
M8(("Génesis"))
end
V --- M1
V --- M6
V --- M8
U --- M1
U --- M2
U --- M3
U --- M4
U --- M5
U --- M6
U --- M8
A --- M7
```

## Diagrama Autenticación

Archivo: docs/diagramas/casos-uso/autenticacion/CU-Autenticacion.puml

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
actor "Visitante" as V
actor "Usuario" as U
rectangle "FinanSmart - Autenticación" {
 usecase "Registrar Usuario" as UC001
 usecase "Iniciar Sesión" as UC002
 usecase "Cerrar Sesión" as UC003
}
V --> UC001
U --> UC002
U --> UC003
@enduml
```

```mermaid
flowchart LR
V["Visitante"]
U["Usuario"]
subgraph MOD["FinanSmart - Autenticación"]
UC001(("UC001 Registrar Usuario"))
UC002(("UC002 Iniciar Sesión"))
UC003(("UC003 Cerrar Sesión"))
end
V --- UC001
U --- UC002
U --- UC003
```

## Diagrama Movimientos

Archivo: docs/diagramas/casos-uso/movimientos/CU-Movimientos.puml

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
actor "Usuario" as U
rectangle "FinanSmart - Movimientos" {
 usecase "Registrar Ingreso" as UC004
 usecase "Registrar Gasto" as UC005
 usecase "Editar Movimiento" as UC006
 usecase "Eliminar Movimiento" as UC007
 usecase "Consultar Historial de Movimientos" as UC008
 usecase "Buscar Movimientos" as UC009
 usecase "Filtrar Movimientos" as UC010
}
U --> UC004
U --> UC005
U --> UC006
U --> UC007
U --> UC008
U --> UC009
U --> UC010
@enduml
```

```mermaid
flowchart LR
U["Usuario"]
subgraph MOD["FinanSmart - Movimientos"]
UC004(("UC004 Registrar Ingreso"))
UC005(("UC005 Registrar Gasto"))
UC006(("UC006 Editar Movimiento"))
UC007(("UC007 Eliminar Movimiento"))
UC008(("UC008 Consultar Historial de Movimientos"))
UC009(("UC009 Buscar Movimientos"))
UC010(("UC010 Filtrar Movimientos"))
end
U --- UC004
U --- UC005
U --- UC006
U --- UC007
U --- UC008
U --- UC009
U --- UC010
```

## Diagrama Presupuestos

Archivo: docs/diagramas/casos-uso/presupuestos/CU-Presupuestos.puml

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
actor "Usuario" as U
rectangle "FinanSmart - Presupuestos" {
 usecase "Crear Presupuesto" as UC011
 usecase "Editar Presupuesto" as UC012
 usecase "Eliminar Presupuesto" as UC013
 usecase "Calcular Consumo de Presupuesto" as UC014
 usecase "Generar Estado de Presupuesto" as UC015
 usecase "Visualizar Estado de Presupuesto" as UC016
}
U --> UC011
U --> UC012
U --> UC013
U --> UC014
U --> UC015
U --> UC016
UC016 ..> UC014 : <<include>>
UC016 ..> UC015 : <<include>>
@enduml
```

```mermaid
flowchart LR
U["Usuario"]
subgraph MOD["FinanSmart - Presupuestos"]
UC011(("UC011 Crear Presupuesto"))
UC012(("UC012 Editar Presupuesto"))
UC013(("UC013 Eliminar Presupuesto"))
UC014(("UC014 Calcular Consumo de Presupuesto"))
UC015(("UC015 Generar Estado de Presupuesto"))
UC016(("UC016 Visualizar Estado de Presupuesto"))
end
U --- UC011
U --- UC012
U --- UC013
U --- UC014
U --- UC015
U --- UC016
UC016 -. include .-> UC014
UC016 -. include .-> UC015
```

## Diagrama Metas

Archivo: docs/diagramas/casos-uso/metas/CU-Metas.puml

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
actor "Usuario" as U
rectangle "FinanSmart - Metas" {
 usecase "Crear Meta de Ahorro" as UC017
 usecase "Editar Meta" as UC018
 usecase "Eliminar Meta" as UC019
 usecase "Registrar Aporte" as UC020
 usecase "Calcular Avance de Meta" as UC021
 usecase "Calcular Aporte Mensual" as UC022
}
U --> UC017
U --> UC018
U --> UC019
U --> UC020
U --> UC021
U --> UC022
UC020 ..> UC021 : <<include>>
UC022 ..> UC021 : <<extend>>
@enduml
```

```mermaid
flowchart LR
U["Usuario"]
subgraph MOD["FinanSmart - Metas"]
UC017(("UC017 Crear Meta de Ahorro"))
UC018(("UC018 Editar Meta"))
UC019(("UC019 Eliminar Meta"))
UC020(("UC020 Registrar Aporte"))
UC021(("UC021 Calcular Avance de Meta"))
UC022(("UC022 Calcular Aporte Mensual"))
end
U --- UC017
U --- UC018
U --- UC019
U --- UC020
U --- UC021
U --- UC022
UC020 -. include .-> UC021
UC022 -. extend .-> UC021
```

## Diagrama Reportes

Archivo: docs/diagramas/casos-uso/reportes/CU-Reportes.puml

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
actor "Usuario" as U
rectangle "FinanSmart - Reportes" {
 usecase "Consultar Balance General" as UC023
 usecase "Consultar Ingresos Totales" as UC024
 usecase "Consultar Gastos Totales" as UC025
 usecase "Consultar Gastos por Categoría" as UC026
 usecase "Generar Reporte Mensual" as UC027
 usecase "Generar Gráfica Comparativa" as UC028
 usecase "Calcular Tasa de Ahorro" as UC029
 usecase "Exportar Reportes" as UC030
}
U --> UC023
U --> UC024
U --> UC025
U --> UC026
U --> UC027
U --> UC028
U --> UC029
U --> UC030
UC027 ..> UC023 : <<include>>
UC027 ..> UC024 : <<include>>
UC027 ..> UC025 : <<include>>
UC027 ..> UC026 : <<include>>
UC027 ..> UC029 : <<include>>
UC028 ..> UC027 : <<extend>>
UC030 ..> UC027 : <<extend>>
@enduml
```

```mermaid
flowchart LR
U["Usuario"]
subgraph MOD["FinanSmart - Reportes"]
UC023(("UC023 Consultar Balance General"))
UC024(("UC024 Consultar Ingresos Totales"))
UC025(("UC025 Consultar Gastos Totales"))
UC026(("UC026 Consultar Gastos por Categoría"))
UC027(("UC027 Generar Reporte Mensual"))
UC028(("UC028 Generar Gráfica Comparativa"))
UC029(("UC029 Calcular Tasa de Ahorro"))
UC030(("UC030 Exportar Reportes"))
end
U --- UC023
U --- UC024
U --- UC025
U --- UC026
U --- UC027
U --- UC028
U --- UC029
U --- UC030
UC027 -. include .-> UC023
UC027 -. include .-> UC024
UC027 -. include .-> UC025
UC027 -. include .-> UC026
UC027 -. include .-> UC029
UC028 -. extend .-> UC027
UC030 -. extend .-> UC027
```

## Diagrama Aprendizaje

Archivo: docs/diagramas/casos-uso/aprendizaje/CU-Aprendizaje.puml

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
actor "Usuario" as U
rectangle "FinanSmart - Aprendizaje" {
 usecase "Consultar Consejos Financieros" as UC031
 usecase "Consultar Cursos" as UC032
 usecase "Consultar Recomendaciones Inteligentes" as UC033
}
U --> UC031
U --> UC032
U --> UC033
@enduml
```

```mermaid
flowchart LR
U["Usuario"]
subgraph MOD["FinanSmart - Aprendizaje"]
UC031(("UC031 Consultar Consejos Financieros"))
UC032(("UC032 Consultar Cursos"))
UC033(("UC033 Consultar Recomendaciones Inteligentes"))
end
U --- UC031
U --- UC032
U --- UC033
```

## Diagrama Administración

Archivo: docs/diagramas/casos-uso/administracion/CU-Administracion.puml

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
actor "Administrador" as A
actor "Sistema FinanSmart" as SYS
rectangle "FinanSmart - Administración" {
 usecase "Gestionar Usuarios" as UC034
 usecase "Gestionar Categorías" as UC035
 usecase "Gestionar Cursos" as UC036
 usecase "Gestionar Consejos" as UC037
 usecase "Consultar Auditoría" as UC038
 usecase "Consultar Estadísticas Globales" as UC039
 usecase "Registrar evento de auditoría" as UC043
}
A --> UC034
A --> UC035
A --> UC036
A --> UC037
A --> UC038
A --> UC039
SYS --> UC043
UC034 ..> UC043 : <<include>>
UC035 ..> UC043 : <<include>>
UC036 ..> UC043 : <<include>>
UC037 ..> UC043 : <<include>>
@enduml
```

```mermaid
flowchart LR
A["Administrador"]
SYSTEM["Sistema FinanSmart"]
subgraph MOD["FinanSmart - Administración"]
UC034(("UC034 Gestionar Usuarios"))
UC035(("UC035 Gestionar Categorías"))
UC036(("UC036 Gestionar Cursos"))
UC037(("UC037 Gestionar Consejos"))
UC038(("UC038 Consultar Auditoría"))
UC039(("UC039 Consultar Estadísticas Globales"))
UC043(("UC043 Registrar evento de auditoría"))
end
A --- UC034
A --- UC035
A --- UC036
A --- UC037
A --- UC038
A --- UC039
SYSTEM --- UC043
UC034 -. include .-> UC043
UC035 -. include .-> UC043
UC036 -. include .-> UC043
UC037 -. include .-> UC043
```

## Diagrama Génesis

Archivo: docs/diagramas/casos-uso/genesis/CU-Genesis.puml

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
actor "Visitante" as V
actor "Usuario" as U
rectangle "FinanSmart - Génesis" {
 usecase "Visualizar Requisitos del Sistema" as UC040
 usecase "Visualizar Modelado del Sistema" as UC041
 usecase "Visualizar Arquitectura y Base de Datos" as UC042
}
V --> UC040
V --> UC041
V --> UC042
@enduml
```

```mermaid
flowchart LR
V["Visitante"]
U["Usuario"]
subgraph MOD["FinanSmart - Génesis"]
UC040(("UC040 Visualizar Requisitos del Sistema"))
UC041(("UC041 Visualizar Modelado del Sistema"))
UC042(("UC042 Visualizar Arquitectura y Base de Datos"))
end
V --- UC040
V --- UC041
V --- UC042
```

## Matriz de cobertura

UC-001…UC-042 tienen traza uno a uno con RF-001…RF-042 y RN-001…RN-042. RNF-001…RNF-020 se aplican transversalmente como restricciones. UC-043 soporta auditoría obligatoria según RNF-018 y RNF-020.

| RF | UC | RN | Módulo |
|---|---|---|---|
| RF-001 | UC-001 | RN-001 | Autenticación |
| RF-002 | UC-002 | RN-002 | Autenticación |
| RF-003 | UC-003 | RN-003 | Autenticación |
| RF-004 | UC-004 | RN-004 | Movimientos |
| RF-005 | UC-005 | RN-005 | Movimientos |
| RF-006 | UC-006 | RN-006 | Movimientos |
| RF-007 | UC-007 | RN-007 | Movimientos |
| RF-008 | UC-008 | RN-008 | Movimientos |
| RF-009 | UC-009 | RN-009 | Movimientos |
| RF-010 | UC-010 | RN-010 | Movimientos |
| RF-011 | UC-011 | RN-011 | Presupuestos |
| RF-012 | UC-012 | RN-012 | Presupuestos |
| RF-013 | UC-013 | RN-013 | Presupuestos |
| RF-014 | UC-014 | RN-014 | Presupuestos |
| RF-015 | UC-015 | RN-015 | Presupuestos |
| RF-016 | UC-016 | RN-016 | Presupuestos |
| RF-017 | UC-017 | RN-017 | Metas |
| RF-018 | UC-018 | RN-018 | Metas |
| RF-019 | UC-019 | RN-019 | Metas |
| RF-020 | UC-020 | RN-020 | Metas |
| RF-021 | UC-021 | RN-021 | Metas |
| RF-022 | UC-022 | RN-022 | Metas |
| RF-023 | UC-023 | RN-023 | Reportes |
| RF-024 | UC-024 | RN-024 | Reportes |
| RF-025 | UC-025 | RN-025 | Reportes |
| RF-026 | UC-026 | RN-026 | Reportes |
| RF-027 | UC-027 | RN-027 | Reportes |
| RF-028 | UC-028 | RN-028 | Reportes |
| RF-029 | UC-029 | RN-029 | Reportes |
| RF-030 | UC-030 | RN-030 | Reportes |
| RF-031 | UC-031 | RN-031 | Aprendizaje |
| RF-032 | UC-032 | RN-032 | Aprendizaje |
| RF-033 | UC-033 | RN-033 | Aprendizaje |
| RF-034 | UC-034 | RN-034 | Administración |
| RF-035 | UC-035 | RN-035 | Administración |
| RF-036 | UC-036 | RN-036 | Administración |
| RF-037 | UC-037 | RN-037 | Administración |
| RF-038 | UC-038 | RN-038 | Administración |
| RF-039 | UC-039 | RN-039 | Administración |
| RF-040 | UC-040 | RN-040 | Génesis |
| RF-041 | UC-041 | RN-041 | Génesis |
| RF-042 | UC-042 | RN-042 | Génesis |
| N/A | UC-043 | RNF-018 | Administración/transversal |



## Artefactos por módulo

Los archivos .puml son fuentes editables; los .mmd contienen Mermaid; los .png son renders listos para visualización en Génesis.

| Módulo | PlantUML | Mermaid | PNG |
|---|---|---|---|
| General | docs/diagramas/casos-uso/general/CU-General.puml | docs/diagramas/casos-uso/general/CU-General.mmd | docs/diagramas/casos-uso/general/CU-General.png |
| Autenticación | docs/diagramas/casos-uso/autenticacion/CU-Autenticacion.puml | docs/diagramas/casos-uso/autenticacion/CU-Autenticacion.mmd | docs/diagramas/casos-uso/autenticacion/CU-Autenticacion.png |
| Movimientos | docs/diagramas/casos-uso/movimientos/CU-Movimientos.puml | docs/diagramas/casos-uso/movimientos/CU-Movimientos.mmd | docs/diagramas/casos-uso/movimientos/CU-Movimientos.png |
| Presupuestos | docs/diagramas/casos-uso/presupuestos/CU-Presupuestos.puml | docs/diagramas/casos-uso/presupuestos/CU-Presupuestos.mmd | docs/diagramas/casos-uso/presupuestos/CU-Presupuestos.png |
| Metas | docs/diagramas/casos-uso/metas/CU-Metas.puml | docs/diagramas/casos-uso/metas/CU-Metas.mmd | docs/diagramas/casos-uso/metas/CU-Metas.png |
| Reportes | docs/diagramas/casos-uso/reportes/CU-Reportes.puml | docs/diagramas/casos-uso/reportes/CU-Reportes.mmd | docs/diagramas/casos-uso/reportes/CU-Reportes.png |
| Aprendizaje | docs/diagramas/casos-uso/aprendizaje/CU-Aprendizaje.puml | docs/diagramas/casos-uso/aprendizaje/CU-Aprendizaje.mmd | docs/diagramas/casos-uso/aprendizaje/CU-Aprendizaje.png |
| Administración | docs/diagramas/casos-uso/administracion/CU-Administracion.puml | docs/diagramas/casos-uso/administracion/CU-Administracion.mmd | docs/diagramas/casos-uso/administracion/CU-Administracion.png |
| Génesis | docs/diagramas/casos-uso/genesis/CU-Genesis.puml | docs/diagramas/casos-uso/genesis/CU-Genesis.mmd | docs/diagramas/casos-uso/genesis/CU-Genesis.png |