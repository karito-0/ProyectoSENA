# Reglas de Negocio — FinanSmart

**Versión:** 1.3 · **Estado:** Borrador para validación · **Base:** RF-001–RF-042 y RNF-001–RNF-020 · **Moneda:** COP

## Propósito y convenciones

Catálogo de reglas trazables derivadas de requisitos existentes; no agrega requisitos ni casos de uso. Montos COP usan precisión decimal. Identidad, rol y propiedad se resuelven en servidor. Retención, verificación de correo, zona horaria y umbrales RNF aún no aprobados son decisiones pendientes.

## RN-001 — Registrar Usuario

## Módulo

Autenticación.

## Categoría

Seguridad.

## Descripción

Crear una identidad individual habilitada para usar las funciones personales de FinanSmart. correo normalizado único; contraseña de al menos 8 caracteres con política configurable; rol inicial Usuario; cuenta activa tras registro o pendiente de verificación si esta se habilita.

## Justificación

Evita Duplicación de identidad, abuso automatizado del formulario o almacenamiento de credenciales en claro. y protege Usuario; Rol; Sesión; Auditoria.

## Requisitos relacionados

- RF-001; RNF-001, RNF-002, RF-002.

## Condiciones

- correo normalizado único; contraseña de al menos 8 caracteres con política configurable; rol inicial Usuario; cuenta activa tras registro o pendiente de verificación si esta se habilita. Entrada relevante: nombre completo; correo electrónico; contraseña; confirmación; aceptación de términos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- correo normalizado único; contraseña de al menos 8 caracteres con política configurable; rol inicial Usuario; cuenta activa tras registro o pendiente de verificación si esta se habilita.

## Datos afectados

- Usuario; Rol; Sesión; Auditoria

## Impacto en interfaz

Informar resultado sin revelar secreto ni existencia de cuenta. Correo ana.perez@example.co único obtiene rol Usuario. Rechazo: Correo equivalente ya registrado o solicitud pública de rol Administrador.

## Impacto en lógica de negocio

Crear una identidad individual habilitada para usar las funciones personales de FinanSmart. correo normalizado único; contraseña de al menos 8 caracteres con política configurable; rol inicial Usuario; cuenta activa tras registro o pendiente de verificación si esta se habilita. Condición: correo normalizado único; contraseña de al menos 8 caracteres con política configurable; rol inicial Usuario; cuenta activa tras registro o pendiente de verificación si esta se habilita. Entrada relevante: nombre completo; correo electrónico; contraseña; confirmación; aceptación de términos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: nombre completo; correo electrónico; contraseña; confirmación; aceptación de términos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: identificador de usuario; perfil básico; mensaje de resultado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

usuarios.correo UNIQUE sobre forma canónica; password_hash no seleccionable; rol_id FK. Entidades afectadas: Usuario; Rol; Sesión; Auditoria.

## Ejemplo válido

Correo ana.perez@example.co único obtiene rol Usuario.

## Ejemplo inválido

Correo equivalente ya registrado o solicitud pública de rol Administrador.

## Riesgos mitigados

Duplicación de identidad, abuso automatizado del formulario o almacenamiento de credenciales en claro.

## Observaciones técnicas

Probar normalización de case/espacios antes de UNIQUE y el flujo de recuperación con correo canónico.

---

## RN-002 — Iniciar Sesión

## Módulo

Autenticación.

## Categoría

Seguridad.

## Descripción

Autenticar una cuenta y establecer contexto de sesión limitado al usuario. solo cuentas activas; límite de intentos configurable; mensajes no deben revelar si correo existe.

## Justificación

Evita Fuerza bruta, enumeración de usuarios, secuestro o fijación de sesión. y protege Usuario; Rol; Sesión; Auditoria.

## Requisitos relacionados

- RF-002; RF-001, RNF-001, RNF-002.

## Condiciones

- solo cuentas activas; límite de intentos configurable; mensajes no deben revelar si correo existe. Entrada relevante: correo; contraseña. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- solo cuentas activas; límite de intentos configurable; mensajes no deben revelar si correo existe.

## Datos afectados

- Usuario; Rol; Sesión; Auditoria

## Impacto en interfaz

Informar resultado sin revelar secreto ni existencia de cuenta. Cuenta activa obtiene sesión según política. Rechazo: Token revocado continúa habilitando API.

## Impacto en lógica de negocio

Autenticar una cuenta y establecer contexto de sesión limitado al usuario. solo cuentas activas; límite de intentos configurable; mensajes no deben revelar si correo existe. Condición: solo cuentas activas; límite de intentos configurable; mensajes no deben revelar si correo existe. Entrada relevante: correo; contraseña. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: correo; contraseña. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: sesión autenticada; nombre y rol; destino autorizado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

usuarios/roles/sesiones: unicidad, FK, estado y expiración explícitos. Entidades afectadas: Usuario; Rol; Sesión; Auditoria.

## Ejemplo válido

Cuenta activa obtiene sesión según política.

## Ejemplo inválido

Token revocado continúa habilitando API.

## Riesgos mitigados

Fuerza bruta, enumeración de usuarios, secuestro o fijación de sesión.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Usuario; Rol; Sesión; Auditoria.

---

## RN-003 — Cerrar Sesión

## Módulo

Autenticación.

## Categoría

Seguridad.

## Descripción

Finalizar la sesión actual y evitar que el contexto autenticado siga accesible. revocar sesión del lado servidor; limpiar datos de sesión del cliente.

## Justificación

Evita Token persistente o datos privados visibles después del cierre. y protege Usuario; Rol; Sesión; Auditoria.

## Requisitos relacionados

- RF-003; RF-002, RNF-001.

## Condiciones

- revocar sesión del lado servidor; limpiar datos de sesión del cliente. Entrada relevante: solicitud de cierre; token o cookie de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- revocar sesión del lado servidor; limpiar datos de sesión del cliente.

## Datos afectados

- Usuario; Rol; Sesión; Auditoria

## Impacto en interfaz

Informar resultado sin revelar secreto ni existencia de cuenta. Cuenta activa obtiene sesión según política. Rechazo: Token revocado continúa habilitando API.

## Impacto en lógica de negocio

Finalizar la sesión actual y evitar que el contexto autenticado siga accesible. revocar sesión del lado servidor; limpiar datos de sesión del cliente. Condición: revocar sesión del lado servidor; limpiar datos de sesión del cliente. Entrada relevante: solicitud de cierre; token o cookie de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: solicitud de cierre; token o cookie de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: confirmación; invalidación de sesión; navegación a acceso público. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

usuarios/roles/sesiones: unicidad, FK, estado y expiración explícitos. Entidades afectadas: Usuario; Rol; Sesión; Auditoria.

## Ejemplo válido

Cuenta activa obtiene sesión según política.

## Ejemplo inválido

Token revocado continúa habilitando API.

## Riesgos mitigados

Token persistente o datos privados visibles después del cierre.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Usuario; Rol; Sesión; Auditoria.

---

## RN-004 — Registrar Ingreso

## Módulo

Movimientos.

## Categoría

Validación.

## Descripción

Registrar una entrada de dinero atribuida al usuario y reflejarla en sus agregados. monto mayor que cero; categoría activa y de ingreso; propiedad del usuario; fecha permitida por política.

## Justificación

Evita Ingreso duplicado o asignación de categoría incompatible. y protege Usuario; Movimiento; Categoria; Auditoria.

## Requisitos relacionados

- RF-004; RF-002, RF-035, RNF-013, RNF-016.

## Condiciones

- monto mayor que cero; categoría activa y de ingreso; propiedad del usuario; fecha permitida por política. Entrada relevante: fecha; categoría de tipo ingreso; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- monto mayor que cero; categoría activa y de ingreso; propiedad del usuario; fecha permitida por política.

## Datos afectados

- Usuario; Movimiento; Categoria; Auditoria

## Impacto en interfaz

Exponer datos de movimiento pertinentes: fecha; categoría de tipo ingreso; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.. Movimiento propio COP con tipo/categoría/fecha válida. Rechazo: Monto cero o id ajeno se acepta.

## Impacto en lógica de negocio

Registrar una entrada de dinero atribuida al usuario y reflejarla en sus agregados. monto mayor que cero; categoría activa y de ingreso; propiedad del usuario; fecha permitida por política. Condición: monto mayor que cero; categoría activa y de ingreso; propiedad del usuario; fecha permitida por política. Entrada relevante: fecha; categoría de tipo ingreso; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: fecha; categoría de tipo ingreso; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: movimiento persistido; balance e informes recalculables. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

movimientos: FK usuario/categoría, monto DECIMAL>0, fecha DATE, índice usuario/fecha. Entidades afectadas: Usuario; Movimiento; Categoria; Auditoria.

## Ejemplo válido

Movimiento propio COP con tipo/categoría/fecha válida.

## Ejemplo inválido

Monto cero o id ajeno se acepta.

## Riesgos mitigados

Ingreso duplicado o asignación de categoría incompatible.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Usuario; Movimiento; Categoria; Auditoria.

---

## RN-005 — Registrar Gasto

## Módulo

Movimientos.

## Categoría

Validación.

## Descripción

Registrar una salida de dinero individual para el análisis financiero personal. monto > 0; categoría activa y de gasto; no permitir moneda distinta de COP en el MVP.

## Justificación

Evita Categoría incorrecta, fecha errada o gasto duplicado. y protege Usuario; Movimiento; Categoria; Auditoria.

## Requisitos relacionados

- RF-005; RF-002, RF-035, RF-014, RNF-013.

## Condiciones

- monto > 0; categoría activa y de gasto; no permitir moneda distinta de COP en el MVP. Entrada relevante: fecha; categoría de tipo gasto; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- monto > 0; categoría activa y de gasto; no permitir moneda distinta de COP en el MVP.

## Datos afectados

- Usuario; Movimiento; Categoria; Auditoria

## Impacto en interfaz

Exponer datos de movimiento pertinentes: fecha; categoría de tipo gasto; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.. Movimiento propio COP con tipo/categoría/fecha válida. Rechazo: Monto cero o id ajeno se acepta.

## Impacto en lógica de negocio

Registrar una salida de dinero individual para el análisis financiero personal. monto > 0; categoría activa y de gasto; no permitir moneda distinta de COP en el MVP. Condición: monto > 0; categoría activa y de gasto; no permitir moneda distinta de COP en el MVP. Entrada relevante: fecha; categoría de tipo gasto; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: fecha; categoría de tipo gasto; descripción; monto COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: movimiento persistido; consumo de presupuesto y totales recalculables. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

movimientos: FK usuario/categoría, monto DECIMAL>0, fecha DATE, índice usuario/fecha. Entidades afectadas: Usuario; Movimiento; Categoria; Auditoria.

## Ejemplo válido

Movimiento propio COP con tipo/categoría/fecha válida.

## Ejemplo inválido

Monto cero o id ajeno se acepta.

## Riesgos mitigados

Categoría incorrecta, fecha errada o gasto duplicado.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Usuario; Movimiento; Categoria; Auditoria.

---

## RN-006 — Editar Movimiento

## Módulo

Movimientos.

## Categoría

Validación.

## Descripción

Corregir datos de un movimiento propio preservando su identidad y rastro de auditoría. el movimiento debe pertenecer al usuario; validación completa; conservar creador e identificador.

## Justificación

Evita Edición concurrente sobrescribe cambios o altera datos ajenos. y protege Usuario; Movimiento; Categoria; Auditoria.

## Requisitos relacionados

- RF-006; RF-004 o RF-005, RF-038, RNF-013.

## Condiciones

- el movimiento debe pertenecer al usuario; validación completa; conservar creador e identificador. Entrada relevante: id del movimiento; campos editables; versión vigente. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- el movimiento debe pertenecer al usuario; validación completa; conservar creador e identificador.

## Datos afectados

- Usuario; Movimiento; Categoria; Auditoria

## Impacto en interfaz

Exponer datos de movimiento pertinentes: id del movimiento; campos editables; versión vigente. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.. Movimiento propio COP con tipo/categoría/fecha válida. Rechazo: Monto cero o id ajeno se acepta.

## Impacto en lógica de negocio

Corregir datos de un movimiento propio preservando su identidad y rastro de auditoría. el movimiento debe pertenecer al usuario; validación completa; conservar creador e identificador. Condición: el movimiento debe pertenecer al usuario; validación completa; conservar creador e identificador. Entrada relevante: id del movimiento; campos editables; versión vigente. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: id del movimiento; campos editables; versión vigente. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: movimiento actualizado; agregados invalidados/recalculados; auditoría. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

movimientos: FK usuario/categoría, monto DECIMAL>0, fecha DATE, índice usuario/fecha. Entidades afectadas: Usuario; Movimiento; Categoria; Auditoria.

## Ejemplo válido

Movimiento propio COP con tipo/categoría/fecha válida.

## Ejemplo inválido

Monto cero o id ajeno se acepta.

## Riesgos mitigados

Edición concurrente sobrescribe cambios o altera datos ajenos.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Usuario; Movimiento; Categoria; Auditoria.

---

## RN-007 — Eliminar Movimiento

## Módulo

Movimientos.

## Categoría

Validación.

## Descripción

Eliminar o anular un movimiento propio de manera controlada y recalcular resultados afectados. confirmación requerida; eliminación lógica preferida cuando exista auditoría o reporte histórico.

## Justificación

Evita Pérdida irreversible o inconsistencia con presupuesto y reportes. y protege Usuario; Movimiento; Categoria; Auditoria.

## Requisitos relacionados

- RF-007; RF-004, RF-005, RF-038, RNF-013.

## Condiciones

- confirmación requerida; eliminación lógica preferida cuando exista auditoría o reporte histórico. Entrada relevante: id; confirmación explícita; motivo opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- confirmación requerida; eliminación lógica preferida cuando exista auditoría o reporte histórico.

## Datos afectados

- Usuario; Movimiento; Categoria; Auditoria

## Impacto en interfaz

Exponer datos de movimiento pertinentes: id; confirmación explícita; motivo opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.. Movimiento propio COP con tipo/categoría/fecha válida. Rechazo: Monto cero o id ajeno se acepta.

## Impacto en lógica de negocio

