# Especificación de Requisitos de Software (ERS/SRS) — FinanSmart

**Documento:** Requisitos Funcionales · **Versión:** 1.0 · **Estado:** Borrador para validación con interesados · **Idioma/moneda:** Español Colombia / COP

## 1. Propósito y convenciones

Este documento especifica los requisitos funcionales de FinanSmart con estructura compatible con prácticas de IEEE 830 e IEEE 29148, y soporte para análisis RUP y modelado UML. Cada requisito es una unidad identificable y verificable. «Deberá» expresa una obligación normativa. Este documento no declara certificación formal ni conformidad evaluada con dichos estándares.

**Supuestos que requieren aprobación:** los perfiles son Usuario y Administrador; Génesis es una vista documental pública/autenticada según política; los datos financieros son privados por usuario; los montos se manejan en pesos colombianos; los valores de seguridad, retención y rendimiento todavía deben concretarse mediante decisiones de arquitectura. Los requisitos RF son trazables por sus códigos y las dependencias explícitas.

## 2. Alcance del producto

FinanSmart permitirá administrar finanzas personales, presupuestos y metas, consultar reportes y acceder a educación financiera. La solución comprende interfaz web, servicios de dominio, persistencia relacional MySQL y capacidades administrativas. Las recomendaciones se consideran explicables y basadas en reglas hasta que se apruebe otro mecanismo.

## 3. Actores y niveles de acceso

- **Visitante:** puede consultar acceso y material expresamente publicado.
- **Usuario autenticado:** administra exclusivamente sus datos y consulta contenido publicado.
- **Administrador autenticado:** ejecuta operaciones administrativas autorizadas; no obtiene automáticamente acceso al detalle financiero personal.
- **Sistema FinanSmart:** valida, calcula, persiste, genera respuesta y audita.
- **Servicios técnicos:** autenticación, base de datos, exportación, auditoría y monitoreo.

## 4. Especificación individual

### RF-001 — Registrar Usuario

- **Módulo:** Autenticación.
- **Objetivo:** Crear una identidad individual habilitada para usar las funciones personales de FinanSmart.
- **Descripción detallada:** El sistema deberá implementar «Registrar Usuario» como una capacidad verificable e independiente dentro de Autenticación. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Visitante no autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RNF-001, RNF-002, RF-002.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Autenticación con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Registrar Usuario». 3. El actor proporciona o solicita: nombre completo; correo electrónico; contraseña; confirmación; aceptación de términos. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: identificador de usuario; perfil básico; mensaje de resultado.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. correo normalizado único; contraseña de al menos 8 caracteres con política configurable; rol inicial Usuario; cuenta activa tras registro o pendiente de verificación si esta se habilita.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** nombre completo; correo electrónico; contraseña; confirmación; aceptación de términos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** identificador de usuario; perfil básico; mensaje de resultado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** visitante no autenticado con precondiciones válidas, **When** ejecuta «Registrar Usuario» con nombre completo, **Then** el sistema produce identificador de usuario y confirma el resultado.
  2. **Given** una entrada que infringe la regla «correo normalizado único», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-001-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-001-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-001-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-001-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Duplicación de identidad, abuso automatizado del formulario o almacenamiento de credenciales en claro.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-002 — Iniciar Sesión

- **Módulo:** Autenticación.
- **Objetivo:** Autenticar una cuenta y establecer contexto de sesión limitado al usuario.
- **Descripción detallada:** El sistema deberá implementar «Iniciar Sesión» como una capacidad verificable e independiente dentro de Autenticación. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario registrado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-001, RNF-001, RNF-002.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Autenticación con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Iniciar Sesión». 3. El actor proporciona o solicita: correo; contraseña. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: sesión autenticada; nombre y rol; destino autorizado.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. solo cuentas activas; límite de intentos configurable; mensajes no deben revelar si correo existe.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** correo; contraseña. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** sesión autenticada; nombre y rol; destino autorizado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** usuario registrado con precondiciones válidas, **When** ejecuta «Iniciar Sesión» con correo, **Then** el sistema produce sesión autenticada y confirma el resultado.
  2. **Given** una entrada que infringe la regla «solo cuentas activas», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-002-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-002-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-002-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-002-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Fuerza bruta, enumeración de usuarios, secuestro o fijación de sesión.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-003 — Cerrar Sesión

- **Módulo:** Autenticación.
- **Objetivo:** Finalizar la sesión actual y evitar que el contexto autenticado siga accesible.
- **Descripción detallada:** El sistema deberá implementar «Cerrar Sesión» como una capacidad verificable e independiente dentro de Autenticación. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-002, RNF-001.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Autenticación con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Cerrar Sesión». 3. El actor proporciona o solicita: solicitud de cierre; token o cookie de sesión. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: confirmación; invalidación de sesión; navegación a acceso público.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. revocar sesión del lado servidor; limpiar datos de sesión del cliente.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** solicitud de cierre; token o cookie de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** confirmación; invalidación de sesión; navegación a acceso público. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Cerrar Sesión» con solicitud de cierre, **Then** el sistema produce confirmación y confirma el resultado.
  2. **Given** una entrada que infringe la regla «revocar sesión del lado servidor», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-003-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-003-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-003-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-003-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Token persistente o datos privados visibles después del cierre.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-004 — Registrar Ingreso

- **Módulo:** Movimientos.
- **Objetivo:** Registrar una entrada de dinero atribuida al usuario y reflejarla en sus agregados.
- **Descripción detallada:** El sistema deberá implementar «Registrar Ingreso» como una capacidad verificable e independiente dentro de Movimientos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-002, RF-035, RNF-013, RNF-016.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Movimientos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Registrar Ingreso». 3. El actor proporciona o solicita: fecha; categoría de tipo ingreso; descripción; monto COP. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: movimiento persistido; balance e informes recalculables.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. monto mayor que cero; categoría activa y de ingreso; propiedad del usuario; fecha permitida por política.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** fecha; categoría de tipo ingreso; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** movimiento persistido; balance e informes recalculables. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Balance = Σ ingresos − Σ gastos.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Registrar Ingreso» con fecha, **Then** el sistema produce movimiento persistido y confirma el resultado.
  2. **Given** una entrada que infringe la regla «monto mayor que cero», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-004-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-004-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-004-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-004-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Ingreso duplicado o asignación de categoría incompatible.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-005 — Registrar Gasto

