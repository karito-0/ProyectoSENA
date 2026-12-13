# Finansmart

Aplicación para organizar las finanzas personales. El código fuente está en `src/`, los scripts de base de datos en `database/` y la documentación en `docs/`.
# FinanSmart

Aplicación web responsive para educación financiera y control de finanzas personales en Colombia. Todos los montos se expresan en pesos colombianos (COP).

## Estructura

- `src/core`: modelos, validaciones, servicios y utilidades de dominio.
- `src/features`: pantallas separadas por módulo funcional.
- `src/styles`: estilos compartidos, tokens visuales y responsive.
- `database`: esquema MySQL, datos iniciales, vistas, triggers y procedimientos.
- `docs`: análisis y diseño del sistema.

## Uso local

Abre `index.html` desde un servidor estático que sirva módulos ES (por ejemplo, Live Server). No se necesita un paso de compilación. Los registros demo se guardan en el almacenamiento local del navegador y no se sincronizan entre dispositivos.

## Persistencia y seguridad

El frontend usa `localStorage` como adaptador de demostración. La autenticación de producción debe implementarse en un backend: este prototipo no almacena credenciales de forma segura, no debe usarse con cuentas reales ni información financiera sensible. El esquema MySQL documenta la persistencia objetivo; hace falta una API para conectarlo.

## Base de datos

Ejecuta en orden `database/schema.sql`, `database/inserts.sql`, `database/views.sql`, `database/triggers.sql` y `database/procedures.sql` en MySQL 8.0+.
