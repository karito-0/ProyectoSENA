# Interacción de la Aplicación

**Versión:** 2.0 · **Estado:** Manual de pantallas · **Fuente:** análisis del código fuente real del proyecto

## Introducción

FinanSmart es una aplicación web de página única por módulo: cada pantalla funcional es un archivo HTML independiente navegado mediante enlaces relativos (`href`) y redirecciones JavaScript (`location.href`). No existe un enrutador SPA; la navegación es tradicional por documentos.

El sistema distingue tres niveles de acceso:

- **Visitante:** página de aterrizaje (`index.html`), inicio de sesión, registro y visor de documentación Génesis.
- **Usuario:** panel personal con seis módulos (Resumen, Movimientos, Presupuestos, Metas, Reportes, Aprendizaje) más Génesis.
- **Administrador:** panel único (`admin.html`) organizado en seis secciones por anclas de URL (`#usuarios`, `#estadisticas`, `#categorias`, `#cursos`, `#consejos`, `#auditoria`).

Todas las pantallas protegidas validan la sesión en el cliente (`auth.currentUser()`); sin sesión redirigen a `login.html`. La autorización real se refuerza en el backend con tokens Bearer y `@PreAuthorize` por rol.

## Flujo de Autenticación

```
                    ┌──────────────┐
                    │  index.html  │  (página pública)
                    │   Landing    │
                    └──────┬───────┘
              ┌────────────┼────────────────┐
              ▼            ▼                ▼
     ┌─────────────┐ ┌─────────────┐ ┌──────────────┐
     │ login.html  │ │register.html│ │genesis.html  │
     │  (público)  │ │  (público)  │ │  (público)   │
     └──────┬──────┘ └──────┬──────┘ └──────────────┘
            │               │
            │ login OK      │ registro OK
            │ (auth.js)     │ (auth.js)
            ▼               ▼
     rol = administrador? ──┤
       │          │         │
       ▼          ▼         ▼
 admin.html  dashboard.html  (siempre usuario
                              nuevo → dashboard)
```

- **Login**: si el rol devuelto es `administrador` redirige a `../administrador/admin.html`; cualquier otro rol a `../usuario/dashboard.html` (`auth.js`).
- **Registro**: tras crear la cuenta se inicia sesión automáticamente y se redirige siempre a `../usuario/dashboard.html`; el rol asignado es siempre `usuario`.

## Navegación del Usuario

El panel de usuario comparte un sidebar idéntico en las seis pantallas de módulo. La entrada es siempre el Resumen; desde él se accede a cada módulo:

```
Resumen (dashboard.html)
├── Movimientos   (../movimientos/movimientos.html)
├── Presupuestos  (../presupuestos/presupuestos.html)
├── Metas         (../metas/metas.html)
├── Reportes      (../reportes/reportes.html)
├── Aprendizaje   (../aprendizaje/aprendizaje.html)
└── Génesis       (../genesis/genesis.html)   ← acceso secundario en el sidebar
```

## Navegación del Administrador

El panel administrativo es una única página con secciones conmutadas por hash de URL:

```
Panel Administrativo (admin.html)
├── Usuarios        → admin.html#usuarios      (sección por defecto)
├── Estadísticas    → admin.html#estadisticas
├── Categorías      → admin.html#categorias
├── Cursos          → admin.html#cursos
├── Consejos        → admin.html#consejos
├── Auditoría       → admin.html#auditoria
└── Resumen usuario → ../usuario/dashboard.html
```

## Manual de Pantallas

### Pública

#### Landing

- **Archivo:** `index.html`
- **Propósito:** página de presentación del producto y punto de entrada de conversión.
- **Accesos de entrada:** acceso directo a la raíz del sitio; marca FinanSmart desde Login, Registro y Génesis.
- **Accesos de salida:** `login.html` ("Iniciar sesión"), `register.html` ("Crear una cuenta"), `genesis.html` ("Conoce el proyecto").
- **Funcionalidades disponibles:** secciones informativas del producto (hero, características, llamado a la acción); navegación de marca y botones de acceso.
- **Rol autorizado:** visitante (público).
- **Pantallas relacionadas:** Login, Registro, Génesis.

### Autenticación

#### Login

- **Archivo:** `src/features/auth/login.html`
- **Propósito:** autenticar usuarios registrados y dirigirlos según su rol.
- **Accesos de entrada:** botón "Iniciar sesión" del landing (`index.html`), enlace "Inicia sesión" desde registro, redirección automática cuando una pantalla protegida detecta sesión ausente o expirada.
- **Accesos de salida:** `admin.html` si el rol es `administrador`; `dashboard.html` para el resto de roles; `register.html` ("Regístrate"); `index.html` ("← Volver a FinanSmart"); `login.html` tras cerrar sesión desde cualquier módulo.
- **Funcionalidades disponibles:** formulario de correo y contraseña con validación (`LoginValidator`), mostrar/ocultar contraseña, recordarme (checkbox visual), enlace "¿Olvidaste tu contraseña?" (`href="#"`, sin funcionalidad implementada), tarjeta flotante "Credenciales de demostración" con tres cuentas de prueba y botón "Copiar credenciales" por cuenta.
- **Rol autorizado:** visitante (público).
- **Pantallas relacionadas:** Registro, Dashboard, Panel de Administración, Landing.