- **Módulo:** Movimientos.
- **Objetivo:** Registrar una salida de dinero individual para el análisis financiero personal.
- **Descripción detallada:** El sistema deberá implementar «Registrar Gasto» como una capacidad verificable e independiente dentro de Movimientos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-002, RF-035, RF-014, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Movimientos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Registrar Gasto». 3. El actor proporciona o solicita: fecha; categoría de tipo gasto; descripción; monto COP. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: movimiento persistido; consumo de presupuesto y totales recalculables.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. monto > 0; categoría activa y de gasto; no permitir moneda distinta de COP en el MVP.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** fecha; categoría de tipo gasto; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** movimiento persistido; consumo de presupuesto y totales recalculables. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Consumo = suma de gastos que coinciden en usuario, categoría y periodo.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Registrar Gasto» con fecha, **Then** el sistema produce movimiento persistido y confirma el resultado.
  2. **Given** una entrada que infringe la regla «monto > 0», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-005-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-005-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-005-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-005-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Categoría incorrecta, fecha errada o gasto duplicado.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-006 — Editar Movimiento

- **Módulo:** Movimientos.
- **Objetivo:** Corregir datos de un movimiento propio preservando su identidad y rastro de auditoría.
- **Descripción detallada:** El sistema deberá implementar «Editar Movimiento» como una capacidad verificable e independiente dentro de Movimientos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado propietario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-004 o RF-005, RF-038, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Movimientos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Editar Movimiento». 3. El actor proporciona o solicita: id del movimiento; campos editables; versión vigente. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: movimiento actualizado; agregados invalidados/recalculados; auditoría.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. el movimiento debe pertenecer al usuario; validación completa; conservar creador e identificador.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** id del movimiento; campos editables; versión vigente. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** movimiento actualizado; agregados invalidados/recalculados; auditoría. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Recalcular agregados con el estado actualizado.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado propietario con precondiciones válidas, **When** ejecuta «Editar Movimiento» con id del movimiento, **Then** el sistema produce movimiento actualizado y confirma el resultado.
  2. **Given** una entrada que infringe la regla «el movimiento debe pertenecer al usuario», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-006-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-006-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-006-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-006-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Edición concurrente sobrescribe cambios o altera datos ajenos.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-007 — Eliminar Movimiento

- **Módulo:** Movimientos.
- **Objetivo:** Eliminar o anular un movimiento propio de manera controlada y recalcular resultados afectados.
- **Descripción detallada:** El sistema deberá implementar «Eliminar Movimiento» como una capacidad verificable e independiente dentro de Movimientos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado propietario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-004, RF-005, RF-038, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Movimientos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Eliminar Movimiento». 3. El actor proporciona o solicita: id; confirmación explícita; motivo opcional. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: confirmación; estado eliminado/anulado; auditoría; reportes recalculados.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. confirmación requerida; eliminación lógica preferida cuando exista auditoría o reporte histórico.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** id; confirmación explícita; motivo opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** confirmación; estado eliminado/anulado; auditoría; reportes recalculados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Totales posteriores = agregados sin el movimiento eliminado.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado propietario con precondiciones válidas, **When** ejecuta «Eliminar Movimiento» con id, **Then** el sistema produce confirmación y confirma el resultado.
  2. **Given** una entrada que infringe la regla «confirmación requerida», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-007-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-007-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-007-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-007-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Pérdida irreversible o inconsistencia con presupuesto y reportes.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-008 — Consultar Historial de Movimientos

- **Módulo:** Movimientos.
- **Objetivo:** Presentar el historial propio de forma paginada y ordenada para revisión.
- **Descripción detallada:** El sistema deberá implementar «Consultar Historial de Movimientos» como una capacidad verificable e independiente dentro de Movimientos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-004, RF-005, RNF-001, RNF-008.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Movimientos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Consultar Historial de Movimientos». 3. El actor proporciona o solicita: usuario de sesión; rango de fechas opcional; página y tamaño. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: lista de movimientos; totales de página; estado sin resultados.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. aislamiento por usuario; orden por fecha descendente y desempate por id; paginación acotada.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** usuario de sesión; rango de fechas opcional; página y tamaño. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** lista de movimientos; totales de página; estado sin resultados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Consultar Historial de Movimientos» con usuario de sesión, **Then** el sistema produce lista de movimientos y confirma el resultado.
  2. **Given** una entrada que infringe la regla «aislamiento por usuario», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-008-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-008-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-008-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-008-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Exposición entre usuarios o consulta demasiado costosa.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-009 — Buscar Movimientos

- **Módulo:** Movimientos.
- **Objetivo:** Localizar movimientos propios mediante texto libre en campos permitidos.
- **Descripción detallada:** El sistema deberá implementar «Buscar Movimientos» como una capacidad verificable e independiente dentro de Movimientos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-008, RNF-001, RNF-008.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Movimientos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Buscar Movimientos». 3. El actor proporciona o solicita: cadena de búsqueda; parámetros de paginación. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: coincidencias por descripción/categoría; cantidad y paginación.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. búsqueda sin distinguir mayúsculas; escapar comodines; ámbito restringido al usuario.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** cadena de búsqueda; parámetros de paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** coincidencias por descripción/categoría; cantidad y paginación. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Buscar Movimientos» con cadena de búsqueda, **Then** el sistema produce coincidencias por descripción/categoría y confirma el resultado.
  2. **Given** una entrada que infringe la regla «búsqueda sin distinguir mayúsculas», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-009-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-009-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-009-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-009-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Búsqueda amplia filtra información no autorizada o degrada respuesta.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-010 — Filtrar Movimientos

- **Módulo:** Movimientos.
- **Objetivo:** Reducir el historial por criterios financieros combinables.
- **Descripción detallada:** El sistema deberá implementar «Filtrar Movimientos» como una capacidad verificable e independiente dentro de Movimientos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-008, RF-035, RNF-008.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Movimientos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Filtrar Movimientos». 3. El actor proporciona o solicita: fecha inicial/final; tipo; categoría; monto mínimo/máximo. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: lista filtrada; criterios activos; conteo.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. fecha inicial ≤ final; mínimo ≤ máximo; cada filtro opcional se combina con AND.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** fecha inicial/final; tipo; categoría; monto mínimo/máximo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** lista filtrada; criterios activos; conteo. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Filtrar Movimientos» con fecha inicial/final, **Then** el sistema produce lista filtrada y confirma el resultado.
  2. **Given** una entrada que infringe la regla «fecha inicial ≤ final», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-010-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-010-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-010-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-010-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Criterios ambiguos o intervalos inválidos omiten registros.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-011 — Crear Presupuesto

- **Módulo:** Presupuestos.
- **Objetivo:** Definir un límite mensual de gasto para una categoría personal.
- **Descripción detallada:** El sistema deberá implementar «Crear Presupuesto» como una capacidad verificable e independiente dentro de Presupuestos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-002, RF-035, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Presupuestos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Crear Presupuesto». 3. El actor proporciona o solicita: categoría; periodo YYYY-MM; monto límite COP. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: presupuesto creado; estado de consumo inicial.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. límite > 0; categoría de gasto activa; unicidad por usuario/categoría/periodo.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** categoría; periodo YYYY-MM; monto límite COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** presupuesto creado; estado de consumo inicial. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Porcentaje = gastado / límite × 100.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Crear Presupuesto» con categoría, **Then** el sistema produce presupuesto creado y confirma el resultado.
  2. **Given** una entrada que infringe la regla «límite > 0», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-011-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-011-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-011-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-011-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Presupuestos duplicados o periodo mal formado.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-012 — Editar Presupuesto

