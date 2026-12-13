# Conclusiones del proyecto FinanSmart

**Versión:** 1.0 · **Alcance:** implementación funcional del sistema descrito en la línea base documental

## 1. Introducción

Este documento presenta las conclusiones del desarrollo de FinanSmart, contrastando la implementación real del sistema con la problemática, los requisitos, las reglas de negocio, los casos de uso, el modelo UML, el DER, la normalización y el diccionario de datos aprobados. Las conclusiones se limitan a capacidades efectivamente implementadas y verificadas; no constituyen una certificación de cumplimiento formal de cada requisito.

## 2. Arquitectura implementada

La solución se materializó con la arquitectura en capas prevista por los requisitos no funcionales (RNF-012, RNF-015):

- **Frontend:** aplicación web estática en HTML5, CSS3 y JavaScript (módulos ES), organizada por módulos funcionales (`src/features/`), con servicios de cliente en `src/core/services/` y un cliente HTTP único (`src/core/utils/apiClient.js`) que gestiona el token de sesión, los encabezados `Authorization` y el manejo de errores 401/403.
- **Backend:** API REST en Java 17 con Spring Boot 3.5.16, Spring MVC, Spring Data JPA/Hibernate 6.6, Bean Validation y Spring Security. La configuración reside en `src/main/java/com/finansmart/` con separación en `controller`, `service`, `repository`, `entity`, `dto`, `security`, `exception` y `config`.
- **Persistencia:** MySQL 8.0 a través del pool HikariCP, con el esquema de `database/schema.sql`, datos semilla en `database/inserts.sql`, vistas (`v_balance_usuario`, `v_gastos_categoria_mes`, `v_progreso_metas`), triggers de integridad y procedimientos almacenados (`sp_resumen_usuario`, `sp_aportar_meta`).

La comunicación frontend ↔ API se realiza por JSON sobre HTTP, con sesiones portadoras (`Bearer`) y CORS restringido a los orígenes configurados.

## 3. Funcionalidades implementadas

### 3.1 Identidad y sesiones (RF-001 a RF-003)

- Registro de usuario con correo normalizado, contraseña hasheada con BCrypt (RNF-002) y rol `usuario` asignado por el servidor.
- Inicio de sesión con emisión de token aleatorio de 32 bytes; en base de datos solo se conserva el digest SHA-256 (`SESIONES.token_digest`), nunca el token en claro.
- Cierre de sesión mediante revocación (`revocada_en`) y expiración por TTL configurable (`finansmart.session.ttl`, 12 h por defecto).
- Consulta del usuario autenticado (`/api/auth/me`, `/api/users/me`) y actualización de perfil (`PATCH /api/users/me`).

### 3.2 Movimientos financieros (RF-004 a RF-010)

- Registro, edición y eliminación de ingresos y gastos en COP con fecha, categoría, descripción y monto.
- Validación de que la categoría sea activa y de que su `tipo_movimiento` coincida con el tipo del movimiento; la restricción se refuerza en base de datos con la FK compuesta `(categoria_id, tipo)` y triggers.
- Consulta de historial con filtros por rango de fechas, tipo y categoría, más búsqueda por texto en el frontend.
- Aislamiento por propietario: cada operación se resuelve con el `usuario_id` del principal autenticado, nunca desde un identificador enviado por el cliente.

### 3.3 Presupuestos (RF-011 a RF-016)

- CRUD de presupuestos por usuario, categoría de gasto y ventana `[periodo_inicio, periodo_fin_exclusivo)` con granularidad.
- Cálculo del consumo como suma de gastos del mismo usuario/categoría dentro del periodo; estados derivados `OK`, `ALERTA` (≥80 %) y `EXCEDIDO` (≥100 %) según la regla presupuestaria documentada.
- Validaciones de periodo válido y categoría de gasto, reforzadas por trigger en base de datos.

### 3.4 Metas de ahorro (RF-017 a RF-022)

- CRUD de metas con objetivo en COP y fecha objetivo; la eliminación marca el estado `ELIMINADA` preservando el historial.
- Aportes registrados mediante el procedimiento `sp_aportar_meta`, que valida propiedad y estado `ACTIVA` de la meta.
- El ahorro se deriva de `SUM(APORTES_META.monto_cop)`, sin saldo duplicado en `METAS`, conforme al DER; la vista `v_progreso_metas` expone el avance.
- El frontend calcula el porcentaje de avance y el aporte mensual sugerido a partir del objetivo, lo ahorrado y los meses restantes.

### 3.5 Reportes (RF-023 a RF-030)

- Resumen financiero por rango de fechas mediante `sp_resumen_usuario`: ingresos, gastos, balance y tasa de ahorro.
- Generación de snapshots inmutables en `REPORTES` con desglose por categoría (`REPORTE_GASTOS_CATEGORIA`) y series mensuales (`REPORTE_SERIES`), respetando los `CHECK` de conciliación (`balance = ingresos − gastos`, tasa calculada).
- Visualización de gastos por categoría y tendencia de seis meses en el frontend, y exportación CSV del resumen (`/api/reportes/exportar`).

