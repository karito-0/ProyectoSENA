# Especificación de Requisitos de Software (ERS/SRS) — FinanSmart

**Documento:** Requisitos No Funcionales · **Versión:** 1.0 · **Estado:** Borrador para validación · **Marco de referencia:** prácticas IEEE 830 / IEEE 29148, gestión RUP y verificación de atributos de calidad.

## 1. Propósito y alcance

Este documento define restricciones y atributos de calidad verificables para la plataforma FinanSmart. Cada RNF identifica alcance, escenario, método, umbral, dependencias, pruebas y riesgos. La referencia a estándares orienta la estructura; no implica certificación ni evaluación formal de conformidad.

## 2. Supuestos y criterios propuestos

Los umbrales no proporcionados por el solicitante se consignan como **propuestas sujetas a aprobación**: disponibilidad mensual 99,5%; latencia p95 de 2 s para consultas comunes y 3 s para agregado mensual con 100 usuarios concurrentes; 10.000 cuentas y 100 concurrentes iniciales; respaldo diario RPO 24 h / RTO 8 h; WCAG 2.2 AA; navegadores en sus dos versiones estables más recientes; retención de auditoría 12 meses. Deben ratificarse considerando presupuesto, jurisdicción, infraestructura, datos, capacidad operativa y alcance contractual.

## 3. Entornos y responsabilidades

La verificación de navegador se ejecuta en versiones declaradas; rendimiento y disponibilidad se miden en ambientes representativos; seguridad se valida en servidor y persistencia, no solo en cliente. El responsable de producto aprueba umbrales, arquitectura implementa controles y QA conserva evidencia de cada release.

## 4. Especificación individual

### RNF-001 — Seguridad de Autenticación

- **Módulo:** Seguridad.
- **Objetivo:** Restringir acceso a datos y operaciones mediante identidad comprobada y autorización por rol y propiedad.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RF-001–RF-003; RNF-002; RNF-016.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Usuario intenta recurso propio y recurso ajeno». 2. El verificador ejecuta el método «Pruebas negativas de autorización y revisión de matriz de acceso». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «100% de endpoints de datos privados autenticados y autorizados; cero accesos cruzados en pruebas». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: 100% de endpoints de datos privados autenticados y autorizados; cero accesos cruzados en pruebas.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Usuario intenta recurso propio y recurso ajeno; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «100% de endpoints de datos privados autenticados y autorizados; cero accesos cruzados en pruebas» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Pruebas negativas de autorización y revisión de matriz de acceso», **Then** la métrica satisface «100% de endpoints de datos privados autenticados y autorizados; cero accesos cruzados en pruebas».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-001-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-001-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-001-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-001-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Fuga financiera o escalada de privilegios.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-002 — Cifrado de Contraseñas

- **Módulo:** Seguridad de información.
- **Objetivo:** Impedir que una filtración de almacenamiento revele contraseñas legibles.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RF-001, RF-002, RNF-001.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Alta de usuario y persistencia de credenciales». 2. El verificador ejecuta el método «Inspección de base de datos/configuración; prueba de autenticación y revisión de dependencias». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Hash adaptativo Argon2id o bcrypt con parámetros vigentes; nunca texto plano ni cifrado reversible». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Hash adaptativo Argon2id o bcrypt con parámetros vigentes; nunca texto plano ni cifrado reversible.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Alta de usuario y persistencia de credenciales; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Hash adaptativo Argon2id o bcrypt con parámetros vigentes; nunca texto plano ni cifrado reversible» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Inspección de base de datos/configuración; prueba de autenticación y revisión de dependencias», **Then** la métrica satisface «Hash adaptativo Argon2id o bcrypt con parámetros vigentes; nunca texto plano ni cifrado reversible».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-002-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-002-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-002-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-002-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Compromiso de cuentas por robo de credenciales.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-003 — Disponibilidad del Sistema