- **Módulo:** Presupuestos.
- **Objetivo:** Modificar límite, categoría o periodo de un presupuesto propio conforme a reglas de unicidad.
- **Descripción detallada:** El sistema deberá implementar «Editar Presupuesto» como una capacidad verificable e independiente dentro de Presupuestos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado propietario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-011, RF-014, RF-015.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Presupuestos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Editar Presupuesto». 3. El actor proporciona o solicita: id; nuevos campos; versión. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: presupuesto actualizado; consumo y estado recalculados.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. propiedad verificada; límite > 0; validar colisión con otro presupuesto.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** id; nuevos campos; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** presupuesto actualizado; consumo y estado recalculados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Porcentaje actualizado = gastado / nuevo límite × 100.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado propietario con precondiciones válidas, **When** ejecuta «Editar Presupuesto» con id, **Then** el sistema produce presupuesto actualizado y confirma el resultado.
  2. **Given** una entrada que infringe la regla «propiedad verificada», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-012-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-012-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-012-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-012-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Cambio de categoría reasigna incorrectamente gastos.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-013 — Eliminar Presupuesto

- **Módulo:** Presupuestos.
- **Objetivo:** Retirar un presupuesto propio sin borrar los movimientos asociados.
- **Descripción detallada:** El sistema deberá implementar «Eliminar Presupuesto» como una capacidad verificable e independiente dentro de Presupuestos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado propietario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-011, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Presupuestos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Eliminar Presupuesto». 3. El actor proporciona o solicita: id del presupuesto; confirmación. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: presupuesto eliminado/inactivo; movimientos intactos.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. confirmación; la eliminación no afecta transacciones financieras.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** id del presupuesto; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** presupuesto eliminado/inactivo; movimientos intactos. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado propietario con precondiciones válidas, **When** ejecuta «Eliminar Presupuesto» con id del presupuesto, **Then** el sistema produce presupuesto eliminado/inactivo y confirma el resultado.
  2. **Given** una entrada que infringe la regla «confirmación», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-013-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-013-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-013-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-013-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Borrado en cascada elimina gastos por error.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-014 — Calcular Consumo de Presupuesto

- **Módulo:** Presupuestos.
- **Objetivo:** Obtener el valor acumulado de gastos válidos para cada presupuesto.
- **Descripción detallada:** El sistema deberá implementar «Calcular Consumo de Presupuesto» como una capacidad verificable e independiente dentro de Presupuestos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Sistema; Usuario como solicitante.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-005, RF-011, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Presupuestos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Calcular Consumo de Presupuesto». 3. El actor proporciona o solicita: presupuesto; gastos del usuario en categoría y periodo. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: gastado COP; porcentaje de consumo.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. incluir únicamente gastos no anulados de la categoría/periodo y usuario coincidentes.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** presupuesto; gastos del usuario en categoría y periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** gastado COP; porcentaje de consumo. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Gastado = Σ monto; porcentaje = (gastado / monto presupuestado) × 100.
- **Criterios de aceptación:**
  1. **Given** sistema; usuario como solicitante con precondiciones válidas, **When** ejecuta «Calcular Consumo de Presupuesto» con presupuesto, **Then** el sistema produce gastado COP y confirma el resultado.
  2. **Given** una entrada que infringe la regla «incluir únicamente gastos no anulados de la categoría/periodo y usuario coincidentes», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-014-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-014-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-014-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-014-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Duplicación de suma, moneda no homogénea o límite cero.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-015 — Generar Estado de Presupuesto

- **Módulo:** Presupuestos.
- **Objetivo:** Clasificar automáticamente un presupuesto a partir de su porcentaje de consumo.
- **Descripción detallada:** El sistema deberá implementar «Generar Estado de Presupuesto» como una capacidad verificable e independiente dentro de Presupuestos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Sistema.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-014.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Presupuestos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Generar Estado de Presupuesto». 3. El actor proporciona o solicita: porcentaje calculado. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: estado OK, ALERTA o EXCEDIDO.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. OK si <80%; ALERTA si ≥80% y <100%; EXCEDIDO si ≥100%; comparar con precisión decimal.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** porcentaje calculado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** estado OK, ALERTA o EXCEDIDO. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Estado=f(p): p<80 OK; 80≤p<100 ALERTA; p≥100 EXCEDIDO.
- **Criterios de aceptación:**
  1. **Given** sistema con precondiciones válidas, **When** ejecuta «Generar Estado de Presupuesto» con porcentaje calculado, **Then** el sistema produce estado OK, ALERTA o EXCEDIDO y confirma el resultado.
  2. **Given** una entrada que infringe la regla «OK si <80%», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-015-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-015-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-015-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-015-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Error en límites exactos causa alertas tardías.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-016 — Visualizar Estado de Presupuesto

- **Módulo:** Presupuestos.
- **Objetivo:** Mostrar límites, consumo y estado de cada presupuesto al propietario.
- **Descripción detallada:** El sistema deberá implementar «Visualizar Estado de Presupuesto» como una capacidad verificable e independiente dentro de Presupuestos. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado propietario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-014, RF-015, RNF-009, RNF-010.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Presupuestos con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Visualizar Estado de Presupuesto». 3. El actor proporciona o solicita: periodo; presupuestos propios. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: monto límite; gastado; porcentaje; etiqueta y señal visual accesible.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. mostrar COP; indicar periodo; estado no depender solo del color.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** periodo; presupuestos propios. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** monto límite; gastado; porcentaje; etiqueta y señal visual accesible. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Progreso visual = min(porcentaje,100) sin alterar valor numérico.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado propietario con precondiciones válidas, **When** ejecuta «Visualizar Estado de Presupuesto» con periodo, **Then** el sistema produce monto límite y confirma el resultado.
  2. **Given** una entrada que infringe la regla «mostrar COP», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-016-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-016-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-016-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-016-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Indicador solo cromático o valor desactualizado.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-017 — Crear Meta de Ahorro