### 3.6 Educación financiera y recomendaciones (RF-031 a RF-033)

- Consulta de cursos y consejos publicados, con vigencia y estado de publicación controlados por el administrador; los borradores no se exponen públicamente.
- Endpoint de recomendaciones por usuario (`/api/recomendaciones`) que devuelve las recomendaciones persistidas con sus evidencias escalares.

### 3.7 Administración (RF-034 a RF-039)

- Gestión de usuarios: listado, consulta, cambio de rol y activación/desactivación de cuentas, con registro de auditoría de las acciones (`CAMBIAR_ROL`, `ACTIVAR`, `DESACTIVAR`).
- Gestión de categorías, cursos y consejos con auditoría de creación, actualización y eliminación.
- Consulta de auditoría (`/api/admin/auditoria`) y estadísticas globales (`/api/admin/estadisticas`).
- La eliminación de usuario se implementa como desactivación de cuenta, preservando la integridad referencial exigida por el DER.

### 3.8 Módulo Génesis (RF-040 a RF-042)

- `GET /api/genesis/documentos` expone el catálogo documental del proyecto y el frontend `genesis.html` ofrece un visor de la documentación con renderizado Markdown y diagramas Mermaid.

## 4. Seguridad implementada

- Autenticación stateless con tokens Bearer validados contra `SESIONES` en cada petición (`BearerSessionFilter`), verificando vigencia, revocación, estado `ACTIVA` de la cuenta y rol activo.
- Contraseñas con BCrypt; tokens con digest SHA-256; ningún secreto se almacena ni se registra en auditoría.
- Autorización por rol con `@PreAuthorize("hasRole('ADMINISTRADOR')")` en todos los endpoints administrativos; el rol `usuario` queda restringido a sus módulos, verificado con respuestas 403.
- Validación de entradas con Bean Validation en los DTOs y normalización de errores a un formato `ErrorResponse` uniforme (400, 401, 403, 404, 409, 500).
- CORS limitado a orígenes configurables y CSRF deshabilitado de forma coherente con una API Bearer stateless.

## 5. Base de datos

- Las 24 tablas de `database/schema.sql` implementan el DER aprobado: PK simples y compuestas (`@IdClass`), FKs con `ON DELETE RESTRICT`, unicidades (`correo_normalizado`, `token_digest`, claves candidatas), `CHECK` de importes, periodos, balances y vocabularios.
- Hibernate `ddl-auto=validate` confirma en cada arranque que las entidades JPA coinciden con el esquema físico.
- La evaluación de normalización documenta que el modelo cumple 1FN y 2FN en todas las relaciones; las dos excepciones 3FN reconocidas en `Normalizacion.md` (`MOVIMIENTOS.tipo` determinado por la categoría y los calculados `balance_cop`/`tasa_ahorro` del snapshot) se conservan deliberadamente como atributos del modelo aprobado, con su integridad garantizada por constraints y por la generación transaccional del snapshot.

## 6. Integración verificada

- Compilación y arranque correctos con `mvn spring-boot:run` (JDK 17).
- Conexión a MySQL 8.0 mediante HikariCP con credenciales por variables de entorno.
- Flujo completo probado: registro/login/logout, CRUD de movimientos con triggers, aportes a metas vía procedimiento, presupuestos con estados, snapshots de reportes, exportación CSV y separación de roles (200 para usuario en sus módulos, 403 en administración).

## 7. Limitaciones y trabajo pendiente

- **Generación de recomendaciones:** el endpoint de consulta está implementado, pero no existe aún el motor que genere recomendaciones a partir de reglas sobre los datos del usuario (RN-033); la tabla permanece disponible para persistirlas.
- **Edición de perfil en frontend:** `PATCH /api/users/me` está disponible en la API, pero la interfaz aún no expone un formulario de edición de perfil.
- **Catálogo de permisos:** `PERMISOS` y `ROLES_PERMISOS` existen conforme al DER, pero la autorización efectiva se resuelve por nombre de rol; la materialización de permisos granulares queda como extensión futura.
- **Cobertura de RNF de calidad** (rendimiento bajo carga, respaldo/restauración, pruebas formales de accesibilidad WCAG y compatibilidad de navegadores) requiere validación con entornos y herramientas de prueba dedicados.

## 8. Conclusión

FinanSmart cumple el objetivo planteado en la problemática: centraliza en un solo sistema el registro de movimientos en COP, la planificación presupuestaria con estados derivados, el seguimiento de metas a partir de aportes, los reportes agregados con exportación, los contenidos de educación financiera y la administración por roles. La solución respeta la trazabilidad documental → DER → esquema → entidades → servicios → controladores → frontend, aplica seguridad de autenticación y autorización en servidor, y mantiene la integridad de los datos en MySQL mediante claves, restricciones y reglas de negocio en base de datos. Las limitaciones identificadas son acotadas y no comprometen la funcionalidad central entregada.