Eliminar o anular un movimiento propio de manera controlada y recalcular resultados afectados. confirmación requerida; eliminación lógica preferida cuando exista auditoría o reporte histórico. Condición: confirmación requerida; eliminación lógica preferida cuando exista auditoría o reporte histórico. Entrada relevante: id; confirmación explícita; motivo opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: id; confirmación explícita; motivo opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: confirmación; estado eliminado/anulado; auditoría; reportes recalculados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

movimientos: FK usuario/categoría, monto DECIMAL>0, fecha DATE, índice usuario/fecha. Entidades afectadas: Usuario; Movimiento; Categoria; Auditoria.

## Ejemplo válido

Movimiento propio COP con tipo/categoría/fecha válida.

## Ejemplo inválido

Monto cero o id ajeno se acepta.

## Riesgos mitigados

Pérdida irreversible o inconsistencia con presupuesto y reportes.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Usuario; Movimiento; Categoria; Auditoria.

---

## RN-008 — Consultar Historial de Movimientos

## Módulo

Movimientos.

## Categoría

Validación.

## Descripción

Presentar el historial propio de forma paginada y ordenada para revisión. aislamiento por usuario; orden por fecha descendente y desempate por id; paginación acotada.

## Justificación

Evita Exposición entre usuarios o consulta demasiado costosa. y protege Usuario; Movimiento; Categoria; Auditoria.

## Requisitos relacionados

- RF-008; RF-004, RF-005, RNF-001, RNF-008.

## Condiciones

- aislamiento por usuario; orden por fecha descendente y desempate por id; paginación acotada. Entrada relevante: usuario de sesión; rango de fechas opcional; página y tamaño. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- aislamiento por usuario; orden por fecha descendente y desempate por id; paginación acotada.

## Datos afectados

- Usuario; Movimiento; Categoria; Auditoria

## Impacto en interfaz

Exponer datos de movimiento pertinentes: usuario de sesión; rango de fechas opcional; página y tamaño. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.. Movimiento propio COP con tipo/categoría/fecha válida. Rechazo: Monto cero o id ajeno se acepta.

## Impacto en lógica de negocio

Presentar el historial propio de forma paginada y ordenada para revisión. aislamiento por usuario; orden por fecha descendente y desempate por id; paginación acotada. Condición: aislamiento por usuario; orden por fecha descendente y desempate por id; paginación acotada. Entrada relevante: usuario de sesión; rango de fechas opcional; página y tamaño. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: usuario de sesión; rango de fechas opcional; página y tamaño. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: lista de movimientos; totales de página; estado sin resultados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

movimientos: FK usuario/categoría, monto DECIMAL>0, fecha DATE, índice usuario/fecha. Entidades afectadas: Usuario; Movimiento; Categoria; Auditoria.

## Ejemplo válido

Movimiento propio COP con tipo/categoría/fecha válida.

## Ejemplo inválido

Monto cero o id ajeno se acepta.

## Riesgos mitigados

Exposición entre usuarios o consulta demasiado costosa.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Usuario; Movimiento; Categoria; Auditoria.

---

## RN-009 — Buscar Movimientos

## Módulo

Movimientos.

## Categoría

Validación.

## Descripción

Localizar movimientos propios mediante texto libre en campos permitidos. búsqueda sin distinguir mayúsculas; escapar comodines; ámbito restringido al usuario.

## Justificación

Evita Búsqueda amplia filtra información no autorizada o degrada respuesta. y protege Usuario; Movimiento; Categoria; Auditoria.

## Requisitos relacionados

- RF-009; RF-008, RNF-001, RNF-008.

## Condiciones

- búsqueda sin distinguir mayúsculas; escapar comodines; ámbito restringido al usuario. Entrada relevante: cadena de búsqueda; parámetros de paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- búsqueda sin distinguir mayúsculas; escapar comodines; ámbito restringido al usuario.

## Datos afectados

- Usuario; Movimiento; Categoria; Auditoria

## Impacto en interfaz

Exponer datos de movimiento pertinentes: cadena de búsqueda; parámetros de paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.. Movimiento propio COP con tipo/categoría/fecha válida. Rechazo: Monto cero o id ajeno se acepta.

## Impacto en lógica de negocio

Localizar movimientos propios mediante texto libre en campos permitidos. búsqueda sin distinguir mayúsculas; escapar comodines; ámbito restringido al usuario. Condición: búsqueda sin distinguir mayúsculas; escapar comodines; ámbito restringido al usuario. Entrada relevante: cadena de búsqueda; parámetros de paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: cadena de búsqueda; parámetros de paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: coincidencias por descripción/categoría; cantidad y paginación. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

movimientos: FK usuario/categoría, monto DECIMAL>0, fecha DATE, índice usuario/fecha. Entidades afectadas: Usuario; Movimiento; Categoria; Auditoria.

## Ejemplo válido

Movimiento propio COP con tipo/categoría/fecha válida.

## Ejemplo inválido

Monto cero o id ajeno se acepta.

## Riesgos mitigados

Búsqueda amplia filtra información no autorizada o degrada respuesta.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Usuario; Movimiento; Categoria; Auditoria.

---

## RN-010 — Filtrar Movimientos

## Módulo

Movimientos.

## Categoría

Validación.

## Descripción

Reducir el historial por criterios financieros combinables. fecha inicial ≤ final; mínimo ≤ máximo; cada filtro opcional se combina con AND.

## Justificación

Evita Criterios ambiguos o intervalos inválidos omiten registros. y protege Usuario; Movimiento; Categoria; Auditoria.

## Requisitos relacionados

- RF-010; RF-008, RF-035, RNF-008.

## Condiciones

- fecha inicial ≤ final; mínimo ≤ máximo; cada filtro opcional se combina con AND. Entrada relevante: fecha inicial/final; tipo; categoría; monto mínimo/máximo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- fecha inicial ≤ final; mínimo ≤ máximo; cada filtro opcional se combina con AND.

## Datos afectados

- Usuario; Movimiento; Categoria; Auditoria

## Impacto en interfaz

Exponer datos de movimiento pertinentes: fecha inicial/final; tipo; categoría; monto mínimo/máximo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.. Movimiento propio COP con tipo/categoría/fecha válida. Rechazo: Monto cero o id ajeno se acepta.

## Impacto en lógica de negocio

Reducir el historial por criterios financieros combinables. fecha inicial ≤ final; mínimo ≤ máximo; cada filtro opcional se combina con AND. Condición: fecha inicial ≤ final; mínimo ≤ máximo; cada filtro opcional se combina con AND. Entrada relevante: fecha inicial/final; tipo; categoría; monto mínimo/máximo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: fecha inicial/final; tipo; categoría; monto mínimo/máximo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: lista filtrada; criterios activos; conteo. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

movimientos: FK usuario/categoría, monto DECIMAL>0, fecha DATE, índice usuario/fecha. Entidades afectadas: Usuario; Movimiento; Categoria; Auditoria.

## Ejemplo válido

Movimiento propio COP con tipo/categoría/fecha válida.

## Ejemplo inválido

Monto cero o id ajeno se acepta.

## Riesgos mitigados

Criterios ambiguos o intervalos inválidos omiten registros.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Usuario; Movimiento; Categoria; Auditoria.

---

## RN-011 — Crear Presupuesto

## Módulo

Presupuestos.

## Categoría

Validación.

## Descripción

Definir un límite mensual de gasto para una categoría personal. límite > 0; categoría de gasto activa; unicidad por usuario/categoría/periodo.

## Justificación

Evita Presupuestos duplicados o periodo mal formado. y protege Presupuesto; Movimiento; Categoria.

## Requisitos relacionados

- RF-011; RF-002, RF-035, RNF-013.

## Condiciones

- límite > 0; categoría de gasto activa; unicidad por usuario/categoría/periodo. Entrada relevante: categoría; periodo YYYY-MM; monto límite COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- límite > 0; categoría de gasto activa; unicidad por usuario/categoría/periodo.

## Datos afectados

- Presupuesto; Movimiento; Categoria

## Impacto en interfaz

Mostrar gasto, límite, periodo, porcentaje y estado textual. Consumo usa gastos vigentes del mismo mes/categoría/usuario. Límite: Gasto de otro mes modifica el porcentaje.

## Impacto en lógica de negocio

Definir un límite mensual de gasto para una categoría personal. límite > 0; categoría de gasto activa; unicidad por usuario/categoría/periodo. Condición: límite > 0; categoría de gasto activa; unicidad por usuario/categoría/periodo. Entrada relevante: categoría; periodo YYYY-MM; monto límite COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: categoría; periodo YYYY-MM; monto límite COP. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: presupuesto creado; estado de consumo inicial. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

presupuestos: UNIQUE(usuario,categoría,periodo), monto DECIMAL>0 y FK categoría. Entidades afectadas: Presupuesto; Movimiento; Categoria.

## Ejemplo válido

Consumo usa gastos vigentes del mismo mes/categoría/usuario.

## Ejemplo inválido

Gasto de otro mes modifica el porcentaje.

## Riesgos mitigados

Presupuestos duplicados o periodo mal formado.

## Observaciones técnicas

Probar fronteras 79,99%, 80%, 99,99% y 100%; recalcular tras mutación de gasto.

---

## RN-012 — Editar Presupuesto

## Módulo

Presupuestos.

## Categoría

Validación.

## Descripción

Modificar límite, categoría o periodo de un presupuesto propio conforme a reglas de unicidad. propiedad verificada; límite > 0; validar colisión con otro presupuesto.

## Justificación

Evita Cambio de categoría reasigna incorrectamente gastos. y protege Presupuesto; Movimiento; Categoria.

## Requisitos relacionados

- RF-012; RF-011, RF-014, RF-015.

## Condiciones

- propiedad verificada; límite > 0; validar colisión con otro presupuesto. Entrada relevante: id; nuevos campos; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- propiedad verificada; límite > 0; validar colisión con otro presupuesto.

## Datos afectados

- Presupuesto; Movimiento; Categoria

## Impacto en interfaz

Mostrar gasto, límite, periodo, porcentaje y estado textual. Consumo usa gastos vigentes del mismo mes/categoría/usuario. Límite: Gasto de otro mes modifica el porcentaje.

## Impacto en lógica de negocio

Modificar límite, categoría o periodo de un presupuesto propio conforme a reglas de unicidad. propiedad verificada; límite > 0; validar colisión con otro presupuesto. Condición: propiedad verificada; límite > 0; validar colisión con otro presupuesto. Entrada relevante: id; nuevos campos; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: id; nuevos campos; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: presupuesto actualizado; consumo y estado recalculados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

presupuestos: UNIQUE(usuario,categoría,periodo), monto DECIMAL>0 y FK categoría. Entidades afectadas: Presupuesto; Movimiento; Categoria.

## Ejemplo válido

Consumo usa gastos vigentes del mismo mes/categoría/usuario.

## Ejemplo inválido

Gasto de otro mes modifica el porcentaje.

## Riesgos mitigados

Cambio de categoría reasigna incorrectamente gastos.

## Observaciones técnicas

Probar fronteras 79,99%, 80%, 99,99% y 100%; recalcular tras mutación de gasto.

---

## RN-013 — Eliminar Presupuesto

## Módulo

Presupuestos.

## Categoría

Integridad.

## Descripción

Retirar un presupuesto propio sin borrar los movimientos asociados. confirmación; la eliminación no afecta transacciones financieras.

## Justificación

Evita Borrado en cascada elimina gastos por error. y protege Presupuesto; Movimiento; Categoria.

## Requisitos relacionados

- RF-013; RF-011, RNF-013.

## Condiciones

- confirmación; la eliminación no afecta transacciones financieras. Entrada relevante: id del presupuesto; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- confirmación; la eliminación no afecta transacciones financieras.

## Datos afectados

- Presupuesto; Movimiento; Categoria

## Impacto en interfaz

Mostrar gasto, límite, periodo, porcentaje y estado textual. Consumo usa gastos vigentes del mismo mes/categoría/usuario. Límite: Gasto de otro mes modifica el porcentaje.

## Impacto en lógica de negocio

Retirar un presupuesto propio sin borrar los movimientos asociados. confirmación; la eliminación no afecta transacciones financieras. Condición: confirmación; la eliminación no afecta transacciones financieras. Entrada relevante: id del presupuesto; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: id del presupuesto; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: presupuesto eliminado/inactivo; movimientos intactos. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

presupuestos: UNIQUE(usuario,categoría,periodo), monto DECIMAL>0 y FK categoría. Entidades afectadas: Presupuesto; Movimiento; Categoria.

## Ejemplo válido

Consumo usa gastos vigentes del mismo mes/categoría/usuario.

## Ejemplo inválido

Gasto de otro mes modifica el porcentaje.

## Riesgos mitigados

Borrado en cascada elimina gastos por error.

## Observaciones técnicas

Probar fronteras 79,99%, 80%, 99,99% y 100%; recalcular tras mutación de gasto.

---

## RN-014 — Calcular Consumo de Presupuesto

## Módulo

Presupuestos.

## Categoría

Cálculo.

## Descripción

Obtener el valor acumulado de gastos válidos para cada presupuesto. incluir únicamente gastos no anulados de la categoría/periodo y usuario coincidentes.

## Justificación

Evita Duplicación de suma, moneda no homogénea o límite cero. y protege Presupuesto; Movimiento; Categoria.

## Requisitos relacionados

- RF-014; RF-005, RF-011, RNF-013.

## Condiciones

- incluir únicamente gastos no anulados de la categoría/periodo y usuario coincidentes. Entrada relevante: presupuesto; gastos del usuario en categoría y periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- incluir únicamente gastos no anulados de la categoría/periodo y usuario coincidentes.

## Datos afectados

- Presupuesto; Movimiento; Categoria

## Impacto en interfaz

Mostrar gasto, límite, periodo, porcentaje y estado textual. Consumo usa gastos vigentes del mismo mes/categoría/usuario. Límite: Gasto de otro mes modifica el porcentaje.

## Impacto en lógica de negocio

Obtener el valor acumulado de gastos válidos para cada presupuesto. incluir únicamente gastos no anulados de la categoría/periodo y usuario coincidentes. Condición: incluir únicamente gastos no anulados de la categoría/periodo y usuario coincidentes. Entrada relevante: presupuesto; gastos del usuario en categoría y periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: presupuesto; gastos del usuario en categoría y periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: gastado COP; porcentaje de consumo. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. Consumo (%)=(Σ gastos coincidentes/límite COP)×100.

## Impacto en base de datos