- **Módulo:** Metas.
- **Objetivo:** Registrar un objetivo monetario de ahorro del usuario.
- **Descripción detallada:** El sistema deberá implementar «Crear Meta de Ahorro» como una capacidad verificable e independiente dentro de Metas. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-002, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Metas con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Crear Meta de Ahorro». 3. El actor proporciona o solicita: nombre; monto objetivo COP; fecha límite opcional. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: meta creada; progreso inicial cero.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. objetivo > 0; fecha límite no anterior a creación, salvo política que permita metas vencidas.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** nombre; monto objetivo COP; fecha límite opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** meta creada; progreso inicial cero. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Avance inicial = 0 / objetivo × 100.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Crear Meta de Ahorro» con nombre, **Then** el sistema produce meta creada y confirma el resultado.
  2. **Given** una entrada que infringe la regla «objetivo > 0», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-017-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-017-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-017-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-017-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Objetivo inválido o metas duplicadas confunden seguimiento.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-018 — Editar Meta

- **Módulo:** Metas.
- **Objetivo:** Modificar datos de una meta propia sin perder aportes previamente registrados.
- **Descripción detallada:** El sistema deberá implementar «Editar Meta» como una capacidad verificable e independiente dentro de Metas. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado propietario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-017, RF-021.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Metas con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Editar Meta». 3. El actor proporciona o solicita: id; nombre; objetivo; fecha límite. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: meta actualizada; porcentaje recalculado.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. objetivo > 0 y no menor que ahorro existente sin confirmación/regla explícita.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** id; nombre; objetivo; fecha límite. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** meta actualizada; porcentaje recalculado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Porcentaje = ahorrado / nuevo objetivo × 100.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado propietario con precondiciones válidas, **When** ejecuta «Editar Meta» con id, **Then** el sistema produce meta actualizada y confirma el resultado.
  2. **Given** una entrada que infringe la regla «objetivo > 0 y no menor que ahorro existente sin confirmación/regla explícita», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-018-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-018-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-018-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-018-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Reducir objetivo bajo monto ahorrado genera porcentaje superior a 100.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-019 — Eliminar Meta

- **Módulo:** Metas.
- **Objetivo:** Retirar una meta propia preservando movimientos y registro contable independientes.
- **Descripción detallada:** El sistema deberá implementar «Eliminar Meta» como una capacidad verificable e independiente dentro de Metas. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado propietario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-017, RF-038, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Metas con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Eliminar Meta». 3. El actor proporciona o solicita: id; confirmación. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: meta eliminada/inactiva; confirmación.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. eliminar meta no borra ingresos/gastos; preservar auditoría.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** id; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** meta eliminada/inactiva; confirmación. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado propietario con precondiciones válidas, **When** ejecuta «Eliminar Meta» con id, **Then** el sistema produce meta eliminada/inactiva y confirma el resultado.
  2. **Given** una entrada que infringe la regla «eliminar meta no borra ingresos/gastos», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-019-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-019-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-019-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-019-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Pérdida de historial de aportes.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-020 — Registrar Aporte

- **Módulo:** Metas.
- **Objetivo:** Incrementar el ahorro acumulado de una meta mediante un aporte validado.
- **Descripción detallada:** El sistema deberá implementar «Registrar Aporte» como una capacidad verificable e independiente dentro de Metas. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado propietario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-017, RF-021, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Metas con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Registrar Aporte». 3. El actor proporciona o solicita: meta; monto positivo COP; fecha; referencia opcional. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: aporte persistido; nuevo ahorrado; avance recalculado.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. monto > 0; meta propia activa; política define si se admiten aportes sobre objetivo.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** meta; monto positivo COP; fecha; referencia opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** aporte persistido; nuevo ahorrado; avance recalculado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Nuevo ahorrado = ahorrado anterior + aporte.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado propietario con precondiciones válidas, **When** ejecuta «Registrar Aporte» con meta, **Then** el sistema produce aporte persistido y confirma el resultado.
  2. **Given** una entrada que infringe la regla «monto > 0», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-020-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-020-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-020-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-020-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Aporte repetido por reintento de solicitud.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-021 — Calcular Avance de Meta

- **Módulo:** Metas.
- **Objetivo:** Calcular el porcentaje del objetivo alcanzado en una fecha de corte.
- **Descripción detallada:** El sistema deberá implementar «Calcular Avance de Meta» como una capacidad verificable e independiente dentro de Metas. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Sistema.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-020.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Metas con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Calcular Avance de Meta». 3. El actor proporciona o solicita: objetivo; suma de aportes válidos. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: monto ahorrado; porcentaje de avance.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. objetivo positivo; exponer porcentaje real y limitar solo la barra visual a 100%.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** objetivo; suma de aportes válidos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** monto ahorrado; porcentaje de avance. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Avance (%) = (ahorrado / objetivo) × 100.
- **Criterios de aceptación:**
  1. **Given** sistema con precondiciones válidas, **When** ejecuta «Calcular Avance de Meta» con objetivo, **Then** el sistema produce monto ahorrado y confirma el resultado.
  2. **Given** una entrada que infringe la regla «objetivo positivo», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-021-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-021-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-021-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-021-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** División por cero o truncamiento oculta excedente.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-022 — Calcular Aporte Mensual

- **Módulo:** Metas.
- **Objetivo:** Estimar un aporte mensual uniforme para alcanzar una meta en el tiempo restante.
- **Descripción detallada:** El sistema deberá implementar «Calcular Aporte Mensual» como una capacidad verificable e independiente dentro de Metas. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Sistema; Usuario solicitante.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-017, RF-021.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Metas con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Calcular Aporte Mensual». 3. El actor proporciona o solicita: objetivo; ahorrado; fecha límite; fecha de cálculo. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: COP mensual sugerido; meses restantes.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. si fecha vencida mostrar meta vencida; si meses=0 sugerir saldo restante como aporte inmediato.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** objetivo; ahorrado; fecha límite; fecha de cálculo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** COP mensual sugerido; meses restantes. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Aporte mensual = max(0, objetivo−ahorrado) / meses restantes.
- **Criterios de aceptación:**
  1. **Given** sistema; usuario solicitante con precondiciones válidas, **When** ejecuta «Calcular Aporte Mensual» con objetivo, **Then** el sistema produce COP mensual sugerido y confirma el resultado.
  2. **Given** una entrada que infringe la regla «si fecha vencida mostrar meta vencida», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-022-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-022-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-022-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-022-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Recomendación no contempla ingresos variables ni rendimientos.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-023 — Consultar Balance General

- **Módulo:** Dashboard Usuario/Reportes.
- **Objetivo:** Mostrar posición neta calculada para un periodo seleccionado.
- **Descripción detallada:** El sistema deberá implementar «Consultar Balance General» como una capacidad verificable e independiente dentro de Dashboard Usuario/Reportes. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-004, RF-005, RF-024, RF-025, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Dashboard Usuario/Reportes con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Consultar Balance General». 3. El actor proporciona o solicita: periodo/rango; usuario de sesión. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: ingresos, gastos y balance COP.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. solo movimientos vigentes del usuario; fechas inclusivas y zona horaria definida.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** periodo/rango; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** ingresos, gastos y balance COP. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Balance = ingresos − gastos.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Consultar Balance General» con periodo/rango, **Then** el sistema produce ingresos, gastos y balance COP y confirma el resultado.
  2. **Given** una entrada que infringe la regla «solo movimientos vigentes del usuario», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-023-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-023-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-023-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-023-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Presentar balance parcial como disponible sin aclaración.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-024 — Consultar Ingresos Totales