- **Módulo:** Operación.
- **Objetivo:** Mantener accesibles las funciones esenciales durante el horario de operación acordado.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RNF-008, RNF-014, RNF-019.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Solicitud de salud y uso de servicio». 2. El verificador ejecuta el método «Sondas sintéticas y reporte mensual de SLI/SLO». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo propuesto ≥99,5% mensual, excluyendo mantenimiento anunciado; medir por monitor externo». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Objetivo propuesto ≥99,5% mensual, excluyendo mantenimiento anunciado; medir por monitor externo.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Solicitud de salud y uso de servicio; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Objetivo propuesto ≥99,5% mensual, excluyendo mantenimiento anunciado; medir por monitor externo» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** Disponibilidad (%) = (tiempo total − indisponibilidad no planificada) / tiempo total × 100.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Sondas sintéticas y reporte mensual de SLI/SLO», **Then** la métrica satisface «Objetivo propuesto ≥99,5% mensual, excluyendo mantenimiento anunciado; medir por monitor externo».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-003-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-003-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-003-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-003-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Interrupción de acceso y pérdida de confianza.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-004 — Diseño Responsive

- **Módulo:** Interfaz.
- **Objetivo:** Permitir uso sin pérdida funcional en móvil, tableta y escritorio.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Usuario final.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RF-001–RF-042, RNF-009, RNF-010.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Renderizado y uso en viewport soportado». 2. El verificador ejecuta el método «Pruebas visuales y funcionales en viewports representativos». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Anchos de 320 px a 1920 px; sin desplazamiento horizontal en flujos principales; controles táctiles ≥44×44 CSS px». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Anchos de 320 px a 1920 px; sin desplazamiento horizontal en flujos principales; controles táctiles ≥44×44 CSS px.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Renderizado y uso en viewport soportado; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Anchos de 320 px a 1920 px; sin desplazamiento horizontal en flujos principales; controles táctiles ≥44×44 CSS px» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Pruebas visuales y funcionales en viewports representativos», **Then** la métrica satisface «Anchos de 320 px a 1920 px; sin desplazamiento horizontal en flujos principales; controles táctiles ≥44×44 CSS px».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-004-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-004-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-004-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-004-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Controles ocultos o errores en pantallas pequeñas.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-005 — Compatibilidad con Chrome

- **Módulo:** Compatibilidad.
- **Objetivo:** Mantener los flujos críticos operables en Google Chrome.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Usuario final y navegador objetivo.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Media.
- **Dependencias:** RNF-004, RNF-008.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Ejecución de flujo en navegador soportado». 2. El verificador ejecuta el método «Suite de smoke tests automatizados y prueba manual de liberación». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Últimas dos versiones estables al momento de cada release; sin errores bloqueantes JS». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Últimas dos versiones estables al momento de cada release; sin errores bloqueantes JS.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Ejecución de flujo en navegador soportado; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Últimas dos versiones estables al momento de cada release; sin errores bloqueantes JS» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Suite de smoke tests automatizados y prueba manual de liberación», **Then** la métrica satisface «Últimas dos versiones estables al momento de cada release; sin errores bloqueantes JS».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-005-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-005-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-005-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-005-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Dependencia de API exclusiva de un navegador.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-006 — Compatibilidad con Edge

- **Módulo:** Compatibilidad.
- **Objetivo:** Mantener los flujos críticos operables en Microsoft Edge.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Usuario final y navegador objetivo.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Media.
- **Dependencias:** RNF-004, RNF-008.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Ejecución de flujo en navegador soportado». 2. El verificador ejecuta el método «Smoke tests multiplataforma». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Últimas dos versiones estables; login, formularios, gráficos y exportación operativos». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Últimas dos versiones estables; login, formularios, gráficos y exportación operativos.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Ejecución de flujo en navegador soportado; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Últimas dos versiones estables; login, formularios, gráficos y exportación operativos» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Smoke tests multiplataforma», **Then** la métrica satisface «Últimas dos versiones estables; login, formularios, gráficos y exportación operativos».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-006-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-006-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-006-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-006-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Diferencias de motor o descarga de archivos.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-007 — Compatibilidad con Firefox

