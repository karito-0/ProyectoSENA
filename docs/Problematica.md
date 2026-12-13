# Problemática de FinanSmart

## Introducción

La administración de las finanzas personales requiere registrar ingresos y gastos, interpretar su efecto en el balance disponible, planificar límites de consumo y dar seguimiento a objetivos de ahorro. También requiere información comprensible que permita revisar los hábitos financieros y tomar decisiones con base en datos organizados.

En el alcance documentado para FinanSmart, estas actividades comprenden movimientos en pesos colombianos (COP), categorías, presupuestos, metas, reportes y contenidos de educación financiera. La problemática que aborda el proyecto es la dificultad de realizar y relacionar estas tareas de manera ordenada, consistente y consultable, especialmente cuando la información se mantiene manualmente o distribuida en herramientas distintas.

## Situación Actual

Cuando los movimientos financieros no se registran de forma sistemática, la persona puede carecer de una visión consolidada de cuánto recibe, cuánto gasta y cómo se distribuyen sus gastos. La información fragmentada o incompleta dificulta revisar el historial y comparar periodos.

La falta de asociación entre gastos, categorías y periodos también dificulta planificar presupuestos y reconocer oportunamente su nivel de consumo. Del mismo modo, sin registrar los aportes vinculados a una meta, resulta difícil observar el avance acumulado y estimar el esfuerzo periódico necesario para alcanzarla.

La consulta aislada de cifras no siempre facilita su interpretación. Reportes por periodo y categoría, junto con contenidos educativos, pueden apoyar la comprensión de la situación financiera. Sin herramientas integradas, estas consultas pueden depender de cálculos manuales y de información dispersa. La línea base de FinanSmart identifica, por ello, la necesidad de combinar la gestión financiera personal con reportes y aprendizaje en una solución coherente.

## Causas Identificadas

- **Gestión manual:** registrar y sumar operaciones en notas o archivos separados exige trabajo repetitivo y puede producir omisiones, duplicados o cálculos inconsistentes.
- **Herramientas desconectadas:** mantener movimientos, presupuestos, metas y material formativo en lugares distintos dificulta relacionar la actividad cotidiana con sus resultados.
- **Dificultad para interpretar información:** sin conceptos financieros presentados de manera accesible, los datos de ingresos, gastos, ahorro y presupuesto pueden no convertirse en criterios claros para la planificación personal.
- **Ausencia de seguimiento continuo:** si los movimientos y aportes no se consultan por historial y periodo, se limita la comparación entre lo planificado y lo registrado.
- **Falta de control de acceso y trazabilidad:** una solución que no separa los datos por usuario ni registra las acciones administrativas pertinentes puede comprometer la confidencialidad y la integridad de la información.

Estas causas describen necesidades del dominio abordadas por los requisitos del proyecto; no representan mediciones estadísticas de una población específica.

## Consecuencias

La falta de registros completos y consultables puede hacer más difícil detectar gastos por encima de lo previsto, entender cambios en el balance o evaluar el cumplimiento de un presupuesto. Un seguimiento insuficiente de las metas puede reducir la visibilidad de los avances y dificultar los ajustes oportunos al plan de ahorro.

Cuando la información está fragmentada o se calcula manualmente, las decisiones pueden basarse en datos incompletos o desactualizados. Asimismo, la ausencia de controles de propiedad, integridad y auditoría puede generar errores de asociación, exposición no autorizada o poca capacidad para reconstruir acciones relevantes.

## Necesidad Detectada

Se requiere una solución tecnológica que reúna en un mismo sistema el registro de movimientos personales, la planificación presupuestaria, el seguimiento de metas y la consulta de información financiera agregada. La solución debe relacionar cada operación con su propietario y periodo, aplicar reglas de validación y conservar integridad en los datos.

También se necesita que la información sea útil para la consulta y comprensión: reportes de ingresos, gastos, balance, gastos por categoría y periodos comparables; acceso a consejos y cursos; y recomendaciones explicables basadas en reglas. La administración de usuarios y contenidos debe estar sujeta a roles y permisos, y el acceso a datos personales debe permanecer limitado según la línea base del proyecto.

## Propuesta de Solución

FinanSmart responde a estas necesidades mediante módulos funcionales relacionados:

- **Gestión de movimientos:** registrar ingresos y gastos, editar o retirar movimientos, y consultar, buscar y filtrar el historial por criterios definidos. Cada movimiento se asocia con un usuario, una categoría y un tipo compatible.
- **Presupuestos:** definir límites por categoría y periodo, calcular el consumo a partir de los gastos aplicables y visualizar el estado resultante.
- **Metas de ahorro:** crear y administrar metas, registrar aportes y consultar el avance calculado desde dichos aportes.
- **Reportes:** consultar balances e importes agregados, analizar gastos por categoría, generar reportes por periodo, comparar gráficamente y exportar los resultados contemplados en los requisitos.
- **Educación financiera:** consultar consejos y cursos publicados, además de recomendaciones explicables generadas a partir de indicadores financieros.
- **Administración:** gestionar usuarios, categorías, cursos y consejos según autorización; consultar auditoría y estadísticas globales conforme a los permisos y límites de privacidad definidos.
- **Módulo Génesis:** visualizar requisitos, modelos del sistema y referencias a arquitectura y base de datos como artefactos documentales versionados.

La solución se apoya en autenticación, autorización por roles, aislamiento de datos por usuario, validaciones de negocio, persistencia relacional MySQL y registro de auditoría para las operaciones que correspondan. Las recomendaciones presentan información y no ejecutan operaciones financieras automáticamente.

## Beneficios Esperados

### Para los usuarios

- Mantener movimientos financieros personales organizados y consultables.
- Relacionar gastos con categorías y presupuestos, y revisar el consumo por periodo.
- Observar el progreso de las metas a partir de los aportes registrados.
- Consultar reportes que reúnen información financiera relevante para la planificación.
- Acceder a recursos educativos y recomendaciones explicables.

### Para los administradores

- Gestionar usuarios y contenidos mediante capacidades autorizadas por rol.
- Consultar registros de auditoría y estadísticas globales dentro de los límites de acceso establecidos.
- Mantener los catálogos y materiales publicados sin asumir acceso irrestricto a los detalles financieros personales.

### Para los procesos financieros personales

- Reducir la dependencia de cálculos repetidos en fuentes separadas mediante registros centralizados.
- Aplicar validaciones consistentes a movimientos, periodos, presupuestos y aportes.
- Facilitar consultas históricas y generación de información agregada a partir de datos estructurados.

Estos beneficios son resultados esperados del alcance funcional; no se presentan como resultados medidos ni como garantía de conducta o desempeño financiero.

## Alcance de la Solución

FinanSmart cubre la gestión de cuentas y sesiones, roles y permisos, movimientos personales en COP, categorías, presupuestos, metas y aportes, reportes y exportación, recomendaciones basadas en reglas, contenidos educativos, funciones administrativas, auditoría y consulta documental mediante Génesis. La aplicación considera una interfaz web y persistencia relacional MySQL, sujetas a los requisitos no funcionales aprobados.

El alcance vigente no define conexión con bancos o importación automática de transacciones, ejecución de pagos o transferencias, asesoría financiera profesional, aprobación de créditos, administración de inversiones ni decisiones financieras automáticas. Tampoco convierte Génesis en un editor de la línea base documental. Estas capacidades no se presuponen como parte de FinanSmart porque no están establecidas en los requisitos funcionales actuales.

## Relación con el Proyecto

- **Requisitos:** RF-001–RF-042 detallan las capacidades que atienden la gestión, planificación, análisis, aprendizaje y administración descritos en esta problemática. RNF-001–RNF-020 establecen condiciones transversales de seguridad, integridad, usabilidad, rendimiento, mantenibilidad, respaldo y auditoría.
- **Casos de Uso:** CU-001–CU-042 describen la interacción de visitantes, usuarios, administradores y sistema con las funciones requeridas; CU-043 apoya la consulta de auditoría según la documentación del proyecto.
- **UML:** representa los conceptos del dominio, sus responsabilidades y colaboraciones, incluidos Usuario, Movimiento, Presupuesto, Meta, Reporte, contenidos, Recomendación, Auditoría y artefactos Génesis.
- **DER:** traduce las entidades persistentes, claves, relaciones y restricciones necesarias para conservar los datos y soportar las consultas del sistema.
- **Normalización y Diccionario de Datos:** fundamentan la organización de las relaciones y describen los atributos, tipos y restricciones físicos propuestos para la posterior implementación de la base de datos.
- **Base de Datos:** el diseño relacional MySQL constituye la persistencia prevista para aplicar integridad referencial, unicidad, validaciones y almacenamiento estructurado conforme al modelo aprobado.

De este modo, la problemática establece el contexto y la necesidad que justifican el alcance de FinanSmart, mientras que los requisitos, casos de uso y modelos especifican cómo se representa y atiende dicha necesidad.