- **Módulo:** Dashboard Usuario/Reportes.
- **Objetivo:** Consolidar ingresos propios durante un rango.
- **Descripción detallada:** El sistema deberá implementar «Consultar Ingresos Totales» como una capacidad verificable e independiente dentro de Dashboard Usuario/Reportes. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-004, RF-023.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Dashboard Usuario/Reportes con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Consultar Ingresos Totales». 3. El actor proporciona o solicita: rango de fechas; usuario de sesión. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: total ingresos COP y periodo consultado.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. solo tipo ingreso y registros vigentes; evitar duplicación.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** total ingresos COP y periodo consultado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Ingresos = Σ monto de ingresos.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Consultar Ingresos Totales» con rango de fechas, **Then** el sistema produce total ingresos COP y periodo consultado y confirma el resultado.
  2. **Given** una entrada que infringe la regla «solo tipo ingreso y registros vigentes», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-024-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-024-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-024-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-024-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Rangos de fechas inconsistentes entre pantallas.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-025 — Consultar Gastos Totales

- **Módulo:** Dashboard Usuario/Reportes.
- **Objetivo:** Consolidar gastos propios durante un rango.
- **Descripción detallada:** El sistema deberá implementar «Consultar Gastos Totales» como una capacidad verificable e independiente dentro de Dashboard Usuario/Reportes. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-005, RF-023.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Dashboard Usuario/Reportes con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Consultar Gastos Totales». 3. El actor proporciona o solicita: rango de fechas; usuario de sesión. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: total gastos COP y periodo consultado.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. solo tipo gasto y registros vigentes.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** total gastos COP y periodo consultado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Gastos = Σ monto de gastos.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Consultar Gastos Totales» con rango de fechas, **Then** el sistema produce total gastos COP y periodo consultado y confirma el resultado.
  2. **Given** una entrada que infringe la regla «solo tipo gasto y registros vigentes», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-025-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-025-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-025-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-025-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Incluir aportes/metas sin definición contable.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-026 — Consultar Gastos por Categoría

- **Módulo:** Reportes.
- **Objetivo:** Desglosar gastos por categoría para analizar distribución.
- **Descripción detallada:** El sistema deberá implementar «Consultar Gastos por Categoría» como una capacidad verificable e independiente dentro de Reportes. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-005, RF-035, RF-025.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Reportes con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Consultar Gastos por Categoría». 3. El actor proporciona o solicita: periodo; usuario. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: categoría; monto; porcentaje del gasto total.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. categorías sin movimientos pueden omitirse o mostrarse en cero consistentemente.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** periodo; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** categoría; monto; porcentaje del gasto total. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Porcentaje categoría = gasto categoría / gasto total × 100.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Consultar Gastos por Categoría» con periodo, **Then** el sistema produce categoría y confirma el resultado.
  2. **Given** una entrada que infringe la regla «categorías sin movimientos pueden omitirse o mostrarse en cero consistentemente», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-026-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-026-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-026-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-026-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Porcentajes no suman 100 por redondeo o categorías archivadas.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-027 — Generar Reporte Mensual

- **Módulo:** Reportes.
- **Objetivo:** Construir un informe consolidado de un mes calendario.
- **Descripción detallada:** El sistema deberá implementar «Generar Reporte Mensual» como una capacidad verificable e independiente dentro de Reportes. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-023, RF-024, RF-025, RF-026.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Reportes con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Generar Reporte Mensual». 3. El actor proporciona o solicita: mes YYYY-MM; usuario. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: ingresos, gastos, balance, distribución y metadatos.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. mes válido; datos limitados al usuario; cierre mensual no bloquea correcciones autorizadas.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** mes YYYY-MM; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** ingresos, gastos, balance, distribución y metadatos. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Balance=I−G; tasa=(I−G)/I×100 cuando I>0.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Generar Reporte Mensual» con mes YYYY-MM, **Then** el sistema produce ingresos, gastos, balance, distribución y metadatos y confirma el resultado.
  2. **Given** una entrada que infringe la regla «mes válido», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-027-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-027-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-027-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-027-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Reporte histórico muta después de editar movimientos sin indicar fecha de corte.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-028 — Generar Gráfica Comparativa

- **Módulo:** Reportes.
- **Objetivo:** Representar series de ingresos y gastos comparables por periodo y categoría.
- **Descripción detallada:** El sistema deberá implementar «Generar Gráfica Comparativa» como una capacidad verificable e independiente dentro de Reportes. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-024, RF-025, RF-026, RNF-010.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Reportes con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Generar Gráfica Comparativa». 3. El actor proporciona o solicita: rango; granularidad; serie elegida. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: datos etiquetados para barras, pastel y línea; leyenda y unidades.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. ejes y leyendas explícitos; montos COP; cero ingresos no debe producir división.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** rango; granularidad; serie elegida. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** datos etiquetados para barras, pastel y línea; leyenda y unidades. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Agregados según granularidad seleccionada.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Generar Gráfica Comparativa» con rango, **Then** el sistema produce datos etiquetados para barras, pastel y línea y confirma el resultado.
  2. **Given** una entrada que infringe la regla «ejes y leyendas explícitos», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-028-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-028-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-028-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-028-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Interpretación engañosa por escalas o categorías agregadas.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-029 — Calcular Tasa de Ahorro

- **Módulo:** Reportes.
- **Objetivo:** Calcular proporción del ingreso neto no gastado en el periodo.
- **Descripción detallada:** El sistema deberá implementar «Calcular Tasa de Ahorro» como una capacidad verificable e independiente dentro de Reportes. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-023, RF-024, RF-025.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Reportes con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Calcular Tasa de Ahorro». 3. El actor proporciona o solicita: ingresos; gastos; periodo. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: tasa porcentual; estado sin base cuando ingresos=0.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. definir ahorro como ingresos menos gastos; reportar indefinida si ingresos=0.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** ingresos; gastos; periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** tasa porcentual; estado sin base cuando ingresos=0. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Tasa (%) = ((ingresos−gastos) / ingresos) × 100.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Calcular Tasa de Ahorro» con ingresos, **Then** el sistema produce tasa porcentual y confirma el resultado.
  2. **Given** una entrada que infringe la regla «definir ahorro como ingresos menos gastos», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-029-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-029-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-029-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-029-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Tasa negativa o >100 sin contexto se interpreta incorrectamente.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-030 — Exportar Reportes