- **Módulo:** Compatibilidad.
- **Objetivo:** Mantener los flujos críticos operables en Mozilla Firefox.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Usuario final y navegador objetivo.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Media.
- **Dependencias:** RNF-004, RNF-008.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Ejecución de flujo en navegador soportado». 2. El verificador ejecuta el método «Smoke tests y revisión de consola/red». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Últimas dos versiones estables; sin errores bloqueantes y con degradación documentada cuando falte API». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Últimas dos versiones estables; sin errores bloqueantes y con degradación documentada cuando falte API.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Ejecución de flujo en navegador soportado; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Últimas dos versiones estables; sin errores bloqueantes y con degradación documentada cuando falte API» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Smoke tests y revisión de consola/red», **Then** la métrica satisface «Últimas dos versiones estables; sin errores bloqueantes y con degradación documentada cuando falte API».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-007-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-007-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-007-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-007-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Incompatibilidad de CSS, gráficos o módulos ES.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-008 — Tiempo de Respuesta

- **Módulo:** Rendimiento.
- **Objetivo:** Responder con latencia que mantenga fluidos los flujos habituales.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RF-008, RF-014, RF-023–RF-028, RNF-011.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Carga definida y operación representativa». 2. El verificador ejecuta el método «Prueba de carga reproducible y métricas de servidor/APM». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo propuesto: percentil 95 ≤2 s para consultas comunes y ≤3 s para agregados mensuales con 100 usuarios concurrentes; excluir red cliente». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Objetivo propuesto: percentil 95 ≤2 s para consultas comunes y ≤3 s para agregados mensuales con 100 usuarios concurrentes; excluir red cliente.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Carga definida y operación representativa; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Objetivo propuesto: percentil 95 ≤2 s para consultas comunes y ≤3 s para agregados mensuales con 100 usuarios concurrentes; excluir red cliente» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** Latencia p95 = percentil 95 de duración de solicitudes medidas; objetivo p95 ≤2 s en consultas comunes y ≤3 s en reporte mensual bajo carga acordada.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Prueba de carga reproducible y métricas de servidor/APM», **Then** la métrica satisface «Objetivo propuesto: percentil 95 ≤2 s para consultas comunes y ≤3 s para agregados mensuales con 100 usuarios concurrentes; excluir red cliente».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-008-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-008-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-008-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-008-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Degradación a medida que crecen los movimientos.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-009 — Usabilidad

- **Módulo:** Experiencia.
- **Objetivo:** Permitir completar tareas primarias con lenguaje comprensible, feedback y prevención de errores.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Usuario final.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RF-001, RF-004, RF-011, RF-017, RNF-004.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Participante representativo completa tareas». 2. El verificador ejecuta el método «Pruebas moderadas de usabilidad y encuesta por versión». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «≥90% de participantes del test completan registro de movimiento y meta sin ayuda; SUS objetivo ≥75 como propuesta». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: ≥90% de participantes del test completan registro de movimiento y meta sin ayuda; SUS objetivo ≥75 como propuesta.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Participante representativo completa tareas; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «≥90% de participantes del test completan registro de movimiento y meta sin ayuda; SUS objetivo ≥75 como propuesta» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** Éxito de tarea (%) = tareas completadas sin asistencia / tareas intentadas × 100.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Pruebas moderadas de usabilidad y encuesta por versión», **Then** la métrica satisface «≥90% de participantes del test completan registro de movimiento y meta sin ayuda; SUS objetivo ≥75 como propuesta».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-009-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-009-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-009-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-009-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Errores de entrada o abandono por ambigüedad.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-010 — Accesibilidad WCAG

- **Módulo:** Accesibilidad.
- **Objetivo:** Hacer que vistas y controles puedan utilizarse con tecnologías de asistencia.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Usuario final.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RF-001–RF-042, RNF-004, RNF-009.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Auditoría de interfaz y tareas con teclado/lector». 2. El verificador ejecuta el método «Auditoría automatizada más revisión manual teclado, lector, contraste y foco». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo WCAG 2.2 nivel AA; cero defectos críticos conocidos en páginas principales». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Objetivo WCAG 2.2 nivel AA; cero defectos críticos conocidos en páginas principales.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Auditoría de interfaz y tareas con teclado/lector; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Objetivo WCAG 2.2 nivel AA; cero defectos críticos conocidos en páginas principales» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Auditoría automatizada más revisión manual teclado, lector, contraste y foco», **Then** la métrica satisface «Objetivo WCAG 2.2 nivel AA; cero defectos críticos conocidos en páginas principales».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-010-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-010-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-010-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-010-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Exclusión de personas con discapacidad y riesgo de conformidad.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-011 — Escalabilidad