presupuestos: UNIQUE(usuario,categoría,periodo), monto DECIMAL>0 y FK categoría. Entidades afectadas: Presupuesto; Movimiento; Categoria.

## Ejemplo válido

Consumo usa gastos vigentes del mismo mes/categoría/usuario.

## Ejemplo inválido

Gasto de otro mes modifica el porcentaje.

## Riesgos mitigados

Duplicación de suma, moneda no homogénea o límite cero.

## Observaciones técnicas

Probar fronteras 79,99%, 80%, 99,99% y 100%; recalcular tras mutación de gasto.

---

## RN-015 — Generar Estado de Presupuesto

## Módulo

Presupuestos.

## Categoría

Cálculo.

## Descripción

Clasificar automáticamente un presupuesto a partir de su porcentaje de consumo. OK si <80%; ALERTA si ≥80% y <100%; EXCEDIDO si ≥100%; comparar con precisión decimal.

## Justificación

Evita Error en límites exactos causa alertas tardías. y protege Presupuesto; Movimiento; Categoria.

## Requisitos relacionados

- RF-015; RF-014.

## Condiciones

- OK si <80%; ALERTA si ≥80% y <100%; EXCEDIDO si ≥100%; comparar con precisión decimal. Entrada relevante: porcentaje calculado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- OK si <80%; ALERTA si ≥80% y <100%; EXCEDIDO si ≥100%; comparar con precisión decimal.

## Datos afectados

- Presupuesto; Movimiento; Categoria

## Impacto en interfaz

Mostrar gasto, límite, periodo, porcentaje y estado textual. 79,99% OK; 80% ALERTA; 100% EXCEDIDO. Límite: 79,995% redondeado antes de clasificación se marca OK.

## Impacto en lógica de negocio

Clasificar automáticamente un presupuesto a partir de su porcentaje de consumo. OK si <80%; ALERTA si ≥80% y <100%; EXCEDIDO si ≥100%; comparar con precisión decimal. Condición: OK si <80%; ALERTA si ≥80% y <100%; EXCEDIDO si ≥100%; comparar con precisión decimal. Entrada relevante: porcentaje calculado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: porcentaje calculado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: estado OK, ALERTA o EXCEDIDO. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. OK<80%; ALERTA≥80% y <100%; EXCEDIDO≥100%.

## Impacto en base de datos

Estado derivado de porcentaje DECIMAL; comparar límites 80 y 100 sin redondeo. Entidades afectadas: Presupuesto; Movimiento; Categoria.

## Ejemplo válido

79,99% OK; 80% ALERTA; 100% EXCEDIDO.

## Ejemplo inválido

79,995% redondeado antes de clasificación se marca OK.

## Riesgos mitigados

Error en límites exactos causa alertas tardías.

## Observaciones técnicas

Probar fronteras 79,99%, 80%, 99,99% y 100%; recalcular tras mutación de gasto.

---

## RN-016 — Visualizar Estado de Presupuesto

## Módulo

Presupuestos.

## Categoría

Cálculo.

## Descripción

Mostrar límites, consumo y estado de cada presupuesto al propietario. mostrar COP; indicar periodo; estado no depender solo del color.

## Justificación

Evita Indicador solo cromático o valor desactualizado. y protege Presupuesto; Movimiento; Categoria.

## Requisitos relacionados

- RF-016; RF-014, RF-015, RNF-009, RNF-010.

## Condiciones

- mostrar COP; indicar periodo; estado no depender solo del color. Entrada relevante: periodo; presupuestos propios. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- mostrar COP; indicar periodo; estado no depender solo del color.

## Datos afectados

- Presupuesto; Movimiento; Categoria

## Impacto en interfaz

Mostrar gasto, límite, periodo, porcentaje y estado textual. Consumo usa gastos vigentes del mismo mes/categoría/usuario. Límite: Gasto de otro mes modifica el porcentaje.

## Impacto en lógica de negocio

Mostrar límites, consumo y estado de cada presupuesto al propietario. mostrar COP; indicar periodo; estado no depender solo del color. Condición: mostrar COP; indicar periodo; estado no depender solo del color. Entrada relevante: periodo; presupuestos propios. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: periodo; presupuestos propios. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: monto límite; gastado; porcentaje; etiqueta y señal visual accesible. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

presupuestos: UNIQUE(usuario,categoría,periodo), monto DECIMAL>0 y FK categoría. Entidades afectadas: Presupuesto; Movimiento; Categoria.

## Ejemplo válido

Consumo usa gastos vigentes del mismo mes/categoría/usuario.

## Ejemplo inválido

Gasto de otro mes modifica el porcentaje.

## Riesgos mitigados

Indicador solo cromático o valor desactualizado.

## Observaciones técnicas

Probar fronteras 79,99%, 80%, 99,99% y 100%; recalcular tras mutación de gasto.

---

## RN-017 — Crear Meta de Ahorro

## Módulo

Metas.

## Categoría

Integridad.

## Descripción

Registrar un objetivo monetario de ahorro del usuario. objetivo > 0; fecha límite no anterior a creación, salvo política que permita metas vencidas.

## Justificación

Evita Objetivo inválido o metas duplicadas confunden seguimiento. y protege Meta; Aporte; Usuario.

## Requisitos relacionados

- RF-017; RF-002, RNF-013.

## Condiciones

- objetivo > 0; fecha límite no anterior a creación, salvo política que permita metas vencidas. Entrada relevante: nombre; monto objetivo COP; fecha límite opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- objetivo > 0; fecha límite no anterior a creación, salvo política que permita metas vencidas.

## Datos afectados

- Meta; Aporte; Usuario

## Impacto en interfaz

Mostrar ahorro acumulado, avance y saldo. Aporte propio positivo aumenta saldo una vez. Límite: Objetivo cero o reintento duplica avance.

## Impacto en lógica de negocio

Registrar un objetivo monetario de ahorro del usuario. objetivo > 0; fecha límite no anterior a creación, salvo política que permita metas vencidas. Condición: objetivo > 0; fecha límite no anterior a creación, salvo política que permita metas vencidas. Entrada relevante: nombre; monto objetivo COP; fecha límite opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: nombre; monto objetivo COP; fecha límite opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: meta creada; progreso inicial cero. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

metas/aportes: FK a usuario/meta; objetivo DECIMAL>0; evitar cascada hacia movimientos. Entidades afectadas: Meta; Aporte; Usuario.

## Ejemplo válido

Aporte propio positivo aumenta saldo una vez.

## Ejemplo inválido

Objetivo cero o reintento duplica avance.

## Riesgos mitigados

Objetivo inválido o metas duplicadas confunden seguimiento.

## Observaciones técnicas

Probar objetivo cero, ahorro igual/superior, vencimiento y meses restantes cero; no borrar aportes.

---

## RN-018 — Editar Meta

## Módulo

Metas.

## Categoría

Integridad.

## Descripción

Modificar datos de una meta propia sin perder aportes previamente registrados. objetivo > 0 y no menor que ahorro existente sin confirmación/regla explícita.

## Justificación

Evita Reducir objetivo bajo monto ahorrado genera porcentaje superior a 100. y protege Meta; Aporte; Usuario.

## Requisitos relacionados

- RF-018; RF-017, RF-021.

## Condiciones

- objetivo > 0 y no menor que ahorro existente sin confirmación/regla explícita. Entrada relevante: id; nombre; objetivo; fecha límite. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- objetivo > 0 y no menor que ahorro existente sin confirmación/regla explícita.

## Datos afectados

- Meta; Aporte; Usuario

## Impacto en interfaz

Mostrar ahorro acumulado, avance y saldo. Aporte propio positivo aumenta saldo una vez. Límite: Objetivo cero o reintento duplica avance.

## Impacto en lógica de negocio

Modificar datos de una meta propia sin perder aportes previamente registrados. objetivo > 0 y no menor que ahorro existente sin confirmación/regla explícita. Condición: objetivo > 0 y no menor que ahorro existente sin confirmación/regla explícita. Entrada relevante: id; nombre; objetivo; fecha límite. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: id; nombre; objetivo; fecha límite. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: meta actualizada; porcentaje recalculado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

metas/aportes: FK a usuario/meta; objetivo DECIMAL>0; evitar cascada hacia movimientos. Entidades afectadas: Meta; Aporte; Usuario.

## Ejemplo válido

Aporte propio positivo aumenta saldo una vez.

## Ejemplo inválido

Objetivo cero o reintento duplica avance.

## Riesgos mitigados

Reducir objetivo bajo monto ahorrado genera porcentaje superior a 100.

## Observaciones técnicas

Probar objetivo cero, ahorro igual/superior, vencimiento y meses restantes cero; no borrar aportes.

---

## RN-019 — Eliminar Meta

## Módulo

Metas.

## Categoría

Integridad.

## Descripción

Retirar una meta propia preservando movimientos y registro contable independientes. eliminar meta no borra ingresos/gastos; preservar auditoría.

## Justificación

Evita Pérdida de historial de aportes. y protege Meta; Aporte; Usuario.

## Requisitos relacionados

- RF-019; RF-017, RF-038, RNF-013.

## Condiciones

- eliminar meta no borra ingresos/gastos; preservar auditoría. Entrada relevante: id; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- eliminar meta no borra ingresos/gastos; preservar auditoría.

## Datos afectados

- Meta; Aporte; Usuario

## Impacto en interfaz

Mostrar ahorro acumulado, avance y saldo. Aporte propio positivo aumenta saldo una vez. Límite: Objetivo cero o reintento duplica avance.

## Impacto en lógica de negocio

Retirar una meta propia preservando movimientos y registro contable independientes. eliminar meta no borra ingresos/gastos; preservar auditoría. Condición: eliminar meta no borra ingresos/gastos; preservar auditoría. Entrada relevante: id; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: id; confirmación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: meta eliminada/inactiva; confirmación. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

metas/aportes: FK a usuario/meta; objetivo DECIMAL>0; evitar cascada hacia movimientos. Entidades afectadas: Meta; Aporte; Usuario.

## Ejemplo válido

Aporte propio positivo aumenta saldo una vez.

## Ejemplo inválido

Objetivo cero o reintento duplica avance.

## Riesgos mitigados

Pérdida de historial de aportes.

## Observaciones técnicas

Probar objetivo cero, ahorro igual/superior, vencimiento y meses restantes cero; no borrar aportes.

---

## RN-020 — Registrar Aporte

## Módulo

Metas.

## Categoría

Validación.

## Descripción

Incrementar el ahorro acumulado de una meta mediante un aporte validado. monto > 0; meta propia activa; política define si se admiten aportes sobre objetivo.

## Justificación

Evita Aporte repetido por reintento de solicitud. y protege Meta; Aporte; Usuario.

## Requisitos relacionados

- RF-020; RF-017, RF-021, RNF-013.

## Condiciones

- monto > 0; meta propia activa; política define si se admiten aportes sobre objetivo. Entrada relevante: meta; monto positivo COP; fecha; referencia opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- monto > 0; meta propia activa; política define si se admiten aportes sobre objetivo.

## Datos afectados

- Meta; Aporte; Usuario

## Impacto en interfaz

Mostrar ahorro acumulado, avance y saldo. Aporte propio positivo aumenta saldo una vez. Límite: Objetivo cero o reintento duplica avance.

## Impacto en lógica de negocio

Incrementar el ahorro acumulado de una meta mediante un aporte validado. monto > 0; meta propia activa; política define si se admiten aportes sobre objetivo. Condición: monto > 0; meta propia activa; política define si se admiten aportes sobre objetivo. Entrada relevante: meta; monto positivo COP; fecha; referencia opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: meta; monto positivo COP; fecha; referencia opcional. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: aporte persistido; nuevo ahorrado; avance recalculado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Aporte con FK a meta/usuario, DECIMAL positivo e idempotencia. Entidades afectadas: Meta; Aporte; Usuario.

## Ejemplo válido

Aporte propio positivo aumenta saldo una vez.

## Ejemplo inválido

Objetivo cero o reintento duplica avance.

## Riesgos mitigados

Aporte repetido por reintento de solicitud.

## Observaciones técnicas

Probar objetivo cero, ahorro igual/superior, vencimiento y meses restantes cero; no borrar aportes.

---

## RN-021 — Calcular Avance de Meta

## Módulo

Metas.

## Categoría

Cálculo.

## Descripción

Calcular el porcentaje del objetivo alcanzado en una fecha de corte. objetivo positivo; exponer porcentaje real y limitar solo la barra visual a 100%.

## Justificación

Evita División por cero o truncamiento oculta excedente. y protege Meta; Aporte; Usuario.

## Requisitos relacionados

- RF-021; RF-020.

## Condiciones

- objetivo positivo; exponer porcentaje real y limitar solo la barra visual a 100%. Entrada relevante: objetivo; suma de aportes válidos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- objetivo positivo; exponer porcentaje real y limitar solo la barra visual a 100%.

## Datos afectados

- Meta; Aporte; Usuario

## Impacto en interfaz

Mostrar ahorro acumulado, avance y saldo. 750.000/1.000.000 equivale a 75%. Límite: Avance real 120% se trunca a 100%.

## Impacto en lógica de negocio

Calcular el porcentaje del objetivo alcanzado en una fecha de corte. objetivo positivo; exponer porcentaje real y limitar solo la barra visual a 100%. Condición: objetivo positivo; exponer porcentaje real y limitar solo la barra visual a 100%. Entrada relevante: objetivo; suma de aportes válidos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: objetivo; suma de aportes válidos. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: monto ahorrado; porcentaje de avance. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. Avance (%)=(ahorrado/objetivo)×100.

## Impacto en base de datos

metas/aportes: FK a usuario/meta; objetivo DECIMAL>0; evitar cascada hacia movimientos. Entidades afectadas: Meta; Aporte; Usuario.

## Ejemplo válido

750.000/1.000.000 equivale a 75%.

## Ejemplo inválido

Avance real 120% se trunca a 100%.

## Riesgos mitigados

División por cero o truncamiento oculta excedente.

## Observaciones técnicas

Probar objetivo cero, ahorro igual/superior, vencimiento y meses restantes cero; no borrar aportes.

---

## RN-022 — Calcular Aporte Mensual

## Módulo

Metas.

## Categoría

Cálculo.

## Descripción

Estimar un aporte mensual uniforme para alcanzar una meta en el tiempo restante. si fecha vencida mostrar meta vencida; si meses=0 sugerir saldo restante como aporte inmediato.