#### Registro

- **Archivo:** `src/features/auth/register.html`
- **Propósito:** crear una cuenta nueva con rol `usuario`.
- **Accesos de entrada:** botón "Crear una cuenta" del landing, enlace "Regístrate" desde login.
- **Accesos de salida:** `dashboard.html` tras el registro exitoso (auto-login); `index.html` ("← FinanSmart"); `login.html` ("Inicia sesión").
- **Funcionalidades disponibles:** formulario con nombre, correo, contraseña y confirmación; validación (`RegistroValidator`); creación de cuenta vía `POST /api/auth/register`.
- **Rol autorizado:** visitante (público).
- **Pantallas relacionadas:** Login, Dashboard, Landing.

### Usuario

#### Dashboard (Resumen)

- **Archivo:** `src/features/usuario/dashboard.html` + `dashboard.js`
- **Propósito:** panel principal con el estado financiero del usuario.
- **Accesos de entrada:** redirección post-login/registro, enlace "Resumen" del sidebar en todos los módulos, "Volver al inicio" desde Génesis, "Resumen usuario" desde el panel admin.
- **Accesos de salida:** los seis módulos del sidebar; `admin.html` mediante el enlace "Administración" que `dashboard.js` inyecta solo cuando `rol === 'administrador'`; `login.html` con "Cerrar sesión".
- **Funcionalidades disponibles:** saludo personalizado con el nombre del usuario; tarjetas de balance (ingresos, gastos, metas); sección "Actividad reciente" con movimientos; botón CTA "Registrar movimiento" → `movimientos.html`; enlace "Ver todos" → `movimientos.html`; bloque de consejo con "Aprender más" → `aprendizaje.html`; menú lateral responsive (`data-nav-toggle`).
- **Rol autorizado:** usuario autenticado (cualquier rol).
- **Pantallas relacionadas:** todos los módulos de usuario, Panel de Administración (solo admin), Login.

#### Movimientos

- **Archivo:** `src/features/movimientos/movimientos.html` + `movimientos.js`
- **Propósito:** registrar y consultar ingresos y gastos.
- **Accesos de entrada:** sidebar de cualquier módulo, CTA y "Ver todos" del Dashboard.
- **Accesos de salida:** "Resumen" del sidebar → `dashboard.html`; resto del menú lateral; `login.html` al cerrar sesión.
- **Funcionalidades disponibles:** formulario "Nuevo movimiento" con selector de tipo (Gasto/Ingreso), categoría, monto y fecha; guardado vía `POST /api/movimientos`; historial en tabla con acciones **Editar** y **Eliminar** por fila; filtros dinámicos por tipo, categoría, fecha desde/hasta y botón "Limpiar filtros".
- **Rol autorizado:** usuario autenticado.
- **Pantallas relacionadas:** Dashboard, Presupuestos, Metas, Reportes, Aprendizaje, Génesis.

#### Presupuestos

- **Archivo:** `src/features/presupuestos/presupuestos.html` + `presupuestos.js`
- **Propósito:** definir y seguir presupuestos mensuales por categoría.
- **Accesos de entrada:** sidebar de cualquier módulo.
- **Accesos de salida:** "Resumen" del sidebar → `dashboard.html`; resto del menú lateral; `login.html`.
- **Funcionalidades disponibles:** formulario "Nuevo presupuesto mensual" (categoría, monto límite, periodo); creación vía `POST /api/presupuestos`; lista de presupuestos con etiqueta de periodo, porcentaje de uso y estado (OK/ALERTA/EXCEDIDO); acciones **Editar** y **Eliminar** por fila.
- **Rol autorizado:** usuario autenticado.
- **Pantallas relacionadas:** Dashboard, Movimientos, Metas, Reportes, Aprendizaje, Génesis.

#### Metas

- **Archivo:** `src/features/metas/metas.html` + `metas.js`
- **Propósito:** crear metas de ahorro y registrar aportes.
- **Accesos de entrada:** sidebar de cualquier módulo.
- **Accesos de salida:** "Resumen" del sidebar → `dashboard.html`; resto del menú lateral; `login.html`.
- **Funcionalidades disponibles:** formulario "Nueva meta de ahorro"; creación vía `POST /api/metas`; tarjetas/lista de metas con progreso; acciones por meta: **Registrar ahorro** (aporte), **Ver aportes** (historial), **Editar**, **Eliminar**.
- **Rol autorizado:** usuario autenticado.
- **Pantallas relacionadas:** Dashboard, Movimientos, Presupuestos, Reportes, Aprendizaje, Génesis.