- **Módulo:** Arquitectura/operación.
- **Objetivo:** Permitir incremento de usuarios y volumen sin degradación desproporcionada.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Media.
- **Dependencias:** RNF-008, RNF-015, RNF-016.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Aumento de carga, usuarios y datos históricos». 2. El verificador ejecuta el método «Prueba de carga y revisión de índices/consultas; recalibrar con demanda real». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Diseño objetivo para 10.000 cuentas registradas, 100 concurrentes iniciales y crecimiento horizontal de capa sin cambio de dominio». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Diseño objetivo para 10.000 cuentas registradas, 100 concurrentes iniciales y crecimiento horizontal de capa sin cambio de dominio.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Aumento de carga, usuarios y datos históricos; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Diseño objetivo para 10.000 cuentas registradas, 100 concurrentes iniciales y crecimiento horizontal de capa sin cambio de dominio» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** Throughput = solicitudes completadas / unidad de tiempo; error (%) = errores / solicitudes totales × 100.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Prueba de carga y revisión de índices/consultas; recalibrar con demanda real», **Then** la métrica satisface «Diseño objetivo para 10.000 cuentas registradas, 100 concurrentes iniciales y crecimiento horizontal de capa sin cambio de dominio».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-011-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-011-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-011-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-011-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Cuellos de botella y rediseño costoso.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-012 — Mantenibilidad

- **Módulo:** Ingeniería.
- **Objetivo:** Facilitar modificación localizada, comprensión y revisión del sistema.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Media.
- **Dependencias:** RNF-015, RF-001–RF-042.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Cambio evolutivo por desarrollador». 2. El verificador ejecuta el método «Revisión de arquitectura, calidad estática y tiempo de cambio representativo». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Módulos con responsabilidad única; reglas de dominio desacopladas de UI/DB; documentación/API actualizada en cambio». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Módulos con responsabilidad única; reglas de dominio desacopladas de UI/DB; documentación/API actualizada en cambio.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Cambio evolutivo por desarrollador; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Módulos con responsabilidad única; reglas de dominio desacopladas de UI/DB; documentación/API actualizada en cambio» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Revisión de arquitectura, calidad estática y tiempo de cambio representativo», **Then** la métrica satisface «Módulos con responsabilidad única; reglas de dominio desacopladas de UI/DB; documentación/API actualizada en cambio».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-012-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-012-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-012-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-012-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Acoplamiento alto impide evolución segura.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-013 — Integridad de Datos

- **Módulo:** Datos.
- **Objetivo:** Conservar exactitud, consistencia y atomicidad de registros financieros.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RF-004–RF-030, RNF-016.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Escritura, edición, eliminación o fallo a mitad de operación». 2. El verificador ejecuta el método «Pruebas transaccionales, reconciliación de agregados e inyección de fallos». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «0 escrituras parciales; dinero en DECIMAL; persistencia y respuesta coherentes; operaciones repetidas controladas». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: 0 escrituras parciales; dinero en DECIMAL; persistencia y respuesta coherentes; operaciones repetidas controladas.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Escritura, edición, eliminación o fallo a mitad de operación; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «0 escrituras parciales; dinero en DECIMAL; persistencia y respuesta coherentes; operaciones repetidas controladas» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Pruebas transaccionales, reconciliación de agregados e inyección de fallos», **Then** la métrica satisface «0 escrituras parciales; dinero en DECIMAL; persistencia y respuesta coherentes; operaciones repetidas controladas».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-013-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-013-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-013-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-013-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Balance/reportes no coinciden con libro transaccional.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-014 — Respaldo de Información

- **Módulo:** Continuidad.
- **Objetivo:** Recuperar información ante error operativo, corrupción o pérdida de infraestructura.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RNF-003, RNF-013, RNF-018.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Ejecución programada y simulacro de restauración». 2. El verificador ejecuta el método «Evidencia de backup y simulacro con medición RPO/RTO». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Objetivo propuesto: copia diaria cifrada, RPO ≤24 h y RTO ≤8 h; verificar restauración trimestral». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Objetivo propuesto: copia diaria cifrada, RPO ≤24 h y RTO ≤8 h; verificar restauración trimestral.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Ejecución programada y simulacro de restauración; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Objetivo propuesto: copia diaria cifrada, RPO ≤24 h y RTO ≤8 h; verificar restauración trimestral» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** RPO = instante del incidente − instante de último dato recuperable; RTO = instante de restauración − inicio de incidente.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Evidencia de backup y simulacro con medición RPO/RTO», **Then** la métrica satisface «Objetivo propuesto: copia diaria cifrada, RPO ≤24 h y RTO ≤8 h; verificar restauración trimestral».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-014-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-014-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-014-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-014-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Pérdida permanente o restauración incompleta.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-015 — Arquitectura Modular