## Justificación

Evita Recomendación no contempla ingresos variables ni rendimientos. y protege Meta; Aporte; Usuario.

## Requisitos relacionados

- RF-022; RF-017, RF-021.

## Condiciones

- si fecha vencida mostrar meta vencida; si meses=0 sugerir saldo restante como aporte inmediato. Entrada relevante: objetivo; ahorrado; fecha límite; fecha de cálculo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- si fecha vencida mostrar meta vencida; si meses=0 sugerir saldo restante como aporte inmediato.

## Datos afectados

- Meta; Aporte; Usuario

## Impacto en interfaz

Mostrar ahorro acumulado, avance y saldo. Saldo 600.000 en seis meses sugiere 100.000 COP/mes. Límite: Cero meses produce división inválida.

## Impacto en lógica de negocio

Estimar un aporte mensual uniforme para alcanzar una meta en el tiempo restante. si fecha vencida mostrar meta vencida; si meses=0 sugerir saldo restante como aporte inmediato. Condición: si fecha vencida mostrar meta vencida; si meses=0 sugerir saldo restante como aporte inmediato. Entrada relevante: objetivo; ahorrado; fecha límite; fecha de cálculo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: objetivo; ahorrado; fecha límite; fecha de cálculo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: COP mensual sugerido; meses restantes. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. Aporte mensual=max(0,objetivo−ahorrado)/meses restantes; cero meses no divide.

## Impacto en base de datos

metas/aportes: FK a usuario/meta; objetivo DECIMAL>0; evitar cascada hacia movimientos. Entidades afectadas: Meta; Aporte; Usuario.

## Ejemplo válido

Saldo 600.000 en seis meses sugiere 100.000 COP/mes.

## Ejemplo inválido

Cero meses produce división inválida.

## Riesgos mitigados

Recomendación no contempla ingresos variables ni rendimientos.

## Observaciones técnicas

Probar objetivo cero, ahorro igual/superior, vencimiento y meses restantes cero; no borrar aportes.

---

## RN-023 — Consultar Balance General

## Módulo

Reportes.

## Categoría

Cálculo.

## Descripción

Mostrar posición neta calculada para un periodo seleccionado. solo movimientos vigentes del usuario; fechas inclusivas y zona horaria definida.

## Justificación

Evita Presentar balance parcial como disponible sin aclaración. y protege Movimiento; Reporte; Categoria; Archivo.

## Requisitos relacionados

- RF-023; RF-004, RF-005, RF-024, RF-025, RNF-013.

## Condiciones

- solo movimientos vigentes del usuario; fechas inclusivas y zona horaria definida. Entrada relevante: periodo/rango; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- solo movimientos vigentes del usuario; fechas inclusivas y zona horaria definida.

## Datos afectados

- Movimiento; Reporte; Categoria; Archivo

## Impacto en interfaz

Rotular rango, filtros y COP en la salida. Ingresos 2M−gastos 1,25M=750.000 COP. Límite: Se resta gasto de otro periodo.

## Impacto en lógica de negocio

Mostrar posición neta calculada para un periodo seleccionado. solo movimientos vigentes del usuario; fechas inclusivas y zona horaria definida. Condición: solo movimientos vigentes del usuario; fechas inclusivas y zona horaria definida. Entrada relevante: periodo/rango; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: periodo/rango; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: ingresos, gastos y balance COP. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. Balance=Σingresos−Σgastos del mismo owner/periodo.

## Impacto en base de datos

reportes: owner/rango; consulta de fuente vigente; archivo temporal. Entidades afectadas: Movimiento; Reporte; Categoria; Archivo.

## Ejemplo válido

Ingresos 2M−gastos 1,25M=750.000 COP.

## Ejemplo inválido

Se resta gasto de otro periodo.

## Riesgos mitigados

Presentar balance parcial como disponible sin aclaración.

## Observaciones técnicas

Conciliar salida con filas fuente del owner/corte; probar exportación hostil.

---

## RN-024 — Consultar Ingresos Totales

## Módulo

Reportes.

## Categoría

Cálculo.

## Descripción

Consolidar ingresos propios durante un rango. solo tipo ingreso y registros vigentes; evitar duplicación.

## Justificación

Evita Rangos de fechas inconsistentes entre pantallas. y protege Movimiento; Reporte; Categoria; Archivo.

## Requisitos relacionados

- RF-024; RF-004, RF-023.

## Condiciones

- solo tipo ingreso y registros vigentes; evitar duplicación. Entrada relevante: rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- solo tipo ingreso y registros vigentes; evitar duplicación.

## Datos afectados

- Movimiento; Reporte; Categoria; Archivo

## Impacto en interfaz

Rotular rango, filtros y COP en la salida. Agregado propio usa periodo común y COP. Límite: Reporte mezcla usuario o mes.

## Impacto en lógica de negocio

Consolidar ingresos propios durante un rango. solo tipo ingreso y registros vigentes; evitar duplicación. Condición: solo tipo ingreso y registros vigentes; evitar duplicación. Entrada relevante: rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: total ingresos COP y periodo consultado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

reportes: owner/rango; consulta de fuente vigente; archivo temporal. Entidades afectadas: Movimiento; Reporte; Categoria; Archivo.

## Ejemplo válido

Agregado propio usa periodo común y COP.

## Ejemplo inválido

Reporte mezcla usuario o mes.

## Riesgos mitigados

Rangos de fechas inconsistentes entre pantallas.

## Observaciones técnicas

Conciliar salida con filas fuente del owner/corte; probar exportación hostil.

---

## RN-025 — Consultar Gastos Totales

## Módulo

Reportes.

## Categoría

Cálculo.

## Descripción

Consolidar gastos propios durante un rango. solo tipo gasto y registros vigentes.

## Justificación

Evita Incluir aportes/metas sin definición contable. y protege Movimiento; Reporte; Categoria; Archivo.

## Requisitos relacionados

- RF-025; RF-005, RF-023.

## Condiciones

- solo tipo gasto y registros vigentes. Entrada relevante: rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- solo tipo gasto y registros vigentes.

## Datos afectados

- Movimiento; Reporte; Categoria; Archivo

## Impacto en interfaz

Rotular rango, filtros y COP en la salida. Agregado propio usa periodo común y COP. Límite: Reporte mezcla usuario o mes.

## Impacto en lógica de negocio

Consolidar gastos propios durante un rango. solo tipo gasto y registros vigentes. Condición: solo tipo gasto y registros vigentes. Entrada relevante: rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: rango de fechas; usuario de sesión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: total gastos COP y periodo consultado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

reportes: owner/rango; consulta de fuente vigente; archivo temporal. Entidades afectadas: Movimiento; Reporte; Categoria; Archivo.

## Ejemplo válido

Agregado propio usa periodo común y COP.

## Ejemplo inválido

Reporte mezcla usuario o mes.

## Riesgos mitigados

Incluir aportes/metas sin definición contable.

## Observaciones técnicas

Conciliar salida con filas fuente del owner/corte; probar exportación hostil.

---

## RN-026 — Consultar Gastos por Categoría

## Módulo

Reportes.

## Categoría

Cálculo.

## Descripción

Desglosar gastos por categoría para analizar distribución. categorías sin movimientos pueden omitirse o mostrarse en cero consistentemente.

## Justificación

Evita Porcentajes no suman 100 por redondeo o categorías archivadas. y protege Movimiento; Reporte; Categoria; Archivo.

## Requisitos relacionados

- RF-026; RF-005, RF-035, RF-025.

## Condiciones

- categorías sin movimientos pueden omitirse o mostrarse en cero consistentemente. Entrada relevante: periodo; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- categorías sin movimientos pueden omitirse o mostrarse en cero consistentemente.

## Datos afectados

- Movimiento; Reporte; Categoria; Archivo

## Impacto en interfaz

Rotular rango, filtros y COP en la salida. Agregado propio usa periodo común y COP. Límite: Reporte mezcla usuario o mes.

## Impacto en lógica de negocio

Desglosar gastos por categoría para analizar distribución. categorías sin movimientos pueden omitirse o mostrarse en cero consistentemente. Condición: categorías sin movimientos pueden omitirse o mostrarse en cero consistentemente. Entrada relevante: periodo; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: periodo; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: categoría; monto; porcentaje del gasto total. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

reportes: owner/rango; consulta de fuente vigente; archivo temporal. Entidades afectadas: Movimiento; Reporte; Categoria; Archivo.

## Ejemplo válido

Agregado propio usa periodo común y COP.

## Ejemplo inválido

Reporte mezcla usuario o mes.

## Riesgos mitigados

Porcentajes no suman 100 por redondeo o categorías archivadas.

## Observaciones técnicas

Conciliar salida con filas fuente del owner/corte; probar exportación hostil.

---

## RN-027 — Generar Reporte Mensual

## Módulo

Reportes.

## Categoría

Cálculo.

## Descripción

Construir un informe consolidado de un mes calendario. mes válido; datos limitados al usuario; cierre mensual no bloquea correcciones autorizadas.

## Justificación

Evita Reporte histórico muta después de editar movimientos sin indicar fecha de corte. y protege Movimiento; Reporte; Categoria; Archivo.

## Requisitos relacionados

- RF-027; RF-023, RF-024, RF-025, RF-026.

## Condiciones

- mes válido; datos limitados al usuario; cierre mensual no bloquea correcciones autorizadas. Entrada relevante: mes YYYY-MM; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- mes válido; datos limitados al usuario; cierre mensual no bloquea correcciones autorizadas.

## Datos afectados

- Movimiento; Reporte; Categoria; Archivo

## Impacto en interfaz

Rotular rango, filtros y COP en la salida. Agregado propio usa periodo común y COP. Límite: Reporte mezcla usuario o mes.

## Impacto en lógica de negocio

Construir un informe consolidado de un mes calendario. mes válido; datos limitados al usuario; cierre mensual no bloquea correcciones autorizadas. Condición: mes válido; datos limitados al usuario; cierre mensual no bloquea correcciones autorizadas. Entrada relevante: mes YYYY-MM; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: mes YYYY-MM; usuario. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: ingresos, gastos, balance, distribución y metadatos. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

reportes: owner/rango; consulta de fuente vigente; archivo temporal. Entidades afectadas: Movimiento; Reporte; Categoria; Archivo.

## Ejemplo válido

Agregado propio usa periodo común y COP.

## Ejemplo inválido

Reporte mezcla usuario o mes.

## Riesgos mitigados

Reporte histórico muta después de editar movimientos sin indicar fecha de corte.

## Observaciones técnicas

Conciliar salida con filas fuente del owner/corte; probar exportación hostil.

---

## RN-028 — Generar Gráfica Comparativa

## Módulo

Reportes.

## Categoría

Cálculo.

## Descripción

Representar series de ingresos y gastos comparables por periodo y categoría. ejes y leyendas explícitos; montos COP; cero ingresos no debe producir división.

## Justificación

Evita Interpretación engañosa por escalas o categorías agregadas. y protege Movimiento; Reporte; Categoria; Archivo.

## Requisitos relacionados

- RF-028; RF-024, RF-025, RF-026, RNF-010.

## Condiciones

- ejes y leyendas explícitos; montos COP; cero ingresos no debe producir división. Entrada relevante: rango; granularidad; serie elegida. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- ejes y leyendas explícitos; montos COP; cero ingresos no debe producir división.

## Datos afectados

- Movimiento; Reporte; Categoria; Archivo

## Impacto en interfaz

Rotular rango, filtros y COP en la salida. Agregado propio usa periodo común y COP. Límite: Reporte mezcla usuario o mes.

## Impacto en lógica de negocio

Representar series de ingresos y gastos comparables por periodo y categoría. ejes y leyendas explícitos; montos COP; cero ingresos no debe producir división. Condición: ejes y leyendas explícitos; montos COP; cero ingresos no debe producir división. Entrada relevante: rango; granularidad; serie elegida. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: rango; granularidad; serie elegida. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: datos etiquetados para barras, pastel y línea; leyenda y unidades. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

reportes: owner/rango; consulta de fuente vigente; archivo temporal. Entidades afectadas: Movimiento; Reporte; Categoria; Archivo.

## Ejemplo válido

Agregado propio usa periodo común y COP.

## Ejemplo inválido

Reporte mezcla usuario o mes.

## Riesgos mitigados

Interpretación engañosa por escalas o categorías agregadas.

## Observaciones técnicas

Conciliar salida con filas fuente del owner/corte; probar exportación hostil.

---

## RN-029 — Calcular Tasa de Ahorro

## Módulo

Reportes.

## Categoría

Cálculo.

## Descripción

Calcular proporción del ingreso neto no gastado en el periodo. definir ahorro como ingresos menos gastos; reportar indefinida si ingresos=0.

## Justificación

Evita Tasa negativa o >100 sin contexto se interpreta incorrectamente. y protege Movimiento; Reporte; Categoria; Archivo.

## Requisitos relacionados

- RF-029; RF-023, RF-024, RF-025.

## Condiciones

- definir ahorro como ingresos menos gastos; reportar indefinida si ingresos=0. Entrada relevante: ingresos; gastos; periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- definir ahorro como ingresos menos gastos; reportar indefinida si ingresos=0.

## Datos afectados

- Movimiento; Reporte; Categoria; Archivo

## Impacto en interfaz

Rotular rango, filtros y COP en la salida. Ingreso 1M y gasto 800k dan 20%. Límite: Ingreso cero se presenta como 0% ahorro.

## Impacto en lógica de negocio

Calcular proporción del ingreso neto no gastado en el periodo. definir ahorro como ingresos menos gastos; reportar indefinida si ingresos=0. Condición: definir ahorro como ingresos menos gastos; reportar indefinida si ingresos=0. Entrada relevante: ingresos; gastos; periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: ingresos; gastos; periodo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: tasa porcentual; estado sin base cuando ingresos=0. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. Tasa=(ingresos−gastos)/ingresos×100; ingreso cero no tiene base.

## Impacto en base de datos

reportes: owner/rango; consulta de fuente vigente; archivo temporal. Entidades afectadas: Movimiento; Reporte; Categoria; Archivo.

## Ejemplo válido

Ingreso 1M y gasto 800k dan 20%.

## Ejemplo inválido

Ingreso cero se presenta como 0% ahorro.

## Riesgos mitigados