- **Módulo:** Reportes.
- **Objetivo:** Descargar un reporte autorizado en un formato interoperable.
- **Descripción detallada:** El sistema deberá implementar «Exportar Reportes» como una capacidad verificable e independiente dentro de Reportes. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-027, RNF-001, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Reportes con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Exportar Reportes». 3. El actor proporciona o solicita: reporte; periodo; formato CSV/PDF aprobado. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: archivo descargable; nombre; fecha de generación.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. solo datos propios; escapar fórmulas CSV; respetar formato regional COP.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** reporte; periodo; formato CSV/PDF aprobado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** archivo descargable; nombre; fecha de generación. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Exportar mismos agregados que la vista.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Exportar Reportes» con reporte, **Then** el sistema produce archivo descargable y confirma el resultado.
  2. **Given** una entrada que infringe la regla «solo datos propios», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-030-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-030-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-030-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-030-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** CSV injection o exportación de datos de otro usuario.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-031 — Consultar Consejos Financieros

- **Módulo:** Aprendizaje Financiero.
- **Objetivo:** Presentar consejos editoriales publicados y vigentes.
- **Descripción detallada:** El sistema deberá implementar «Consultar Consejos Financieros» como una capacidad verificable e independiente dentro de Aprendizaje Financiero. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado o visitante según política.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-037, RNF-019.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Aprendizaje Financiero con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Consultar Consejos Financieros». 3. El actor proporciona o solicita: tema/filtro opcional; paginación. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: consejos con título, contenido, tema y fecha.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. mostrar contenido publicado; sanitizar HTML; contenido no sustituye asesoría personalizada.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** tema/filtro opcional; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** consejos con título, contenido, tema y fecha. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado o visitante según política con precondiciones válidas, **When** ejecuta «Consultar Consejos Financieros» con tema/filtro opcional, **Then** el sistema produce consejos con título, contenido, tema y fecha y confirma el resultado.
  2. **Given** una entrada que infringe la regla «mostrar contenido publicado», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-031-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-031-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-031-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-031-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Contenido desactualizado, engañoso o contenido activo malicioso.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-032 — Consultar Cursos

- **Módulo:** Aprendizaje Financiero.
- **Objetivo:** Permitir explorar cursos disponibles por nivel o tema.
- **Descripción detallada:** El sistema deberá implementar «Consultar Cursos» como una capacidad verificable e independiente dentro de Aprendizaje Financiero. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado o visitante.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-036, RNF-008.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Aprendizaje Financiero con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Consultar Cursos». 3. El actor proporciona o solicita: nivel/tema; página. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: catálogo con título, descripción, duración y enlace.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. solo publicados; validar enlace; no exponer cursos en borrador.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** nivel/tema; página. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** catálogo con título, descripción, duración y enlace. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado o visitante con precondiciones válidas, **When** ejecuta «Consultar Cursos» con nivel/tema, **Then** el sistema produce catálogo con título, descripción, duración y enlace y confirma el resultado.
  2. **Given** una entrada que infringe la regla «solo publicados», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-032-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-032-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-032-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-032-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Enlaces rotos o contenido no autorizado.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-033 — Consultar Recomendaciones Inteligentes

- **Módulo:** Aprendizaje Financiero.
- **Objetivo:** Generar sugerencias explicables derivadas de patrones financieros del propio usuario.
- **Descripción detallada:** El sistema deberá implementar «Consultar Recomendaciones Inteligentes» como una capacidad verificable e independiente dentro de Aprendizaje Financiero. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Usuario autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-014, RF-021, RF-023, RF-029, RNF-001.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Aprendizaje Financiero con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Consultar Recomendaciones Inteligentes». 3. El actor proporciona o solicita: resumen de movimientos, presupuestos y metas; preferencias. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: recomendación, motivo, periodo y acción sugerida.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. usar solo datos propios; indicar regla que originó recomendación; no afirmar certeza ni asesoría financiera.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** resumen de movimientos, presupuestos y metas; preferencias. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** recomendación, motivo, periodo y acción sugerida. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Reglas determinísticas configuradas; sin modelo opaco en MVP.
- **Criterios de aceptación:**
  1. **Given** usuario autenticado con precondiciones válidas, **When** ejecuta «Consultar Recomendaciones Inteligentes» con resumen de movimientos, presupuestos y metas, **Then** el sistema produce recomendación, motivo, periodo y acción sugerida y confirma el resultado.
  2. **Given** una entrada que infringe la regla «usar solo datos propios», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-033-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-033-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-033-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-033-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Inferencias incorrectas, sesgo o recomendación perjudicial.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-034 — Gestionar Usuarios

- **Módulo:** Administración.
- **Objetivo:** Permitir al administrador consultar, crear, modificar, desactivar y reactivar cuentas.
- **Descripción detallada:** El sistema deberá implementar «Gestionar Usuarios» como una capacidad verificable e independiente dentro de Administración. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Administrador autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RNF-001, RNF-018, RNF-016.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Administración con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Gestionar Usuarios». 3. El actor proporciona o solicita: filtros; datos de perfil; rol; estado; motivo. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: lista paginada; resultado de operación; auditoría.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. RBAC; no consultar contraseñas; proteger último administrador activo; confirmar desactivación.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** filtros; datos de perfil; rol; estado; motivo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** lista paginada; resultado de operación; auditoría. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** administrador autenticado con precondiciones válidas, **When** ejecuta «Gestionar Usuarios» con filtros, **Then** el sistema produce lista paginada y confirma el resultado.
  2. **Given** una entrada que infringe la regla «RBAC», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-034-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-034-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-034-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-034-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Escalada de privilegios o bloqueo de administración.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-035 — Gestionar Categorías

- **Módulo:** Administración.
- **Objetivo:** Mantener catálogo de categorías de ingreso y gasto con estado y color.
- **Descripción detallada:** El sistema deberá implementar «Gestionar Categorías» como una capacidad verificable e independiente dentro de Administración. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Administrador autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-004, RF-005, RF-011, RNF-016.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Administración con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Gestionar Categorías». 3. El actor proporciona o solicita: nombre; tipo; color; activo. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: categoría persistida; resultado; impacto de uso existente.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. nombre único dentro del tipo; no borrar si hay referencias, preferir inactivar.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** nombre; tipo; color; activo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** categoría persistida; resultado; impacto de uso existente. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** administrador autenticado con precondiciones válidas, **When** ejecuta «Gestionar Categorías» con nombre, **Then** el sistema produce categoría persistida y confirma el resultado.
  2. **Given** una entrada que infringe la regla «nombre único dentro del tipo», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-035-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-035-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-035-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-035-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Reclasificación histórica accidental.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-036 — Gestionar Cursos