- **Módulo:** Arquitectura.
- **Objetivo:** Aislar responsabilidades para permitir desarrollo y despliegue evolutivo.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RNF-012, RF-001–RF-042.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Construcción, cambio o revisión de módulo». 2. El verificador ejecuta el método «Revisión de dependencias y prueba de sustitución de adaptadores». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Capas de presentación, aplicación/dominio y persistencia; dependencias dirigidas hacia dominio; módulos funcionales aislados». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Capas de presentación, aplicación/dominio y persistencia; dependencias dirigidas hacia dominio; módulos funcionales aislados.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Construcción, cambio o revisión de módulo; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Capas de presentación, aplicación/dominio y persistencia; dependencias dirigidas hacia dominio; módulos funcionales aislados» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Revisión de dependencias y prueba de sustitución de adaptadores», **Then** la métrica satisface «Capas de presentación, aplicación/dominio y persistencia; dependencias dirigidas hacia dominio; módulos funcionales aislados».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-015-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-015-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-015-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-015-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Código monolítico y regresiones transversales.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-016 — Integridad Referencial

- **Módulo:** Base de datos.
- **Objetivo:** Evitar relaciones huérfanas e inconsistentes entre entidades.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RF-004–RF-039, RNF-013.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Alta/actualización/borrado relacional». 2. El verificador ejecuta el método «Inspección de esquema y pruebas de violación relacional». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «100% de FK activas; acciones ON DELETE definidas explícitamente; CHECK/UNIQUE/NOT NULL implementados». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: 100% de FK activas; acciones ON DELETE definidas explícitamente; CHECK/UNIQUE/NOT NULL implementados.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Alta/actualización/borrado relacional; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «100% de FK activas; acciones ON DELETE definidas explícitamente; CHECK/UNIQUE/NOT NULL implementados» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Inspección de esquema y pruebas de violación relacional», **Then** la métrica satisface «100% de FK activas; acciones ON DELETE definidas explícitamente; CHECK/UNIQUE/NOT NULL implementados».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-016-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-016-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-016-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-016-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Pérdida de asociación propietario/categoría.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-017 — Cumplimiento de 3FN

- **Módulo:** Modelado de datos.
- **Objetivo:** Reducir redundancia y anomalías de actualización en datos operativos.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Media.
- **Dependencias:** RNF-016, RF-001–RF-039.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Revisión del esquema relacional». 2. El verificador ejecuta el método «Revisión de dependencias funcionales y anomalías CRUD». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Tablas de transacciones en 3FN documentada; datos agregados calculables; excepciones justificadas». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Tablas de transacciones en 3FN documentada; datos agregados calculables; excepciones justificadas.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Revisión del esquema relacional; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Tablas de transacciones en 3FN documentada; datos agregados calculables; excepciones justificadas» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Revisión de dependencias funcionales y anomalías CRUD», **Then** la métrica satisface «Tablas de transacciones en 3FN documentada; datos agregados calculables; excepciones justificadas».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-017-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-017-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-017-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-017-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Duplicación inconsistente de roles/categorías y hechos.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-018 — Registro de Auditoría

