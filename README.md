# FinanSmart

Aplicación web responsive para educación financiera y control de finanzas personales en Colombia. Todos los montos se expresan en pesos colombianos (COP).

## Estructura

- `src/core`: modelos, validaciones, servicios y utilidades de dominio del frontend.
- `src/features`: pantallas separadas por módulo funcional.
- `src/styles`: estilos compartidos, tokens visuales y responsive.
- `src/main/java/com/finansmart`: API REST en Java 17 con Spring Boot (`controller`, `service`, `repository`, `entity`, `dto`, `security`, `config`).
- `database`: esquema MySQL, datos iniciales, vistas, triggers y procedimientos.
- `docs`: análisis y diseño del sistema.

## Uso local (frontend)

Abre `index.html` desde un servidor estático que sirva módulos ES (por ejemplo, Live Server). No se necesita un paso de compilación. Los registros demo se guardan en el almacenamiento local del navegador y no se sincronizan entre dispositivos.

## Backend (Spring Boot)

Requisitos: JDK 17, Maven 3.8+ y MySQL 8.0+.

1. Crea la base de datos y carga los scripts en orden:

   ```
   database/schema.sql
   database/inserts.sql
   database/views.sql
   database/triggers.sql
   database/procedures.sql
   ```

2. Configura la conexión mediante variables de entorno (nunca escribas credenciales reales en archivos versionados):

   | Variable | Descripción | Valor de ejemplo |
   | --- | --- | --- |
   | `DB_HOST` | Host de MySQL | `127.0.0.1` |
   | `DB_PORT` | Puerto de MySQL | `3306` |
   | `DB_NAME` | Nombre de la base de datos | `finansmart` |
   | `DB_USER` | Usuario de MySQL | `karoll` |
   | `DB_PASSWORD` | Contraseña de MySQL | *(tu contraseña local)* |
   | `PORT` | Puerto del servidor | `8080` |
   | `CORS_ALLOWED_ORIGINS` | Orígenes permitidos para el frontend | `http://localhost:5500` |
   | `JPA_SHOW_SQL` | Muestra SQL en consola (`true`/`false`) | `false` |

   `DB_URL` puede definirse completa para sobrescribir host/puerto/nombre; si no, se construye como `jdbc:mysql://$DB_HOST:$DB_PORT/$DB_NAME`.

   Alternativa local sin variables de entorno: copia `local.properties.example` como `local.properties` en la raíz del proyecto y completa tus credenciales. Ese archivo está en `.gitignore` y nunca debe subirse al repositorio.

   Ejemplo en PowerShell:

   ```powershell
   $env:DB_HOST="127.0.0.1"
   $env:DB_PORT="3306"
   $env:DB_NAME="finansmart"
   $env:DB_USER="karoll"
   $env:DB_PASSWORD="tu_contraseña"
   mvn spring-boot:run
   ```

   Ejemplo en bash:

   ```bash
   DB_HOST=127.0.0.1 DB_PORT=3306 DB_NAME=finansmart DB_USER=karoll DB_PASSWORD=tu_contraseña mvn spring-boot:run
   ```

3. La API queda disponible en `http://localhost:8080/api`. El frontend consume esa URL por defecto; para apuntar a otro origen define `window.FINANSMART_API_URL` antes de cargar los módulos.

## Persistencia y seguridad

El frontend puede operar en modo demo con `localStorage`. La autenticación y persistencia reales las provee el backend Spring Boot: usa tokens Bearer con sesiones en base de datos, BCrypt para contraseñas y autorización por roles (`usuario`/`administrador`). No uses el modo demo con cuentas reales ni información financiera sensible.