#### Reportes

- **Archivo:** `src/features/reportes/reportes.html` + `reportes.js`
- **Propósito:** consultar y exportar el resumen financiero de un periodo.
- **Accesos de entrada:** sidebar de cualquier módulo.
- **Accesos de salida:** "Resumen" del sidebar → `dashboard.html`; resto del menú lateral; `login.html`.
- **Funcionalidades disponibles:** selector de periodo (desde/hasta, por defecto el mes en curso) y botón "Consultar periodo"; KPIs de ingresos, gastos, balance y tasa de ahorro; panel "Gastos por categoría"; botón "Guardar reporte" (snapshot vía `POST /api/reportes`); botón "Exportar CSV".
- **Rol autorizado:** usuario autenticado.
- **Pantallas relacionadas:** Dashboard, Movimientos, Presupuestos, Metas, Aprendizaje, Génesis.

#### Aprendizaje

- **Archivo:** `src/features/aprendizaje/aprendizaje.html` + `aprendizaje.js`
- **Propósito:** consultar el contenido educativo publicado (cursos, consejos y recomendaciones).
- **Accesos de entrada:** sidebar de cualquier módulo, enlace "Aprender más" del Dashboard.
- **Accesos de salida:** "Resumen" del sidebar → `dashboard.html`; resto del menú lateral; `login.html`.
- **Funcionalidades disponibles:** pestañas de filtro "Todos / Cursos / Consejos / Recomendaciones" (`data-filter`); tarjetas de contenido obtenido de `/api/cursos/publicados`, `/api/consejos/publicados` y `/api/recomendaciones`.
- **Rol autorizado:** usuario autenticado.
- **Pantallas relacionadas:** Dashboard, Génesis, resto de módulos.

#### Génesis

- **Archivo:** `src/features/genesis/genesis.html` + `genesis.js`
- **Propósito:** visor de la documentación académica del proyecto.
- **Accesos de entrada:** enlace "Conoce el proyecto" del landing, enlace "Génesis" del sidebar de usuario, "Volver al inicio" apunta a `dashboard.html`.
- **Accesos de salida:** marca FinanSmart → `index.html`; "← Volver al inicio" → `dashboard.html` (que redirige a login si no hay sesión).
- **Funcionalidades disponibles:** índice lateral con 13 documentos (`Problematica`, `Requisitos`, `RequisitosFuncionales`, `RequisitosNoFuncionales`, `ReglasDeNegocio`, `CasosDeUso`, `UML`, `DER`, `Normalizacion`, `DiccionarioDatos`, `Conclusiones`, `Inst-App`, `Referencias`); visor Markdown con `marked` y renderizado de diagramas Mermaid desde `docs/`.
- **Rol autorizado:** público (visitante y usuario).
- **Pantallas relacionadas:** Landing, Dashboard.

### Administrador

> Las seis secciones residen en una única página `admin.html`; la "navegación" entre ellas es interna por hash y no recarga el documento.

#### Usuarios (`admin.html#usuarios`)

- **Archivo:** `src/features/administrador/admin.html` + `admin.js`
- **Propósito:** administrar las cuentas registradas.
- **Accesos de entrada:** enlace "Administración" inyectado en el sidebar del Dashboard (solo rol `administrador`); login con rol administrador (sección por defecto).
- **Accesos de salida:** "Resumen usuario" del sidebar → `dashboard.html`; `login.html` al cerrar sesión; otras secciones admin por hash.
- **Funcionalidades disponibles:** lista de cuentas con badge de estado (ACTIVA/INACTIVA); cambio de rol mediante `prompt` con los roles activos y `PATCH /api/admin/users/{id}/role`; activación/desactivación con `PATCH /api/admin/users/{id}/active`.
- **Rol autorizado:** administrador.
- **Pantallas relacionadas:** Estadísticas, Auditoría, Resumen de usuario.

#### Estadísticas (`admin.html#estadisticas`)

- **Propósito:** métricas globales de la plataforma.
- **Accesos de entrada/salida:** navegación por hash dentro de `admin.html`; "Resumen usuario" → `dashboard.html`.
- **Funcionalidades disponibles:** cuadrícula de estadísticas globales obtenidas de `GET /api/admin/estadisticas`.
- **Rol autorizado:** administrador.
- **Pantallas relacionadas:** Usuarios, Auditoría.

#### Categorías (`admin.html#categorias`)