- **Módulo:** Seguridad/Gobernanza.
- **Objetivo:** Mantener evidencia atribuible de operaciones administrativas y financieras críticas.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RF-006, RF-007, RF-020, RF-034–RF-039, RNF-020.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Evento de creación, modificación, eliminación o acción privilegiada». 2. El verificador ejecuta el método «Comparar acciones de prueba con eventos persistidos y revisar inmutabilidad/permisos». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «100% de operaciones críticas generan actor, fecha UTC, acción, entidad y resultado; sin secretos en detalle; retención propuesta 12 meses». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: 100% de operaciones críticas generan actor, fecha UTC, acción, entidad y resultado; sin secretos en detalle; retención propuesta 12 meses.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Evento de creación, modificación, eliminación o acción privilegiada; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «100% de operaciones críticas generan actor, fecha UTC, acción, entidad y resultado; sin secretos en detalle; retención propuesta 12 meses» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Comparar acciones de prueba con eventos persistidos y revisar inmutabilidad/permisos», **Then** la métrica satisface «100% de operaciones críticas generan actor, fecha UTC, acción, entidad y resultado; sin secretos en detalle; retención propuesta 12 meses».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-018-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-018-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-018-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-018-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Repudio de operaciones o registro de datos sensibles.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-019 — Gestión de Errores

- **Módulo:** Operación/UX.
- **Objetivo:** Proporcionar errores seguros, consistentes y accionables sin filtrar detalles internos.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Alta.
- **Dependencias:** RF-001–RF-042, RNF-003, RNF-020.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Validación, falla técnica o dependencia no disponible». 2. El verificador ejecuta el método «Pruebas de errores funcionales e inyección de fallas». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Toda falla controlada devuelve código correlacionable y mensaje comprensible; sin stack trace/SQL en cliente; logs con correlation ID». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Toda falla controlada devuelve código correlacionable y mensaje comprensible; sin stack trace/SQL en cliente; logs con correlation ID.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Validación, falla técnica o dependencia no disponible; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Toda falla controlada devuelve código correlacionable y mensaje comprensible; sin stack trace/SQL en cliente; logs con correlation ID» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Pruebas de errores funcionales e inyección de fallas», **Then** la métrica satisface «Toda falla controlada devuelve código correlacionable y mensaje comprensible; sin stack trace/SQL en cliente; logs con correlation ID».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-019-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-019-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-019-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-019-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Exposición técnica o usuario sin recuperación.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

---

### RNF-020 — Registro de Eventos

- **Módulo:** Observabilidad.
- **Objetivo:** Producir telemetría útil para operación, diagnóstico y métricas sin registrar información financiera sensible.
- **Descripción detallada:** FinanSmart deberá satisfacer este atributo de calidad en los componentes, flujos y entornos descritos. La propiedad deberá observarse con el método de verificación indicado, en una configuración reproducible y con evidencia versionada. Si el atributo no se cumple, el responsable deberá registrar la desviación, el impacto y la decisión de aceptación o corrección; no se considerará cumplido por una declaración subjetiva.
- **Actor principal:** Sistema FinanSmart / equipo de operación.
- **Actores secundarios:** Servicio de aplicación; infraestructura; responsable técnico/QA; herramientas de monitoreo o auditoría pertinentes.
- **Prioridad:** Media.
- **Dependencias:** RNF-003, RNF-008, RNF-018, RNF-019.
- **Precondiciones:** Entorno identificado y configurado; versión del sistema y datos de prueba controlados; criterio de medición accesible; políticas y límites aquí propuestos revisados por patrocinador/arquitecto.
- **Flujo principal:** 1. Se presenta el escenario «Eventos de aplicación, acceso y rendimiento». 2. El verificador ejecuta el método «Inspección de logs, prueba de redacción y consulta de métricas». 3. Se captura la métrica, versión, entorno, muestra y resultado. 4. Se compara con el umbral «Eventos estructurados con fecha UTC, nivel, servicio y correlation ID; redacción de datos personales; retención configurable». 5. Se conserva evidencia trazable al release.
- **Flujos alternativos:** A1. Si el escenario no resulta aplicable al release, documentar exclusión y justificación aprobada. A2. Si la medición tiene variabilidad, repetir con muestra suficiente, informar distribución/percentil y conservar resultados, sin elegir únicamente la mejor corrida. A3. Si el interesado modifica el umbral, registrar nueva versión del requisito y evaluar impacto en arquitectura, alcance y pruebas.
- **Flujos de excepción:** E1. Si el instrumento o entorno falla, marcar ejecución inconclusa, no como aprobada. E2. Si se detecta incumplimiento, abrir defecto vinculado al requisito, preservar evidencia y bloquear aceptación del componente afectado según severidad. E3. Si hay conflicto entre seguridad, privacidad o rendimiento, escalar decisión a responsable designado; no reducir controles sin aprobación documentada.
- **Postcondiciones:** Existe un resultado reproducible (aprobado, fallido, inconcluso o excepción aprobada), artefactos de evidencia, responsable y vínculo a versión. El sistema no deberá reportarse conforme si las mediciones no sustentan el criterio.
- **Reglas de negocio asociadas:**
  1. Criterio cuantitativo: Eventos estructurados con fecha UTC, nivel, servicio y correlation ID; redacción de datos personales; retención configurable.
  2. El requisito aplica a todas las superficies y servicios que participen en el escenario, no solo a la pantalla visible.
  3. Las excepciones deben tener propietario, alcance, vencimiento y aceptación explícitos; no se convierten en reglas implícitas.