Tasa negativa o >100 sin contexto se interpreta incorrectamente.

## Observaciones técnicas

Conciliar salida con filas fuente del owner/corte; probar exportación hostil.

---

## RN-030 — Exportar Reportes

## Módulo

Reportes.

## Categoría

Seguridad.

## Descripción

Descargar un reporte autorizado en un formato interoperable. solo datos propios; escapar fórmulas CSV; respetar formato regional COP.

## Justificación

Evita CSV injection o exportación de datos de otro usuario. y protege Movimiento; Reporte; Categoria; Archivo.

## Requisitos relacionados

- RF-030; RF-027, RNF-001, RNF-013.

## Condiciones

- solo datos propios; escapar fórmulas CSV; respetar formato regional COP. Entrada relevante: reporte; periodo; formato CSV/PDF aprobado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- solo datos propios; escapar fórmulas CSV; respetar formato regional COP.

## Datos afectados

- Movimiento; Reporte; Categoria; Archivo

## Impacto en interfaz

Rotular rango, filtros y COP en la salida. Agregado propio usa periodo común y COP. Límite: Reporte mezcla usuario o mes.

## Impacto en lógica de negocio

Descargar un reporte autorizado en un formato interoperable. solo datos propios; escapar fórmulas CSV; respetar formato regional COP. Condición: solo datos propios; escapar fórmulas CSV; respetar formato regional COP. Entrada relevante: reporte; periodo; formato CSV/PDF aprobado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: reporte; periodo; formato CSV/PDF aprobado. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: archivo descargable; nombre; fecha de generación. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Archivo temporal privado; auditar export sin guardar contenido sensible. Entidades afectadas: Movimiento; Reporte; Categoria; Archivo.

## Ejemplo válido

Agregado propio usa periodo común y COP.

## Ejemplo inválido

Reporte mezcla usuario o mes.

## Riesgos mitigados

CSV injection o exportación de datos de otro usuario.

## Observaciones técnicas

Conciliar salida con filas fuente del owner/corte; probar exportación hostil.

---

## RN-031 — Consultar Consejos Financieros

## Módulo

Educación financiera.

## Categoría

Validación.

## Descripción

Presentar consejos editoriales publicados y vigentes. mostrar contenido publicado; sanitizar HTML; contenido no sustituye asesoría personalizada.

## Justificación

Evita Contenido desactualizado, engañoso o contenido activo malicioso. y protege Curso; Consejo; Recomendacion.

## Requisitos relacionados

- RF-031; RF-037, RNF-019.

## Condiciones

- mostrar contenido publicado; sanitizar HTML; contenido no sustituye asesoría personalizada. Entrada relevante: tema/filtro opcional; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- mostrar contenido publicado; sanitizar HTML; contenido no sustituye asesoría personalizada.

## Datos afectados

- Curso; Consejo; Recomendacion

## Impacto en interfaz

Distinguir publicación, tema y nivel editorial. Contenido publicado y sanitizado se lista. Exclusión: Borrador/script aparece público.

## Impacto en lógica de negocio

Presentar consejos editoriales publicados y vigentes. mostrar contenido publicado; sanitizar HTML; contenido no sustituye asesoría personalizada. Condición: mostrar contenido publicado; sanitizar HTML; contenido no sustituye asesoría personalizada. Entrada relevante: tema/filtro opcional; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: tema/filtro opcional; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: consejos con título, contenido, tema y fecha. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

usuarios/roles/sesiones: unicidad, FK, estado y expiración explícitos. Entidades afectadas: Curso; Consejo; Recomendacion.

## Ejemplo válido

Contenido publicado y sanitizado se lista.

## Ejemplo inválido

Borrador/script aparece público.

## Riesgos mitigados

Contenido desactualizado, engañoso o contenido activo malicioso.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Curso; Consejo; Recomendacion.

---

## RN-032 — Consultar Cursos

## Módulo

Educación financiera.

## Categoría

Validación.

## Descripción

Permitir explorar cursos disponibles por nivel o tema. solo publicados; validar enlace; no exponer cursos en borrador.

## Justificación

Evita Enlaces rotos o contenido no autorizado. y protege Curso; Consejo; Recomendacion.

## Requisitos relacionados

- RF-032; RF-036, RNF-008.

## Condiciones

- solo publicados; validar enlace; no exponer cursos en borrador. Entrada relevante: nivel/tema; página. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- solo publicados; validar enlace; no exponer cursos en borrador.

## Datos afectados

- Curso; Consejo; Recomendacion

## Impacto en interfaz

Distinguir publicación, tema y nivel editorial. Contenido publicado y sanitizado se lista. Exclusión: Borrador/script aparece público.

## Impacto en lógica de negocio

Permitir explorar cursos disponibles por nivel o tema. solo publicados; validar enlace; no exponer cursos en borrador. Condición: solo publicados; validar enlace; no exponer cursos en borrador. Entrada relevante: nivel/tema; página. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: nivel/tema; página. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: catálogo con título, descripción, duración y enlace. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

usuarios/roles/sesiones: unicidad, FK, estado y expiración explícitos. Entidades afectadas: Curso; Consejo; Recomendacion.

## Ejemplo válido

Contenido publicado y sanitizado se lista.

## Ejemplo inválido

Borrador/script aparece público.

## Riesgos mitigados

Enlaces rotos o contenido no autorizado.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Curso; Consejo; Recomendacion.

---

## RN-033 — Consultar Recomendaciones Inteligentes

## Módulo

Educación financiera.

## Categoría

Validación.

## Descripción

Generar sugerencias explicables derivadas de patrones financieros del propio usuario. usar solo datos propios; indicar regla que originó recomendación; no afirmar certeza ni asesoría financiera.

## Justificación

Evita Inferencias incorrectas, sesgo o recomendación perjudicial. y protege Curso; Consejo; Recomendacion.

## Requisitos relacionados

- RF-033; RF-014, RF-021, RF-023, RF-029, RNF-001.

## Condiciones

- usar solo datos propios; indicar regla que originó recomendación; no afirmar certeza ni asesoría financiera. Entrada relevante: resumen de movimientos, presupuestos y metas; preferencias. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- usar solo datos propios; indicar regla que originó recomendación; no afirmar certeza ni asesoría financiera.

## Datos afectados

- Curso; Consejo; Recomendacion

## Impacto en interfaz

Distinguir publicación, tema y nivel editorial. Contenido publicado y sanitizado se lista. Exclusión: Borrador/script aparece público.

## Impacto en lógica de negocio

Generar sugerencias explicables derivadas de patrones financieros del propio usuario. usar solo datos propios; indicar regla que originó recomendación; no afirmar certeza ni asesoría financiera. Condición: usar solo datos propios; indicar regla que originó recomendación; no afirmar certeza ni asesoría financiera. Entrada relevante: resumen de movimientos, presupuestos y metas; preferencias. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: resumen de movimientos, presupuestos y metas; preferencias. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: recomendación, motivo, periodo y acción sugerida. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

usuarios/roles/sesiones: unicidad, FK, estado y expiración explícitos. Entidades afectadas: Curso; Consejo; Recomendacion.

## Ejemplo válido

Contenido publicado y sanitizado se lista.

## Ejemplo inválido

Borrador/script aparece público.

## Riesgos mitigados

Inferencias incorrectas, sesgo o recomendación perjudicial.

## Observaciones técnicas

Exponer la función mediante servicio de aplicación y contrato documentado; usar consultas parametrizadas y control de acceso del lado servidor. Mantener identificadores estables para matriz de trazabilidad. Los valores umbral y políticas temporales que no estén aprobados deben tratarse como decisiones pendientes, no codificarse silenciosamente. Probar el límite de esta regla en Curso; Consejo; Recomendacion.

---

## RN-034 — Gestionar Usuarios

## Módulo

Administración.

## Categoría

Seguridad.

## Descripción

Permitir al administrador consultar, crear, modificar, desactivar y reactivar cuentas. RBAC; no consultar contraseñas; proteger último administrador activo; confirmar desactivación.

## Justificación

Evita Escalada de privilegios o bloqueo de administración. y protege Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Requisitos relacionados

- RF-034; RNF-001, RNF-018, RNF-016.

## Condiciones

- RBAC; no consultar contraseñas; proteger último administrador activo; confirmar desactivación. Entrada relevante: filtros; datos de perfil; rol; estado; motivo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- RBAC; no consultar contraseñas; proteger último administrador activo; confirmar desactivación.

## Datos afectados

- Usuario; Rol; Categoria; Curso; Consejo; Auditoria

## Impacto en interfaz

Mostrar permiso y consecuencia antes de confirmar. Admin autorizado modifica catálogo y genera evento. Bloqueo: Rol insuficiente cambia catálogo por API.

## Impacto en lógica de negocio

Permitir al administrador consultar, crear, modificar, desactivar y reactivar cuentas. RBAC; no consultar contraseñas; proteger último administrador activo; confirmar desactivación. Condición: RBAC; no consultar contraseñas; proteger último administrador activo; confirmar desactivación. Entrada relevante: filtros; datos de perfil; rol; estado; motivo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: filtros; datos de perfil; rol; estado; motivo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: lista paginada; resultado de operación; auditoría. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

catálogo con FK/estado; auditoría append-only UTC. Entidades afectadas: Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Ejemplo válido

Admin autorizado modifica catálogo y genera evento.

## Ejemplo inválido

Rol insuficiente cambia catálogo por API.

## Riesgos mitigados

Escalada de privilegios o bloqueo de administración.

## Observaciones técnicas

Verificar denegación por rol y evento append-only con actor/UTC.

---

## RN-035 — Gestionar Categorías

## Módulo

Administración.

## Categoría

Validación.

## Descripción

Mantener catálogo de categorías de ingreso y gasto con estado y color. nombre único dentro del tipo; no borrar si hay referencias, preferir inactivar.

## Justificación

Evita Reclasificación histórica accidental. y protege Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Requisitos relacionados

- RF-035; RF-004, RF-005, RF-011, RNF-016.

## Condiciones

- nombre único dentro del tipo; no borrar si hay referencias, preferir inactivar. Entrada relevante: nombre; tipo; color; activo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- nombre único dentro del tipo; no borrar si hay referencias, preferir inactivar.

## Datos afectados

- Usuario; Rol; Categoria; Curso; Consejo; Auditoria

## Impacto en interfaz

Mostrar permiso y consecuencia antes de confirmar. Admin autorizado modifica catálogo y genera evento. Bloqueo: Rol insuficiente cambia catálogo por API.

## Impacto en lógica de negocio

Mantener catálogo de categorías de ingreso y gasto con estado y color. nombre único dentro del tipo; no borrar si hay referencias, preferir inactivar. Condición: nombre único dentro del tipo; no borrar si hay referencias, preferir inactivar. Entrada relevante: nombre; tipo; color; activo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: nombre; tipo; color; activo. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: categoría persistida; resultado; impacto de uso existente. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

catálogo con FK/estado; auditoría append-only UTC. Entidades afectadas: Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Ejemplo válido

Admin autorizado modifica catálogo y genera evento.

## Ejemplo inválido

Rol insuficiente cambia catálogo por API.

## Riesgos mitigados

Reclasificación histórica accidental.

## Observaciones técnicas

Verificar denegación por rol y evento append-only con actor/UTC.

---

## RN-036 — Gestionar Cursos

## Módulo

Administración.

## Categoría

Validación.

## Descripción

Crear, modificar, publicar, despublicar o retirar cursos del catálogo. contenido no vacío; URL validada; duración no negativa; cambios auditados.

## Justificación

Evita Publicar curso con material erróneo o enlace peligroso. y protege Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Requisitos relacionados

- RF-036; RF-032, RNF-018.

## Condiciones

- contenido no vacío; URL validada; duración no negativa; cambios auditados. Entrada relevante: título; descripción; nivel; duración; URL; publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- contenido no vacío; URL validada; duración no negativa; cambios auditados.

## Datos afectados

- Usuario; Rol; Categoria; Curso; Consejo; Auditoria

## Impacto en interfaz

Mostrar permiso y consecuencia antes de confirmar. Admin autorizado modifica catálogo y genera evento. Bloqueo: Rol insuficiente cambia catálogo por API.

## Impacto en lógica de negocio

Crear, modificar, publicar, despublicar o retirar cursos del catálogo. contenido no vacío; URL validada; duración no negativa; cambios auditados. Condición: contenido no vacío; URL validada; duración no negativa; cambios auditados. Entrada relevante: título; descripción; nivel; duración; URL; publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: título; descripción; nivel; duración; URL; publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: curso actualizado y visible según estado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

catálogo con FK/estado; auditoría append-only UTC. Entidades afectadas: Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Ejemplo válido

Admin autorizado modifica catálogo y genera evento.

## Ejemplo inválido

Rol insuficiente cambia catálogo por API.

## Riesgos mitigados

Publicar curso con material erróneo o enlace peligroso.

## Observaciones técnicas

Verificar denegación por rol y evento append-only con actor/UTC.

---

## RN-037 — Gestionar Consejos

## Módulo

Administración.

## Categoría

Validación.

## Descripción

Administrar contenido de consejos y controlar su publicación. sanitizar contenido; solo rol autorizado publica; registrar autor y cambios.

## Justificación

Evita XSS almacenado o consejo perjudicial. y protege Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Requisitos relacionados

- RF-037; RF-031, RNF-018.

## Condiciones

- sanitizar contenido; solo rol autorizado publica; registrar autor y cambios. Entrada relevante: título; cuerpo; tema; estado de publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- sanitizar contenido; solo rol autorizado publica; registrar autor y cambios.

## Datos afectados

- Usuario; Rol; Categoria; Curso; Consejo; Auditoria

## Impacto en interfaz

Mostrar permiso y consecuencia antes de confirmar. Admin autorizado modifica catálogo y genera evento. Bloqueo: Rol insuficiente cambia catálogo por API.

## Impacto en lógica de negocio

Administrar contenido de consejos y controlar su publicación. sanitizar contenido; solo rol autorizado publica; registrar autor y cambios. Condición: sanitizar contenido; solo rol autorizado publica; registrar autor y cambios. Entrada relevante: título; cuerpo; tema; estado de publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: título; cuerpo; tema; estado de publicación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: consejo almacenado; vista previa y estado. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

catálogo con FK/estado; auditoría append-only UTC. Entidades afectadas: Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Ejemplo válido