- **Propósito:** gestionar las categorías de movimientos.
- **Funcionalidades disponibles:** formulario de creación (nombre, tipo GASTO/INGRESO, color, descripción) vía `POST /api/categorias`; lista de categorías con acciones **Editar** y **Activar/Desactivar**.
- **Rol autorizado:** administrador.
- **Pantallas relacionadas:** Movimientos (las categorías alimentan el formulario de movimientos).

#### Cursos (`admin.html#cursos`)

- **Propósito:** administrar el catálogo de cursos educativos.
- **Funcionalidades disponibles:** formulario de creación (título, descripción, nivel, duración en minutos, URL de contenido) con estado `PUBLICADO` por defecto; lista con acciones **Editar** y **Eliminar** (`DELETE /api/cursos/{id}`).
- **Rol autorizado:** administrador.
- **Pantallas relacionadas:** Aprendizaje (los cursos publicados se consumen ahí).

#### Consejos (`admin.html#consejos`)

- **Propósito:** administrar los consejos financieros.
- **Funcionalidades disponibles:** formulario de creación (título, contenido, tema, vigencia desde/hasta) con estado `PUBLICADO`; lista con acciones **Editar** y **Eliminar** (`DELETE /api/consejos/{id}`).
- **Rol autorizado:** administrador.
- **Pantallas relacionadas:** Aprendizaje, Dashboard (consejo destacado).

#### Auditoría (`admin.html#auditoria`)

- **Propósito:** consultar el registro de acciones administrativas.
- **Funcionalidades disponibles:** lista de eventos de auditoría obtenida de `GET /api/admin/auditoria` (actor, acción, entidad, fecha).
- **Rol autorizado:** administrador.
- **Pantallas relacionadas:** Usuarios, Estadísticas.

#### Resumen de usuario (destino de salida)

- **Propósito:** volver del panel administrativo al dashboard personal.
- **Archivo destino:** `src/features/usuario/dashboard.html`
- **Accesos de salida:** sidebar del admin → `dashboard.html`; guards del propio admin redirigen aquí si el rol no es administrador.
- **Funcionalidades disponibles:** las descritas en la pantalla Dashboard.
- **Rol autorizado:** usuario autenticado.
- **Pantallas relacionadas:** Dashboard y todos los módulos de usuario.

## Diagrama General de Navegación

```mermaid
flowchart TD
    IDX["index.html<br/>(Landing pública)"]
    LOGIN["login.html"]
    REG["register.html"]
    GEN["genesis.html<br/>(documentación)"]
    DASH["dashboard.html<br/>(Resumen)"]
    MOV["movimientos.html"]
    PRE["presupuestos.html"]
    MET["metas.html"]
    REP["reportes.html"]
    APR["aprendizaje.html"]
    ADM["admin.html"]
    U1["#usuarios"]
    U2["#estadisticas"]
    U3["#categorias"]
    U4["#cursos"]
    U5["#consejos"]
    U6["#auditoria"]
    OUT["login.html<br/>(sesión cerrada)"]

    IDX -->|"Iniciar sesión"| LOGIN
    IDX -->|"Crear una cuenta"| REG
    IDX -->|"Conoce el proyecto"| GEN
    REG -->|"registro + auto-login"| DASH
    LOGIN -->|"rol administrador"| ADM
    LOGIN -->|"otros roles"| DASH

    GEN -->|"Volver al inicio"| DASH
    GEN -.->|"marca"| IDX

    DASH <-->|"sidebar"| MOV
    DASH <-->|"sidebar"| PRE
    DASH <-->|"sidebar"| MET
    DASH <-->|"sidebar"| REP
    DASH <-->|"sidebar"| APR
    DASH <-->|"sidebar"| GEN
    DASH -->|"Administración<br/>(solo rol administrador)"| ADM
    ADM -->|"Resumen usuario"| DASH

    ADM --- U1 & U2 & U3 & U4 & U5 & U6

    MOV & PRE & MET & REP & APR -->|"Resumen / módulos"| DASH
    DASH & MOV & PRE & MET & REP & APR & ADM -->|"Cerrar sesión"| OUT
```

## Conclusión

La navegación de FinanSmart sigue un modelo **hub-and-spoke**: el Resumen actúa como centro del que parten todos los módulos personales, minimizando la profundidad de clics. El sidebar compartido garantiza una estructura de menú única y predecible en las seis pantallas de usuario.

Las decisiones de diseño aportan coherencia:

- **Separación por rol en la interfaz**: el enlace de administración solo aparece para `administrador`, y el panel admin concentra sus funciones en una sola página con secciones por hash.
- **Guardas de cliente consistentes**: cada pantalla protegida verifica la sesión y redirige a `login.html`, complementando la autorización del backend.
- **Acceso público controlado**: solo landing, autenticación y Génesis son accesibles sin sesión.
- **Trazabilidad**: cada pantalla documentada corresponde a un archivo HTML real del proyecto; no existen rutas ni módulos ficticios.