- **Módulo:** Administración.
- **Objetivo:** Crear, modificar, publicar, despublicar o retirar cursos del catálogo.
- **Descripción detallada:** El sistema deberá implementar «Gestionar Cursos» como una capacidad verificable e independiente dentro de Administración. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Administrador autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-032, RNF-018.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Administración con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Gestionar Cursos». 3. El actor proporciona o solicita: título; descripción; nivel; duración; URL; publicación. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: curso actualizado y visible según estado.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. contenido no vacío; URL validada; duración no negativa; cambios auditados.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** título; descripción; nivel; duración; URL; publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** curso actualizado y visible según estado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** administrador autenticado con precondiciones válidas, **When** ejecuta «Gestionar Cursos» con título, **Then** el sistema produce curso actualizado y visible según estado y confirma el resultado.
  2. **Given** una entrada que infringe la regla «contenido no vacío», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-036-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-036-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-036-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-036-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Publicar curso con material erróneo o enlace peligroso.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-037 — Gestionar Consejos

- **Módulo:** Administración.
- **Objetivo:** Administrar contenido de consejos y controlar su publicación.
- **Descripción detallada:** El sistema deberá implementar «Gestionar Consejos» como una capacidad verificable e independiente dentro de Administración. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Administrador autenticado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-031, RNF-018.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Administración con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Gestionar Consejos». 3. El actor proporciona o solicita: título; cuerpo; tema; estado de publicación. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: consejo almacenado; vista previa y estado.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. sanitizar contenido; solo rol autorizado publica; registrar autor y cambios.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** título; cuerpo; tema; estado de publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** consejo almacenado; vista previa y estado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** administrador autenticado con precondiciones válidas, **When** ejecuta «Gestionar Consejos» con título, **Then** el sistema produce consejo almacenado y confirma el resultado.
  2. **Given** una entrada que infringe la regla «sanitizar contenido», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-037-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-037-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-037-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-037-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** XSS almacenado o consejo perjudicial.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-038 — Consultar Auditoría

- **Módulo:** Administración.
- **Objetivo:** Consultar eventos de operaciones sensibles con filtros y trazabilidad.
- **Descripción detallada:** El sistema deberá implementar «Consultar Auditoría» como una capacidad verificable e independiente dentro de Administración. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Administrador con permiso de auditoría.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-006, RF-007, RF-034, RF-035, RF-036, RF-037, RNF-018.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Administración con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Consultar Auditoría». 3. El actor proporciona o solicita: rango de tiempo; actor; entidad; acción; paginación. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: eventos ordenados; actor; fecha; entidad; resultado y detalle permitido.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. solo lectura; no incluir secretos; alcance y retención configurables; cada consulta puede auditarse.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** rango de tiempo; actor; entidad; acción; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** eventos ordenados; actor; fecha; entidad; resultado y detalle permitido. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** administrador con permiso de auditoría con precondiciones válidas, **When** ejecuta «Consultar Auditoría» con rango de tiempo, **Then** el sistema produce eventos ordenados y confirma el resultado.
  2. **Given** una entrada que infringe la regla «solo lectura», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-038-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-038-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-038-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-038-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Manipulación o exposición de detalles personales.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-039 — Consultar Estadísticas Globales

- **Módulo:** Administración.
- **Objetivo:** Mostrar indicadores agregados del sistema sin revelar finanzas identificables.
- **Descripción detallada:** El sistema deberá implementar «Consultar Estadísticas Globales» como una capacidad verificable e independiente dentro de Administración. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Administrador autorizado.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Alta.
- **Dependencias:** RF-023, RNF-001, RNF-013.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Administración con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Consultar Estadísticas Globales». 3. El actor proporciona o solicita: rango temporal; agrupación; filtros globales. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: conteos y agregados anonimizados.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. mínimo de agregación configurable; nunca exponer movimientos nominales en el tablero global.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** rango temporal; agrupación; filtros globales. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** conteos y agregados anonimizados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** Agregados sobre población elegible; sin identificadores.
- **Criterios de aceptación:**
  1. **Given** administrador autorizado con precondiciones válidas, **When** ejecuta «Consultar Estadísticas Globales» con rango temporal, **Then** el sistema produce conteos y agregados anonimizados y confirma el resultado.
  2. **Given** una entrada que infringe la regla «mínimo de agregación configurable», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-039-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-039-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-039-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-039-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Reidentificación de usuarios en grupos pequeños.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-040 — Visualizar Requisitos del Sistema

- **Módulo:** Génesis.
- **Objetivo:** Presentar requisitos funcionales y no funcionales con identificación y relación trazable.
- **Descripción detallada:** El sistema deberá implementar «Visualizar Requisitos del Sistema» como una capacidad verificable e independiente dentro de Génesis. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Visitante; Usuario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Baja.
- **Dependencias:** docs/RequisitosFuncionales.md, docs/RequisitosNoFuncionales.md, RNF-010.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Génesis con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Visualizar Requisitos del Sistema». 3. El actor proporciona o solicita: selección de sección o búsqueda. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: contenido versionado y navegable; códigos de requisito.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. mostrar versión vigente; preservar códigos; adaptar a accesibilidad.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** selección de sección o búsqueda. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** contenido versionado y navegable; códigos de requisito. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** visitante; usuario con precondiciones válidas, **When** ejecuta «Visualizar Requisitos del Sistema» con selección de sección o búsqueda, **Then** el sistema produce contenido versionado y navegable y confirma el resultado.
  2. **Given** una entrada que infringe la regla «mostrar versión vigente», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-040-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-040-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-040-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-040-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Página desactualizada frente a documentación controlada.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-041 — Visualizar Modelado del Sistema

- **Módulo:** Génesis.
- **Objetivo:** Presentar casos de uso, clases, entidades y normalización del sistema.
- **Descripción detallada:** El sistema deberá implementar «Visualizar Modelado del Sistema» como una capacidad verificable e independiente dentro de Génesis. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Visitante; Usuario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Baja.
- **Dependencias:** RF-040, docs/CasosDeUso.md, docs/UML.md, docs/DER.md, RNF-010.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Génesis con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Visualizar Modelado del Sistema». 3. El actor proporciona o solicita: selección del artefacto UML/DER. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: diagramas legibles y descripción textual equivalente.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. diagramas consistentes con el esquema y requisitos aprobados.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** selección del artefacto UML/DER. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** diagramas legibles y descripción textual equivalente. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** visitante; usuario con precondiciones válidas, **When** ejecuta «Visualizar Modelado del Sistema» con selección del artefacto UML/DER, **Then** el sistema produce diagramas legibles y descripción textual equivalente y confirma el resultado.
  2. **Given** una entrada que infringe la regla «diagramas consistentes con el esquema y requisitos aprobados», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-041-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-041-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-041-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-041-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Diagramas no coinciden con la implementación.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