Admin autorizado modifica catálogo y genera evento.

## Ejemplo inválido

Rol insuficiente cambia catálogo por API.

## Riesgos mitigados

XSS almacenado o consejo perjudicial.

## Observaciones técnicas

Verificar denegación por rol y evento append-only con actor/UTC.

---

## RN-038 — Consultar Auditoría

## Módulo

Administración.

## Categoría

Seguridad.

## Descripción

Consultar eventos de operaciones sensibles con filtros y trazabilidad. solo lectura; no incluir secretos; alcance y retención configurables; cada consulta puede auditarse.

## Justificación

Evita Manipulación o exposición de detalles personales. y protege Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Requisitos relacionados

- RF-038; RF-006, RF-007, RF-034, RF-035, RF-036, RF-037, RNF-018.

## Condiciones

- solo lectura; no incluir secretos; alcance y retención configurables; cada consulta puede auditarse. Entrada relevante: rango de tiempo; actor; entidad; acción; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- solo lectura; no incluir secretos; alcance y retención configurables; cada consulta puede auditarse.

## Datos afectados

- Usuario; Rol; Categoria; Curso; Consejo; Auditoria

## Impacto en interfaz

Mostrar permiso y consecuencia antes de confirmar. Admin autorizado modifica catálogo y genera evento. Bloqueo: Rol insuficiente cambia catálogo por API.

## Impacto en lógica de negocio

Consultar eventos de operaciones sensibles con filtros y trazabilidad. solo lectura; no incluir secretos; alcance y retención configurables; cada consulta puede auditarse. Condición: solo lectura; no incluir secretos; alcance y retención configurables; cada consulta puede auditarse. Entrada relevante: rango de tiempo; actor; entidad; acción; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: rango de tiempo; actor; entidad; acción; paginación. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: eventos ordenados; actor; fecha; entidad; resultado y detalle permitido. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

catálogo con FK/estado; auditoría append-only UTC. Entidades afectadas: Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Ejemplo válido

Admin autorizado modifica catálogo y genera evento.

## Ejemplo inválido

Rol insuficiente cambia catálogo por API.

## Riesgos mitigados

Manipulación o exposición de detalles personales.

## Observaciones técnicas

Verificar denegación por rol y evento append-only con actor/UTC.

---

## RN-039 — Consultar Estadísticas Globales

## Módulo

Administración.

## Categoría

Presentación.

## Descripción

Mostrar indicadores agregados del sistema sin revelar finanzas identificables. mínimo de agregación configurable; nunca exponer movimientos nominales en el tablero global.

## Justificación

Evita Reidentificación de usuarios en grupos pequeños. y protege Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Requisitos relacionados

- RF-039; RF-023, RNF-001, RNF-013.

## Condiciones

- mínimo de agregación configurable; nunca exponer movimientos nominales en el tablero global. Entrada relevante: rango temporal; agrupación; filtros globales. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- mínimo de agregación configurable; nunca exponer movimientos nominales en el tablero global.

## Datos afectados

- Usuario; Rol; Categoria; Curso; Consejo; Auditoria

## Impacto en interfaz

Mostrar permiso y consecuencia antes de confirmar. Admin autorizado modifica catálogo y genera evento. Bloqueo: Rol insuficiente cambia catálogo por API.

## Impacto en lógica de negocio

Mostrar indicadores agregados del sistema sin revelar finanzas identificables. mínimo de agregación configurable; nunca exponer movimientos nominales en el tablero global. Condición: mínimo de agregación configurable; nunca exponer movimientos nominales en el tablero global. Entrada relevante: rango temporal; agrupación; filtros globales. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: rango temporal; agrupación; filtros globales. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: conteos y agregados anonimizados. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

catálogo con FK/estado; auditoría append-only UTC. Entidades afectadas: Usuario; Rol; Categoria; Curso; Consejo; Auditoria.

## Ejemplo válido

Admin autorizado modifica catálogo y genera evento.

## Ejemplo inválido

Rol insuficiente cambia catálogo por API.

## Riesgos mitigados

Reidentificación de usuarios en grupos pequeños.

## Observaciones técnicas

Verificar denegación por rol y evento append-only con actor/UTC.

---

## RN-040 — Visualizar Requisitos del Sistema

## Módulo

Génesis.

## Categoría

Presentación.

## Descripción

Presentar requisitos funcionales y no funcionales con identificación y relación trazable. mostrar versión vigente; preservar códigos; adaptar a accesibilidad.

## Justificación

Evita Página desactualizada frente a documentación controlada. y protege ERS; UML; DER; schema.sql.

## Requisitos relacionados

- RF-040; docs/RequisitosFuncionales.md, docs/RequisitosNoFuncionales.md, RNF-010.

## Condiciones

- mostrar versión vigente; preservar códigos; adaptar a accesibilidad. Entrada relevante: selección de sección o búsqueda. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- mostrar versión vigente; preservar códigos; adaptar a accesibilidad.

## Datos afectados

- ERS; UML; DER; schema.sql

## Impacto en interfaz

Indicar versión y alternativa textual del artefacto. Artefacto aprobado muestra versión y alternativa textual. Desviación: Documento obsoleto se presenta vigente.

## Impacto en lógica de negocio

Presentar requisitos funcionales y no funcionales con identificación y relación trazable. mostrar versión vigente; preservar códigos; adaptar a accesibilidad. Condición: mostrar versión vigente; preservar códigos; adaptar a accesibilidad. Entrada relevante: selección de sección o búsqueda. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: selección de sección o búsqueda. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: contenido versionado y navegable; códigos de requisito. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

artefactos con versión; no publicar datos de instancia. Entidades afectadas: ERS; UML; DER; schema.sql.

## Ejemplo válido

Artefacto aprobado muestra versión y alternativa textual.

## Ejemplo inválido

Documento obsoleto se presenta vigente.

## Riesgos mitigados

Página desactualizada frente a documentación controlada.

## Observaciones técnicas

Revisar versión aprobada, consistencia entre DER/UML/schema y ausencia de secretos.

---

## RN-041 — Visualizar Modelado del Sistema

## Módulo

Génesis.

## Categoría

Presentación.

## Descripción

Presentar casos de uso, clases, entidades y normalización del sistema. diagramas consistentes con el esquema y requisitos aprobados.

## Justificación

Evita Diagramas no coinciden con la implementación. y protege ERS; UML; DER; schema.sql.

## Requisitos relacionados

- RF-041; RF-040, docs/CasosDeUso.md, docs/UML.md, docs/DER.md, RNF-010.

## Condiciones

- diagramas consistentes con el esquema y requisitos aprobados. Entrada relevante: selección del artefacto UML/DER. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- diagramas consistentes con el esquema y requisitos aprobados.

## Datos afectados

- ERS; UML; DER; schema.sql

## Impacto en interfaz

Indicar versión y alternativa textual del artefacto. Artefacto aprobado muestra versión y alternativa textual. Desviación: Documento obsoleto se presenta vigente.

## Impacto en lógica de negocio

Presentar casos de uso, clases, entidades y normalización del sistema. diagramas consistentes con el esquema y requisitos aprobados. Condición: diagramas consistentes con el esquema y requisitos aprobados. Entrada relevante: selección del artefacto UML/DER. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: selección del artefacto UML/DER. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: diagramas legibles y descripción textual equivalente. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

artefactos con versión; no publicar datos de instancia. Entidades afectadas: ERS; UML; DER; schema.sql.

## Ejemplo válido

Artefacto aprobado muestra versión y alternativa textual.

## Ejemplo inválido

Documento obsoleto se presenta vigente.

## Riesgos mitigados

Diagramas no coinciden con la implementación.

## Observaciones técnicas

Revisar versión aprobada, consistencia entre DER/UML/schema y ausencia de secretos.

---

## RN-042 — Visualizar Arquitectura y Base de Datos

## Módulo

Génesis.

## Categoría

Presentación.

## Descripción

Exponer la arquitectura lógica y diseño persistente para comprensión y revisión. no mostrar secretos, credenciales ni datos reales; indicar estado aprobado/borrador.

## Justificación

Evita Exposición de información operativa sensible o diseño obsoleto. y protege ERS; UML; DER; schema.sql.

## Requisitos relacionados

- RF-042; RF-040, RF-041, database/schema.sql, RNF-010.

## Condiciones

- no mostrar secretos, credenciales ni datos reales; indicar estado aprobado/borrador. Entrada relevante: selección arquitectura/esquema; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción.

## Restricciones

- no mostrar secretos, credenciales ni datos reales; indicar estado aprobado/borrador.

## Datos afectados

- ERS; UML; DER; schema.sql

## Impacto en interfaz

Indicar versión y alternativa textual del artefacto. Artefacto aprobado muestra versión y alternativa textual. Desviación: Documento obsoleto se presenta vigente.

## Impacto en lógica de negocio

Exponer la arquitectura lógica y diseño persistente para comprensión y revisión. no mostrar secretos, credenciales ni datos reales; indicar estado aprobado/borrador. Condición: no mostrar secretos, credenciales ni datos reales; indicar estado aprobado/borrador. Entrada relevante: selección arquitectura/esquema; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Entrada: selección arquitectura/esquema; versión. Tipos, obligatoriedad, límites, normalización y validación deben definirse en contratos de API y diccionario de datos antes de producción. Salida: capas, módulos, entidades y restricciones documentadas. La respuesta no incluirá secretos, hash de contraseña ni registros pertenecientes a otros usuarios. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

artefactos con versión; no publicar datos de instancia. Entidades afectadas: ERS; UML; DER; schema.sql.

## Ejemplo válido

Artefacto aprobado muestra versión y alternativa textual.

## Ejemplo inválido

Documento obsoleto se presenta vigente.

## Riesgos mitigados

Exposición de información operativa sensible o diseño obsoleto.

## Observaciones técnicas

Revisar versión aprobada, consistencia entre DER/UML/schema y ausencia de secretos.

---

## RN-043 — Seguridad de Autenticación

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Restringir acceso a datos y operaciones mediante identidad comprobada y autorización por rol y propiedad. Criterio cuantitativo: 100% de endpoints de datos privados autenticados y autorizados; cero accesos cruzados en pruebas.

## Justificación

Evita Fuga financiera o escalada de privilegios. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-001; RF-001–RF-003; RNF-002; RNF-016.

## Condiciones

- 1. Se presenta el escenario «Usuario intenta recurso propio y recurso ajeno». 2. El verificador ejecuta el método «Pruebas negativas de autorización y revisión de matriz de acceso». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «100% de endpoints de datos privados autenticados y autorizados; cero accesos cruzados en pruebas». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: 100% de endpoints de datos privados autenticados y autorizados; cero accesos cruzados en pruebas.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Restringir acceso a datos y operaciones mediante identidad comprobada y autorización por rol y propiedad. Criterio cuantitativo: 100% de endpoints de datos privados autenticados y autorizados; cero accesos cruzados en pruebas. Condición: 1. Se presenta el escenario «Usuario intenta recurso propio y recurso ajeno». 2. El verificador ejecuta el método «Pruebas negativas de autorización y revisión de matriz de acceso». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «100% de endpoints de datos privados autenticados y autorizados; cero accesos cruzados en pruebas». 5. Se conserva evidencia trazable al release. Entrada: Usuario intenta recurso propio y recurso ajeno; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «100% de endpoints de datos privados autenticados y autorizados; cero accesos cruzados en pruebas» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Fuga financiera o escalada de privilegios.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-044 — Cifrado de Contraseñas

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Impedir que una filtración de almacenamiento revele contraseñas legibles. Criterio cuantitativo: Hash adaptativo Argon2id o bcrypt con parámetros vigentes; nunca texto plano ni cifrado reversible.

## Justificación

Evita Compromiso de cuentas por robo de credenciales. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-002; RF-001, RF-002, RNF-001.

## Condiciones

- 1. Se presenta el escenario «Alta de usuario y persistencia de credenciales». 2. El verificador ejecuta el método «Inspección de base de datos/configuración; prueba de autenticación y revisión de dependencias». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Hash adaptativo Argon2id o bcrypt con parámetros vigentes; nunca texto plano ni cifrado reversible». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Hash adaptativo Argon2id o bcrypt con parámetros vigentes; nunca texto plano ni cifrado reversible.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Impedir que una filtración de almacenamiento revele contraseñas legibles. Criterio cuantitativo: Hash adaptativo Argon2id o bcrypt con parámetros vigentes; nunca texto plano ni cifrado reversible. Condición: 1. Se presenta el escenario «Alta de usuario y persistencia de credenciales». 2. El verificador ejecuta el método «Inspección de base de datos/configuración; prueba de autenticación y revisión de dependencias». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Hash adaptativo Argon2id o bcrypt con parámetros vigentes; nunca texto plano ni cifrado reversible». 5. Se conserva evidencia trazable al release. Entrada: Alta de usuario y persistencia de credenciales; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Hash adaptativo Argon2id o bcrypt con parámetros vigentes; nunca texto plano ni cifrado reversible» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Compromiso de cuentas por robo de credenciales.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-045 — Disponibilidad del Sistema

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Mantener accesibles las funciones esenciales durante el horario de operación acordado. Criterio cuantitativo: Objetivo propuesto ≥99,5% mensual, excluyendo mantenimiento anunciado; medir por monitor externo.

## Justificación

Evita Interrupción de acceso y pérdida de confianza. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-003; RNF-008, RNF-014, RNF-019.

## Condiciones

- 1. Se presenta el escenario «Solicitud de salud y uso de servicio». 2. El verificador ejecuta el método «Sondas sintéticas y reporte mensual de SLI/SLO». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo propuesto ≥99,5% mensual, excluyendo mantenimiento anunciado; medir por monitor externo». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Objetivo propuesto ≥99,5% mensual, excluyendo mantenimiento anunciado; medir por monitor externo.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Mantener accesibles las funciones esenciales durante el horario de operación acordado. Criterio cuantitativo: Objetivo propuesto ≥99,5% mensual, excluyendo mantenimiento anunciado; medir por monitor externo. Condición: 1. Se presenta el escenario «Solicitud de salud y uso de servicio». 2. El verificador ejecuta el método «Sondas sintéticas y reporte mensual de SLI/SLO». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo propuesto ≥99,5% mensual, excluyendo mantenimiento anunciado; medir por monitor externo». 5. Se conserva evidencia trazable al release. Entrada: Solicitud de salud y uso de servicio; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Objetivo propuesto ≥99,5% mensual, excluyendo mantenimiento anunciado; medir por monitor externo» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Interrupción de acceso y pérdida de confianza.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-046 — Diseño Responsive

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Permitir uso sin pérdida funcional en móvil, tableta y escritorio. Criterio cuantitativo: Anchos de 320 px a 1920 px; sin desplazamiento horizontal en flujos principales; controles táctiles ≥44×44 CSS px.

