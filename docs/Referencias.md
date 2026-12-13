# Referencias de FinanSmart

## Introducción

Este documento reúne las fuentes relacionadas con los artefactos de análisis, diseño y código de FinanSmart. Las referencias se contrastaron con los documentos de `docs/`, el código del frontend, los diagramas editables y los scripts SQL. La inclusión de un estándar o marco de trabajo indica que fue citado como referencia; no declara certificación ni conformidad formal del proyecto.

## Estándares y metodologías

### Modelado UML

- **Nombre:** *OMG Unified Modeling Language (UML), Version 2.5*.
- **Autor u organización:** Object Management Group (OMG).
- **Descripción:** Especificación de la notación UML señalada en `docs/UML.md` y empleada como referencia para el modelo conceptual del sistema.
- **URL oficial:** [OMG UML 2.5](https://www.omg.org/spec/UML/2.5/).

### Ingeniería de requisitos

- **Nombre:** *ISO/IEC/IEEE 29148:2018 — Systems and software engineering — Life cycle processes — Requirements engineering*.
- **Autor u organización:** International Organization for Standardization (ISO), International Electrotechnical Commission (IEC) e Institute of Electrical and Electronics Engineers (IEEE).
- **Descripción:** Norma citada en los requisitos como marco para organizar y verificar la especificación de requisitos. Su mención no acredita conformidad formal.
- **URL oficial:** [IEEE Standards Association — ISO/IEC/IEEE 29148-2018](https://standards.ieee.org/ieee/29148/6937/).

- **Nombre:** *IEEE 830-1998 — IEEE Recommended Practice for Software Requirements Specifications*.
- **Autor u organización:** IEEE Computer Society / IEEE Standards Association.
- **Descripción:** Práctica recomendada citada en `docs/RequisitosNoFuncionales.md` junto con IEEE 29148. Se registra como antecedente referenciado por el proyecto, no como norma vigente aplicable de manera independiente.
- **URL oficial:** [IEEE Standards Association — IEEE 830-1998](https://standards.ieee.org/ieee/830/1222/).

### Proceso de desarrollo

- **Nombre:** Rational Unified Process (RUP).
- **Autor u organización:** IBM Rational.
- **Descripción:** Marco de proceso iterativo mencionado en los requisitos como referencia de gestión del desarrollo. La mención no implica que FinanSmart haya aplicado todas sus fases o prácticas.
- **URL oficial:** [IBM — Rational Unified Process](https://public.dhe.ibm.com/software/rational/web/datasheets/version6/rup.pdf).

### Normalización de bases de datos

- **Nombre:** Codd, E. F. (1971). *Normalized Data Base Structure: A Brief Tutorial*. Proceedings of the 1971 ACM SIGFIDET Workshop on Data Description, Access, and Control.
- **Autor u organización:** Edgar F. Codd; IBM Research Laboratory; Association for Computing Machinery (ACM).
- **Descripción:** Publicación fundacional relacionada con la organización de datos relacionales y la eliminación de grupos repetitivos. Se vincula con el análisis de 1FN, 2FN y 3FN documentado en `docs/Normalizacion.md`.
- **URL:** [IBM Research — publicación](https://research.ibm.com/publications/normalized-data-base-structure-a-brief-tutorial) · [ACM Digital Library — DOI](https://doi.org/10.1145/1734714.1734716).

### Diseño relacional

- **Nombre:** Codd, E. F. (1970). *A Relational Model of Data for Large Shared Data Banks*. *Communications of the ACM*, 13(6), 377–387.
- **Autor u organización:** Edgar F. Codd; Association for Computing Machinery (ACM).
- **Descripción:** Publicación fundacional del modelo relacional, pertinente a las relaciones, claves e integridad representadas en el DER y el esquema de datos de FinanSmart.
- **URL:** [ACM Digital Library — DOI 10.1145/362384.362685](https://dl.acm.org/doi/10.1145/362384.362685).

## Tecnologías

### HTML5

- **Nombre:** HTML Living Standard (HTML, conocido comúnmente como HTML5).
- **Autor u organización:** Web Hypertext Application Technology Working Group (WHATWG).
- **Descripción:** Estándar para estructurar las páginas `.html` del frontend. La especificación evoluciona de forma continua y no se atribuye aquí una edición numerada al proyecto.
- **URL oficial:** [WHATWG HTML Standard](https://html.spec.whatwg.org/multipage/).

### CSS3

- **Nombre:** Cascading Style Sheets (CSS; denominación habitual CSS3).
- **Autor u organización:** World Wide Web Consortium (W3C), CSS Working Group.
- **Descripción:** Tecnología de hojas de estilo utilizada por los archivos `.css` del frontend. El proyecto no especifica una edición o conjunto de módulos CSS concreto.
- **URL oficial:** [W3C — CSS Snapshot](https://www.w3.org/TR/css/).

### JavaScript

- **Nombre:** ECMAScript (ECMA-262), estándar del lenguaje JavaScript.
- **Autor u organización:** Ecma International.
- **Descripción:** Especificación del lenguaje utilizado en los archivos JavaScript del frontend. No se atribuye una edición particular al proyecto.
- **URL oficial:** [ECMA-262](https://tc39.es/ecma262/).

### Almacenamiento local del navegador

- **Nombre:** Web Storage API — `localStorage`.
- **Autor u organización:** WHATWG.
- **Descripción:** Mecanismo empleado por el prototipo para conservar datos de demostración en el navegador. El README aclara que la persistencia MySQL es el diseño objetivo y que aún se requiere una API para conectarla.
- **URL oficial:** [WHATWG HTML — Web Storage](https://html.spec.whatwg.org/multipage/webstorage.html).

### MySQL 8

- **Nombre:** *MySQL 8.0 Reference Manual*.
- **Autor u organización:** Oracle Corporation.
- **Descripción:** Manual oficial relacionado con el motor previsto por los scripts `database/*.sql`, que incluyen esquema, vistas, procedimientos y triggers. El README indica MySQL 8.0 o posterior para su ejecución; dado que `database/schema.sql` usa restricciones `CHECK`, se requiere MySQL 8.0.16 o posterior para que estas se apliquen efectivamente.
- **URL oficial:** [MySQL 8.0 Reference Manual](https://dev.mysql.com/doc/refman/8.0/en/).

- **Nombre:** *CHECK Constraints* — MySQL 8.0.
- **Autor u organización:** Oracle Corporation.
- **Descripción:** Documentación de la sintaxis y el comportamiento de restricciones `CHECK` presentes en `database/schema.sql`.
- **URL oficial:** [MySQL 8.0 Reference Manual — CHECK Constraints](https://dev.mysql.com/doc/refman/8.0/en/create-table-check-constraints.html).

## Herramientas

### PlantUML

- **Nombre:** PlantUML.
- **Autor u organización:** Proyecto PlantUML.
- **Descripción:** Herramienta de diagramación textual; el proyecto conserva fuentes `.puml` editables para UML, DER, normalización y casos de uso.
- **URL oficial:** [PlantUML — Class Diagram](https://plantuml.com/class-diagram).

### Mermaid

- **Nombre:** Mermaid.
- **Autor u organización:** Proyecto Mermaid.
- **Descripción:** Sintaxis de diagramas como código utilizada por las fuentes `.mmd` presentes en los artefactos de UML, DER, normalización y casos de uso.
- **URL oficial:** [Mermaid — Class Diagram Syntax](https://mermaid.js.org/syntax/classDiagram).

## Documentación técnica consultada

Las fuentes técnicas externas incluidas son las especificaciones y manuales oficiales de OMG, IEEE, IBM, WHATWG, W3C, Ecma International, Oracle, PlantUML y Mermaid, además de las publicaciones académicas de Codd citadas para el modelo relacional y la normalización. Se incluyen únicamente por su relación directa con las prácticas, tecnologías y artefactos identificados en FinanSmart.

Como fuentes internas se revisaron `README.md`; `docs/Problematica.md`, `docs/Requisitos.md`, `docs/RequisitosFuncionales.md`, `docs/RequisitosNoFuncionales.md`, `docs/ReglasDeNegocio.md`, `docs/CasosDeUso.md`, `docs/UML.md`, `docs/DER.md`, `docs/Normalizacion.md` y `docs/DiccionarioDatos.md`; los archivos fuente del frontend en `src/`; y los scripts de `database/`.

Visual Studio Code, Git y GitHub no se incluyen como herramientas utilizadas porque no se encontró evidencia de uso en los artefactos revisados. MySQL 8 se identifica como tecnología objetivo para la base de datos; el prototipo frontend utiliza `localStorage` mientras no exista la API de conexión descrita en el README.