---

### RF-042 — Visualizar Arquitectura y Base de Datos

- **Módulo:** Génesis.
- **Objetivo:** Exponer la arquitectura lógica y diseño persistente para comprensión y revisión.
- **Descripción detallada:** El sistema deberá implementar «Visualizar Arquitectura y Base de Datos» como una capacidad verificable e independiente dentro de Génesis. La operación estará sujeta al contexto de identidad y permisos del actor, conservará los vínculos con los datos del dominio y expondrá resultados consistentes a las pantallas y servicios dependientes. La lógica de negocio residirá en el servicio de dominio; la interfaz solo recopilará y presentará datos, y la persistencia aplicará restricciones equivalentes en servidor/base de datos.
- **Actor principal:** Visitante; Usuario.
- **Actores secundarios:** Sistema FinanSmart; servicio de persistencia; servicio de autenticación/autorización; servicio de auditoría cuando aplique.
- **Prioridad:** Baja.
- **Dependencias:** RF-040, RF-041, database/schema.sql, RNF-010.
- **Precondiciones:** Existe una instancia disponible; el actor cumple el estado de autenticación indicado; los catálogos y políticas necesarios están vigentes; el servicio cuenta con datos de entrada estructuralmente válidos.
- **Flujo principal:**
1. El actor accede al módulo Génesis con el contexto indicado. 2. El sistema presenta los datos y controles propios de «Visualizar Arquitectura y Base de Datos». 3. El actor proporciona o solicita: selección arquitectura/esquema; versión. 4. El sistema verifica autorización, formato, reglas de negocio y dependencias antes de persistir o consultar. 5. El sistema ejecuta la operación en una única transacción lógica, registra el evento requerido y obtiene el resultado. 6. El sistema presenta: capas, módulos, entidades y restricciones documentadas.
- **Flujos alternativos:**
A1. Si el actor cancela antes de confirmar, el sistema descarta cambios no persistidos y conserva el estado anterior. A2. Si la consulta no encuentra datos, el sistema devuelve un resultado vacío con filtros y periodo visibles, sin tratarlo como error. A3. Si el resultado requiere paginación o supera el umbral de visualización, el sistema entrega páginas ordenadas y permite continuar sin duplicar registros.
- **Flujos de excepción:**
E1. Si falta un dato obligatorio o su formato no es válido, el sistema rechaza la operación, identifica el campo y no modifica datos. E2. Si el actor no está autenticado, no tiene rol/permisos o el recurso no le pertenece, el sistema deniega el acceso sin revelar datos protegidos. E3. Si existe conflicto de unicidad, concurrencia, integridad referencial o indisponibilidad, el sistema revierte la transacción, registra el error técnico sin secretos y muestra un mensaje accionable.
- **Postcondiciones:** En éxito, el estado persistido/consultado es consistente y el resultado queda asociado al actor y periodo correctos; las operaciones de escritura generan los eventos de auditoría definidos. En rechazo, no hay cambios parciales y se conserva el estado previo.
- **Reglas de negocio asociadas:**
  1. no mostrar secretos, credenciales ni datos reales; indicar estado aprobado/borrador.
  2. Los registros transaccionales se asocian al usuario autenticado; el identificador recibido desde el cliente no concede propiedad ni autorización.
  3. Los importes se almacenan con precisión decimal y se presentan en COP; no utilizar coma flotante binaria como representación persistente.
  4. Las reglas y restricciones se aplican en el servicio y, cuando correspondan, también en la base de datos para evitar escrituras inválidas por vías alternativas.
- **Datos de entrada:** selección arquitectura/esquema; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.
- **Datos de salida:** capas, módulos, entidades y restricciones documentadas. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios.
- **Restricciones:** Acceso mínimo necesario; entradas parametrizadas; consistencia transaccional; respetar retención de datos; tiempos y paginación sujetos a RNF-008; campos sensibles sujetos a RNF-001/RNF-002.
- **Fórmulas matemáticas:** —.
- **Criterios de aceptación:**
  1. **Given** visitante; usuario con precondiciones válidas, **When** ejecuta «Visualizar Arquitectura y Base de Datos» con selección arquitectura/esquema, **Then** el sistema produce capas, módulos, entidades y restricciones documentadas y confirma el resultado.
  2. **Given** una entrada que infringe la regla «no mostrar secretos, credenciales ni datos reales», **When** intenta completar la operación, **Then** el sistema la rechaza, identifica el motivo y mantiene intacto el estado persistido.
  3. **Given** un actor sin autorización o un recurso ajeno, **When** solicita esta capacidad, **Then** el sistema deniega el acceso y no divulga información protegida.
  4. **Given** una falla de persistencia, **When** la operación está en curso, **Then** no quedan escrituras parciales y se registra el incidente conforme a RNF-019/RNF-020.
- **Casos de prueba asociados:**
  1. **CP-042-01:** Camino exitoso con entradas mínimas válidas; verificar salida y persistencia/consulta esperada.
  2. **CP-042-02:** Campo obligatorio ausente, monto/fecha/criterio fuera de rango o formato inválido; verificar errores de validación y ausencia de cambios.
  3. **CP-042-03:** Actor no autenticado, rol insuficiente o recurso de otro usuario; verificar denegación y ausencia de filtración.
  4. **CP-042-04:** Reintento, conflicto de unicidad o falla de almacenamiento; verificar idempotencia/transacción y evento de error.
- **Riesgos asociados:** Exposición de información operativa sensible o diseño obsoleto.
- **Observaciones técnicas:** Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente.

## 5. Trazabilidad funcional resumida

| Área | Requisitos | Entidades / artefactos principales |
|---|---|---|
| Autenticación | RF-001–RF-003 | Usuario, Rol, sesión, auditoría |
| Movimientos | RF-004–RF-010 | Movimiento, Categoría |
| Presupuestos | RF-011–RF-016 | Presupuesto, Movimiento, Categoría |
| Metas | RF-017–RF-022 | Meta, aporte / transacción |
| Dashboard y reportes | RF-023–RF-030 | Movimiento, Reporte, agregados |
| Aprendizaje | RF-031–RF-033 | Consejo, Curso, Recomendación |
| Administración | RF-034–RF-039 | Usuario, Categoría, Curso, Consejo, Auditoría |
| Génesis | RF-040–RF-042 | Requisitos, UML, DER, arquitectura |

## 6. Decisiones que bloquean el cierre de línea base

Confirmar política de verificación de correo y recuperación de cuenta; moneda única frente a soporte multimoneda futuro; definición contable de aportes a metas; zona horaria y fechas futuras; retención y borrado; formatos de exportación; reglas y límites para recomendaciones; permisos administrativos; periodos y umbrales del reporte.