## Justificación

Evita Controles ocultos o errores en pantallas pequeñas. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-004; RF-001–RF-042, RNF-009, RNF-010.

## Condiciones

- 1. Se presenta el escenario «Renderizado y uso en viewport soportado». 2. El verificador ejecuta el método «Pruebas visuales y funcionales en viewports representativos». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Anchos de 320 px a 1920 px; sin desplazamiento horizontal en flujos principales; controles táctiles ≥44×44 CSS px». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Anchos de 320 px a 1920 px; sin desplazamiento horizontal en flujos principales; controles táctiles ≥44×44 CSS px.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Permitir uso sin pérdida funcional en móvil, tableta y escritorio. Criterio cuantitativo: Anchos de 320 px a 1920 px; sin desplazamiento horizontal en flujos principales; controles táctiles ≥44×44 CSS px. Condición: 1. Se presenta el escenario «Renderizado y uso en viewport soportado». 2. El verificador ejecuta el método «Pruebas visuales y funcionales en viewports representativos». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Anchos de 320 px a 1920 px; sin desplazamiento horizontal en flujos principales; controles táctiles ≥44×44 CSS px». 5. Se conserva evidencia trazable al release. Entrada: Renderizado y uso en viewport soportado; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Anchos de 320 px a 1920 px; sin desplazamiento horizontal en flujos principales; controles táctiles ≥44×44 CSS px» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Controles ocultos o errores en pantallas pequeñas.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-047 — Compatibilidad con Chrome

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Mantener los flujos críticos operables en Google Chrome. Criterio cuantitativo: Últimas dos versiones estables al momento de cada release; sin errores bloqueantes JS.

## Justificación

Evita Dependencia de API exclusiva de un navegador. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-005; RNF-004, RNF-008.

## Condiciones

- 1. Se presenta el escenario «Ejecución de flujo en navegador soportado». 2. El verificador ejecuta el método «Suite de smoke tests automatizados y prueba manual de liberación». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Últimas dos versiones estables al momento de cada release; sin errores bloqueantes JS». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Últimas dos versiones estables al momento de cada release; sin errores bloqueantes JS.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Mantener los flujos críticos operables en Google Chrome. Criterio cuantitativo: Últimas dos versiones estables al momento de cada release; sin errores bloqueantes JS. Condición: 1. Se presenta el escenario «Ejecución de flujo en navegador soportado». 2. El verificador ejecuta el método «Suite de smoke tests automatizados y prueba manual de liberación». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Últimas dos versiones estables al momento de cada release; sin errores bloqueantes JS». 5. Se conserva evidencia trazable al release. Entrada: Ejecución de flujo en navegador soportado; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Últimas dos versiones estables al momento de cada release; sin errores bloqueantes JS» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Dependencia de API exclusiva de un navegador.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-048 — Compatibilidad con Edge

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Mantener los flujos críticos operables en Microsoft Edge. Criterio cuantitativo: Últimas dos versiones estables; login, formularios, gráficos y exportación operativos.

## Justificación

Evita Diferencias de motor o descarga de archivos. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-006; RNF-004, RNF-008.

## Condiciones

- 1. Se presenta el escenario «Ejecución de flujo en navegador soportado». 2. El verificador ejecuta el método «Smoke tests multiplataforma». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Últimas dos versiones estables; login, formularios, gráficos y exportación operativos». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Últimas dos versiones estables; login, formularios, gráficos y exportación operativos.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Mantener los flujos críticos operables en Microsoft Edge. Criterio cuantitativo: Últimas dos versiones estables; login, formularios, gráficos y exportación operativos. Condición: 1. Se presenta el escenario «Ejecución de flujo en navegador soportado». 2. El verificador ejecuta el método «Smoke tests multiplataforma». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Últimas dos versiones estables; login, formularios, gráficos y exportación operativos». 5. Se conserva evidencia trazable al release. Entrada: Ejecución de flujo en navegador soportado; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Últimas dos versiones estables; login, formularios, gráficos y exportación operativos» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Diferencias de motor o descarga de archivos.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-049 — Compatibilidad con Firefox

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Mantener los flujos críticos operables en Mozilla Firefox. Criterio cuantitativo: Últimas dos versiones estables; sin errores bloqueantes y con degradación documentada cuando falte API.

## Justificación

Evita Incompatibilidad de CSS, gráficos o módulos ES. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-007; RNF-004, RNF-008.

## Condiciones

- 1. Se presenta el escenario «Ejecución de flujo en navegador soportado». 2. El verificador ejecuta el método «Smoke tests y revisión de consola/red». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Últimas dos versiones estables; sin errores bloqueantes y con degradación documentada cuando falte API». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Últimas dos versiones estables; sin errores bloqueantes y con degradación documentada cuando falte API.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Mantener los flujos críticos operables en Mozilla Firefox. Criterio cuantitativo: Últimas dos versiones estables; sin errores bloqueantes y con degradación documentada cuando falte API. Condición: 1. Se presenta el escenario «Ejecución de flujo en navegador soportado». 2. El verificador ejecuta el método «Smoke tests y revisión de consola/red». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Últimas dos versiones estables; sin errores bloqueantes y con degradación documentada cuando falte API». 5. Se conserva evidencia trazable al release. Entrada: Ejecución de flujo en navegador soportado; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Últimas dos versiones estables; sin errores bloqueantes y con degradación documentada cuando falte API» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Incompatibilidad de CSS, gráficos o módulos ES.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-050 — Tiempo de Respuesta

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Responder con latencia que mantenga fluidos los flujos habituales. Criterio cuantitativo: Objetivo propuesto: percentil 95 ≤2 s para consultas comunes y ≤3 s para agregados mensuales con 100 usuarios concurrentes; excluir red cliente.

## Justificación

Evita Degradación a medida que crecen los movimientos. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-008; RF-008, RF-014, RF-023–RF-028, RNF-011.

## Condiciones

- 1. Se presenta el escenario «Carga definida y operación representativa». 2. El verificador ejecuta el método «Prueba de carga reproducible y métricas de servidor/APM». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo propuesto: percentil 95 ≤2 s para consultas comunes y ≤3 s para agregados mensuales con 100 usuarios concurrentes; excluir red cliente». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Objetivo propuesto: percentil 95 ≤2 s para consultas comunes y ≤3 s para agregados mensuales con 100 usuarios concurrentes; excluir red cliente.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Responder con latencia que mantenga fluidos los flujos habituales. Criterio cuantitativo: Objetivo propuesto: percentil 95 ≤2 s para consultas comunes y ≤3 s para agregados mensuales con 100 usuarios concurrentes; excluir red cliente. Condición: 1. Se presenta el escenario «Carga definida y operación representativa». 2. El verificador ejecuta el método «Prueba de carga reproducible y métricas de servidor/APM». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo propuesto: percentil 95 ≤2 s para consultas comunes y ≤3 s para agregados mensuales con 100 usuarios concurrentes; excluir red cliente». 5. Se conserva evidencia trazable al release. Entrada: Carga definida y operación representativa; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Objetivo propuesto: percentil 95 ≤2 s para consultas comunes y ≤3 s para agregados mensuales con 100 usuarios concurrentes; excluir red cliente» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Degradación a medida que crecen los movimientos.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-051 — Usabilidad

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Permitir completar tareas primarias con lenguaje comprensible, feedback y prevención de errores. Criterio cuantitativo: ≥90% de participantes del test completan registro de movimiento y meta sin ayuda; SUS objetivo ≥75 como propuesta.

## Justificación

Evita Errores de entrada o abandono por ambigüedad. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-009; RF-001, RF-004, RF-011, RF-017, RNF-004.

## Condiciones

- 1. Se presenta el escenario «Participante representativo completa tareas». 2. El verificador ejecuta el método «Pruebas moderadas de usabilidad y encuesta por versión». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «≥90% de participantes del test completan registro de movimiento y meta sin ayuda; SUS objetivo ≥75 como propuesta». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: ≥90% de participantes del test completan registro de movimiento y meta sin ayuda; SUS objetivo ≥75 como propuesta.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Permitir completar tareas primarias con lenguaje comprensible, feedback y prevención de errores. Criterio cuantitativo: ≥90% de participantes del test completan registro de movimiento y meta sin ayuda; SUS objetivo ≥75 como propuesta. Condición: 1. Se presenta el escenario «Participante representativo completa tareas». 2. El verificador ejecuta el método «Pruebas moderadas de usabilidad y encuesta por versión». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «≥90% de participantes del test completan registro de movimiento y meta sin ayuda; SUS objetivo ≥75 como propuesta». 5. Se conserva evidencia trazable al release. Entrada: Participante representativo completa tareas; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «≥90% de participantes del test completan registro de movimiento y meta sin ayuda; SUS objetivo ≥75 como propuesta» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Errores de entrada o abandono por ambigüedad.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-052 — Accesibilidad WCAG

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Hacer que vistas y controles puedan utilizarse con tecnologías de asistencia. Criterio cuantitativo: Objetivo WCAG 2.2 nivel AA; cero defectos críticos conocidos en páginas principales.

## Justificación

Evita Exclusión de personas con discapacidad y riesgo de conformidad. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-010; RF-001–RF-042, RNF-004, RNF-009.

## Condiciones

- 1. Se presenta el escenario «Auditoría de interfaz y tareas con teclado/lector». 2. El verificador ejecuta el método «Auditoría automatizada más revisión manual teclado, lector, contraste y foco». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo WCAG 2.2 nivel AA; cero defectos críticos conocidos en páginas principales». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Objetivo WCAG 2.2 nivel AA; cero defectos críticos conocidos en páginas principales.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Hacer que vistas y controles puedan utilizarse con tecnologías de asistencia. Criterio cuantitativo: Objetivo WCAG 2.2 nivel AA; cero defectos críticos conocidos en páginas principales. Condición: 1. Se presenta el escenario «Auditoría de interfaz y tareas con teclado/lector». 2. El verificador ejecuta el método «Auditoría automatizada más revisión manual teclado, lector, contraste y foco». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo WCAG 2.2 nivel AA; cero defectos críticos conocidos en páginas principales». 5. Se conserva evidencia trazable al release. Entrada: Auditoría de interfaz y tareas con teclado/lector; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Objetivo WCAG 2.2 nivel AA; cero defectos críticos conocidos en páginas principales» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Exclusión de personas con discapacidad y riesgo de conformidad.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-053 — Escalabilidad

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Permitir incremento de usuarios y volumen sin degradación desproporcionada. Criterio cuantitativo: Diseño objetivo para 10.000 cuentas registradas, 100 concurrentes iniciales y crecimiento horizontal de capa sin cambio de dominio.

## Justificación

Evita Cuellos de botella y rediseño costoso. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-011; RNF-008, RNF-015, RNF-016.

## Condiciones

- 1. Se presenta el escenario «Aumento de carga, usuarios y datos históricos». 2. El verificador ejecuta el método «Prueba de carga y revisión de índices/consultas; recalibrar con demanda real». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Diseño objetivo para 10.000 cuentas registradas, 100 concurrentes iniciales y crecimiento horizontal de capa sin cambio de dominio». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Diseño objetivo para 10.000 cuentas registradas, 100 concurrentes iniciales y crecimiento horizontal de capa sin cambio de dominio.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Permitir incremento de usuarios y volumen sin degradación desproporcionada. Criterio cuantitativo: Diseño objetivo para 10.000 cuentas registradas, 100 concurrentes iniciales y crecimiento horizontal de capa sin cambio de dominio. Condición: 1. Se presenta el escenario «Aumento de carga, usuarios y datos históricos». 2. El verificador ejecuta el método «Prueba de carga y revisión de índices/consultas; recalibrar con demanda real». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Diseño objetivo para 10.000 cuentas registradas, 100 concurrentes iniciales y crecimiento horizontal de capa sin cambio de dominio». 5. Se conserva evidencia trazable al release. Entrada: Aumento de carga, usuarios y datos históricos; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Diseño objetivo para 10.000 cuentas registradas, 100 concurrentes iniciales y crecimiento horizontal de capa sin cambio de dominio» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Cuellos de botella y rediseño costoso.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-054 — Mantenibilidad

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Facilitar modificación localizada, comprensión y revisión del sistema. Criterio cuantitativo: Módulos con responsabilidad única; reglas de dominio desacopladas de UI/DB; documentación/API actualizada en cambio.

## Justificación

Evita Acoplamiento alto impide evolución segura. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-012; RNF-015, RF-001–RF-042.

## Condiciones

- 1. Se presenta el escenario «Cambio evolutivo por desarrollador». 2. El verificador ejecuta el método «Revisión de arquitectura, calidad estática y tiempo de cambio representativo». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Módulos con responsabilidad única; reglas de dominio desacopladas de UI/DB; documentación/API actualizada en cambio». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Módulos con responsabilidad única; reglas de dominio desacopladas de UI/DB; documentación/API actualizada en cambio.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Facilitar modificación localizada, comprensión y revisión del sistema. Criterio cuantitativo: Módulos con responsabilidad única; reglas de dominio desacopladas de UI/DB; documentación/API actualizada en cambio. Condición: 1. Se presenta el escenario «Cambio evolutivo por desarrollador». 2. El verificador ejecuta el método «Revisión de arquitectura, calidad estática y tiempo de cambio representativo». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Módulos con responsabilidad única; reglas de dominio desacopladas de UI/DB; documentación/API actualizada en cambio». 5. Se conserva evidencia trazable al release. Entrada: Cambio evolutivo por desarrollador; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Módulos con responsabilidad única; reglas de dominio desacopladas de UI/DB; documentación/API actualizada en cambio» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Acoplamiento alto impide evolución segura.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-055 — Integridad de Datos

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Conservar exactitud, consistencia y atomicidad de registros financieros. Criterio cuantitativo: 0 escrituras parciales; dinero en DECIMAL; persistencia y respuesta coherentes; operaciones repetidas controladas.

## Justificación