- **Datos de entrada:** Eventos de aplicación, acceso y rendimiento; versión/build; configuración de entorno; tamaño de muestra; condiciones de red/carga; fecha de medición.
- **Datos de salida:** métrica verificable «Eventos estructurados con fecha UTC, nivel, servicio y correlation ID; redacción de datos personales; retención configurable» y evidencia de cumplimiento/incumplimiento; informe de verificación, evidencia y defectos vinculados.
- **Restricciones:** La prueba no utilizará datos reales sensibles salvo autorización y anonimización; considerar variabilidad de infraestructura; conservar versiones de herramientas; los umbrales calificados como propuestos no son compromisos contractuales hasta su aprobación.
- **Fórmulas matemáticas:** No aplica fórmula de dominio; la propiedad se determina por umbral, inspección o método de verificación declarado.
- **Criterios de aceptación:**
  1. **Given** el entorno, build y muestra de medición acordados, **When** se ejecuta «Inspección de logs, prueba de redacción y consulta de métricas», **Then** la métrica satisface «Eventos estructurados con fecha UTC, nivel, servicio y correlation ID; redacción de datos personales; retención configurable».
  2. **Given** una medición reproducible que excede o incumple el umbral, **When** se evalúa el release, **Then** el resultado se marca fallido y se registra defecto con evidencia.
  3. **Given** una prueba no ejecutable por fallo del instrumento o ambiente, **When** se genera el informe, **Then** queda inconclusa y no se cuenta como aprobación.
  4. **Given** un umbral todavía no ratificado, **When** se aprueba la línea base, **Then** el propietario del requisito documenta el valor final, racional y fecha de vigencia.
- **Casos de prueba asociados:**
  1. **CP-020-01:** Medición nominal en entorno de referencia; comparar con el umbral.
  2. **CP-020-02:** Condición límite/carga adversa o violación de seguridad; verificar detección, protección y evidencia.
  3. **CP-020-03:** Variación del entorno/navegador/dispositivo; verificar comportamiento dentro del alcance acordado.
  4. **CP-020-04:** Fallo del mecanismo de medición o dependencia; verificar estado inconcluso, alerta y trazabilidad.
- **Riesgos asociados:** Falta de diagnóstico o fuga de información en logs.
- **Observaciones técnicas:** Instrumentar con métricas/logs sin capturar secretos; guardar resultados como artefactos de CI o acta QA; revisar umbrales por carga y evolución del producto. Las métricas propuestas requieren validación de interesados y presupuesto de infraestructura.

## 5. Trazabilidad

| Atributo | Requisitos relacionados | Evidencia primaria |
|---|---|---|
| Seguridad y privacidad | RNF-001, RNF-002, RNF-018, RNF-020 | pruebas de autorización, revisión de hash, auditoría y logs |
| Rendimiento y continuidad | RNF-003, RNF-008, RNF-011, RNF-014, RNF-019 | monitoreo, carga, backup y simulacros de recuperación |
| Experiencia y compatibilidad | RNF-004–RNF-010 | pruebas responsive, navegadores, usabilidad y auditoría WCAG |
| Arquitectura y datos | RNF-012, RNF-013, RNF-015–RNF-017 | revisión de diseño, integridad transaccional y esquema SQL |

## 6. Control de línea base

Antes de declarar el SRS aprobado: ratificar todos los umbrales propuestos; identificar propietario de cada RNF; asignar evidencia/ambiente y frecuencia; documentar excepciones; revisar impactos de cambios en requisitos funcionales, diseño, DER, casos de uso y plan de pruebas.