Evita Balance/reportes no coinciden con libro transaccional. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-013; RF-004–RF-030, RNF-016.

## Condiciones

- 1. Se presenta el escenario «Escritura, edición, eliminación o fallo a mitad de operación». 2. El verificador ejecuta el método «Pruebas transaccionales, reconciliación de agregados e inyección de fallos». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «0 escrituras parciales; dinero en DECIMAL; persistencia y respuesta coherentes; operaciones repetidas controladas». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: 0 escrituras parciales; dinero en DECIMAL; persistencia y respuesta coherentes; operaciones repetidas controladas.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Conservar exactitud, consistencia y atomicidad de registros financieros. Criterio cuantitativo: 0 escrituras parciales; dinero en DECIMAL; persistencia y respuesta coherentes; operaciones repetidas controladas. Condición: 1. Se presenta el escenario «Escritura, edición, eliminación o fallo a mitad de operación». 2. El verificador ejecuta el método «Pruebas transaccionales, reconciliación de agregados e inyección de fallos». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «0 escrituras parciales; dinero en DECIMAL; persistencia y respuesta coherentes; operaciones repetidas controladas». 5. Se conserva evidencia trazable al release. Entrada: Escritura, edición, eliminación o fallo a mitad de operación; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «0 escrituras parciales; dinero en DECIMAL; persistencia y respuesta coherentes; operaciones repetidas controladas» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Balance/reportes no coinciden con libro transaccional.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-056 — Respaldo de Información

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Recuperar información ante error operativo, corrupción o pérdida de infraestructura. Criterio cuantitativo: Objetivo propuesto: copia diaria cifrada, RPO ≤24 h y RTO ≤8 h; verificar restauración trimestral.

## Justificación

Evita Pérdida permanente o restauración incompleta. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-014; RNF-003, RNF-013, RNF-018.

## Condiciones

- 1. Se presenta el escenario «Ejecución programada y simulacro de restauración». 2. El verificador ejecuta el método «Evidencia de backup y simulacro con medición RPO/RTO». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo propuesto: copia diaria cifrada, RPO ≤24 h y RTO ≤8 h; verificar restauración trimestral». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Objetivo propuesto: copia diaria cifrada, RPO ≤24 h y RTO ≤8 h; verificar restauración trimestral.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Recuperar información ante error operativo, corrupción o pérdida de infraestructura. Criterio cuantitativo: Objetivo propuesto: copia diaria cifrada, RPO ≤24 h y RTO ≤8 h; verificar restauración trimestral. Condición: 1. Se presenta el escenario «Ejecución programada y simulacro de restauración». 2. El verificador ejecuta el método «Evidencia de backup y simulacro con medición RPO/RTO». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo propuesto: copia diaria cifrada, RPO ≤24 h y RTO ≤8 h; verificar restauración trimestral». 5. Se conserva evidencia trazable al release. Entrada: Ejecución programada y simulacro de restauración; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Objetivo propuesto: copia diaria cifrada, RPO ≤24 h y RTO ≤8 h; verificar restauración trimestral» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Pérdida permanente o restauración incompleta.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-057 — Arquitectura Modular

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Aislar responsabilidades para permitir desarrollo y despliegue evolutivo. Criterio cuantitativo: Capas de presentación, aplicación/dominio y persistencia; dependencias dirigidas hacia dominio; módulos funcionales aislados.

## Justificación

Evita Código monolítico y regresiones transversales. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-015; RNF-012, RF-001–RF-042.

## Condiciones

- 1. Se presenta el escenario «Construcción, cambio o revisión de módulo». 2. El verificador ejecuta el método «Revisión de dependencias y prueba de sustitución de adaptadores». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Capas de presentación, aplicación/dominio y persistencia; dependencias dirigidas hacia dominio; módulos funcionales aislados». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Capas de presentación, aplicación/dominio y persistencia; dependencias dirigidas hacia dominio; módulos funcionales aislados.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Aislar responsabilidades para permitir desarrollo y despliegue evolutivo. Criterio cuantitativo: Capas de presentación, aplicación/dominio y persistencia; dependencias dirigidas hacia dominio; módulos funcionales aislados. Condición: 1. Se presenta el escenario «Construcción, cambio o revisión de módulo». 2. El verificador ejecuta el método «Revisión de dependencias y prueba de sustitución de adaptadores». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Capas de presentación, aplicación/dominio y persistencia; dependencias dirigidas hacia dominio; módulos funcionales aislados». 5. Se conserva evidencia trazable al release. Entrada: Construcción, cambio o revisión de módulo; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Capas de presentación, aplicación/dominio y persistencia; dependencias dirigidas hacia dominio; módulos funcionales aislados» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Código monolítico y regresiones transversales.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-058 — Integridad Referencial

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Evitar relaciones huérfanas e inconsistentes entre entidades. Criterio cuantitativo: 100% de FK activas; acciones ON DELETE definidas explícitamente; CHECK/UNIQUE/NOT NULL implementados.

## Justificación

Evita Pérdida de asociación propietario/categoría. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-016; RF-004–RF-039, RNF-013.

## Condiciones

- 1. Se presenta el escenario «Alta/actualización/borrado relacional». 2. El verificador ejecuta el método «Inspección de esquema y pruebas de violación relacional». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «100% de FK activas; acciones ON DELETE definidas explícitamente; CHECK/UNIQUE/NOT NULL implementados». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: 100% de FK activas; acciones ON DELETE definidas explícitamente; CHECK/UNIQUE/NOT NULL implementados.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Evitar relaciones huérfanas e inconsistentes entre entidades. Criterio cuantitativo: 100% de FK activas; acciones ON DELETE definidas explícitamente; CHECK/UNIQUE/NOT NULL implementados. Condición: 1. Se presenta el escenario «Alta/actualización/borrado relacional». 2. El verificador ejecuta el método «Inspección de esquema y pruebas de violación relacional». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «100% de FK activas; acciones ON DELETE definidas explícitamente; CHECK/UNIQUE/NOT NULL implementados». 5. Se conserva evidencia trazable al release. Entrada: Alta/actualización/borrado relacional; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «100% de FK activas; acciones ON DELETE definidas explícitamente; CHECK/UNIQUE/NOT NULL implementados» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Pérdida de asociación propietario/categoría.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-059 — Cumplimiento de 3FN

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Reducir redundancia y anomalías de actualización en datos operativos. Criterio cuantitativo: Tablas de transacciones en 3FN documentada; datos agregados calculables; excepciones justificadas.

## Justificación

Evita Duplicación inconsistente de roles/categorías y hechos. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-017; RNF-016, RF-001–RF-039.

## Condiciones

- 1. Se presenta el escenario «Revisión del esquema relacional». 2. El verificador ejecuta el método «Revisión de dependencias funcionales y anomalías CRUD». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Tablas de transacciones en 3FN documentada; datos agregados calculables; excepciones justificadas». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Tablas de transacciones en 3FN documentada; datos agregados calculables; excepciones justificadas.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Reducir redundancia y anomalías de actualización en datos operativos. Criterio cuantitativo: Tablas de transacciones en 3FN documentada; datos agregados calculables; excepciones justificadas. Condición: 1. Se presenta el escenario «Revisión del esquema relacional». 2. El verificador ejecuta el método «Revisión de dependencias funcionales y anomalías CRUD». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Tablas de transacciones en 3FN documentada; datos agregados calculables; excepciones justificadas». 5. Se conserva evidencia trazable al release. Entrada: Revisión del esquema relacional; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Tablas de transacciones en 3FN documentada; datos agregados calculables; excepciones justificadas» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Duplicación inconsistente de roles/categorías y hechos.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-060 — Registro de Auditoría

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Mantener evidencia atribuible de operaciones administrativas y financieras críticas. Criterio cuantitativo: 100% de operaciones críticas generan actor, fecha UTC, acción, entidad y resultado; sin secretos en detalle; retención propuesta 12 meses.

## Justificación

Evita Repudio de operaciones o registro de datos sensibles. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-018; RF-006, RF-007, RF-020, RF-034–RF-039, RNF-020.

## Condiciones

- 1. Se presenta el escenario «Evento de creación, modificación, eliminación o acción privilegiada». 2. El verificador ejecuta el método «Comparar acciones de prueba con eventos persistidos y revisar inmutabilidad/permisos». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «100% de operaciones críticas generan actor, fecha UTC, acción, entidad y resultado; sin secretos en detalle; retención propuesta 12 meses». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: 100% de operaciones críticas generan actor, fecha UTC, acción, entidad y resultado; sin secretos en detalle; retención propuesta 12 meses.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Mantener evidencia atribuible de operaciones administrativas y financieras críticas. Criterio cuantitativo: 100% de operaciones críticas generan actor, fecha UTC, acción, entidad y resultado; sin secretos en detalle; retención propuesta 12 meses. Condición: 1. Se presenta el escenario «Evento de creación, modificación, eliminación o acción privilegiada». 2. El verificador ejecuta el método «Comparar acciones de prueba con eventos persistidos y revisar inmutabilidad/permisos». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «100% de operaciones críticas generan actor, fecha UTC, acción, entidad y resultado; sin secretos en detalle; retención propuesta 12 meses». 5. Se conserva evidencia trazable al release. Entrada: Evento de creación, modificación, eliminación o acción privilegiada; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «100% de operaciones críticas generan actor, fecha UTC, acción, entidad y resultado; sin secretos en detalle; retención propuesta 12 meses» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Repudio de operaciones o registro de datos sensibles.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-061 — Gestión de Errores

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Proporcionar errores seguros, consistentes y accionables sin filtrar detalles internos. Criterio cuantitativo: Toda falla controlada devuelve código correlacionable y mensaje comprensible; sin stack trace/SQL en cliente; logs con correlation ID.

## Justificación

Evita Exposición técnica o usuario sin recuperación. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-019; RF-001–RF-042, RNF-003, RNF-020.

## Condiciones

- 1. Se presenta el escenario «Validación, falla técnica o dependencia no disponible». 2. El verificador ejecuta el método «Pruebas de errores funcionales e inyección de fallas». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Toda falla controlada devuelve código correlacionable y mensaje comprensible; sin stack trace/SQL en cliente; logs con correlation ID». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Toda falla controlada devuelve código correlacionable y mensaje comprensible; sin stack trace/SQL en cliente; logs con correlation ID.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Proporcionar errores seguros, consistentes y accionables sin filtrar detalles internos. Criterio cuantitativo: Toda falla controlada devuelve código correlacionable y mensaje comprensible; sin stack trace/SQL en cliente; logs con correlation ID. Condición: 1. Se presenta el escenario «Validación, falla técnica o dependencia no disponible». 2. El verificador ejecuta el método «Pruebas de errores funcionales e inyección de fallas». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Toda falla controlada devuelve código correlacionable y mensaje comprensible; sin stack trace/SQL en cliente; logs con correlation ID». 5. Se conserva evidencia trazable al release. Entrada: Validación, falla técnica o dependencia no disponible; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Toda falla controlada devuelve código correlacionable y mensaje comprensible; sin stack trace/SQL en cliente; logs con correlation ID» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Exposición técnica o usuario sin recuperación.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## RN-062 — Registro de Eventos

## Módulo

Calidad transversal.

## Categoría

Restricción.

## Descripción

Producir telemetría útil para operación, diagnóstico y métricas sin registrar información financiera sensible. Criterio cuantitativo: Eventos estructurados con fecha UTC, nivel, servicio y correlation ID; redacción de datos personales; retención configurable.

## Justificación

Evita Falta de diagnóstico o fuga de información en logs. y protege Componente transversal; configuración; evidencia de verificación.

## Requisitos relacionados

- RNF-020; RNF-003, RNF-008, RNF-018, RNF-019.

## Condiciones

- 1. Se presenta el escenario «Eventos de aplicación, acceso y rendimiento». 2. El verificador ejecuta el método «Inspección de logs, prueba de redacción y consulta de métricas». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Eventos estructurados con fecha UTC, nivel, servicio y correlation ID; redacción de datos personales; retención configurable». 5. Se conserva evidencia trazable al release.

## Restricciones

- Criterio cuantitativo: Eventos estructurados con fecha UTC, nivel, servicio y correlation ID; redacción de datos personales; retención configurable.

## Datos afectados

- Componente transversal; configuración; evidencia de verificación

## Impacto en interfaz

Mostrar métrica, build y entorno. Medición cumple umbral aprobado en build identificado. Incumplimiento: Evidencia incumple umbral o prueba queda inconclusa.

## Impacto en lógica de negocio

Producir telemetría útil para operación, diagnóstico y métricas sin registrar información financiera sensible. Criterio cuantitativo: Eventos estructurados con fecha UTC, nivel, servicio y correlation ID; redacción de datos personales; retención configurable. Condición: 1. Se presenta el escenario «Eventos de aplicación, acceso y rendimiento». 2. El verificador ejecuta el método «Inspección de logs, prueba de redacción y consulta de métricas». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Eventos estructurados con fecha UTC, nivel, servicio y correlation ID; redacción de datos personales; retención configurable». 5. Se conserva evidencia trazable al release. Entrada: Eventos de aplicación, acceso y rendimiento; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición. Salida: métrica verificable «Eventos estructurados con fecha UTC, nivel, servicio y correlation ID; redacción de datos personales; retención configurable» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados. No aplica fórmula; gobierna la condición de dominio.

## Impacto en base de datos

Control sobre Componente transversal; configuración; evidencia de verificación y evidencia/configuración con versión. Entidades afectadas: Componente transversal; configuración; evidencia de verificación.

## Ejemplo válido

Medición cumple umbral aprobado en build identificado.

## Ejemplo inválido

Evidencia incumple umbral o prueba queda inconclusa.

## Riesgos mitigados

Falta de diagnóstico o fuga de información en logs.

## Observaciones técnicas

Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura. Registrar build, entorno, medida y evidencia; umbral propuesto requiere ratificación.

---

## Trazabilidad matemática

Balance=ingresos−gastos. Presupuesto: Σ gasto coincidente/límite×100; OK<80%, ALERTA≥80% y <100%, EXCEDIDO≥100%. Meta: ahorro/objetivo×100; cumplimiento cuando ahorro≥objetivo. Aporte mensual=saldo positivo/meses restantes, con vencida/cero meses tratados explícitamente. Tasa=(ingresos−gastos)/ingresos×100; ingreso cero no tiene base.