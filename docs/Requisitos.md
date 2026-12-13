# Requisitos del sistema

La especificación completa y trazable está desarrollada en [Requisitos Funcionales](../../../docs/RequisitosFuncionales.md), [Requisitos No Funcionales](../../../docs/RequisitosNoFuncionales.md) y [Reglas de Negocio](../../../docs/ReglasDeNegocio.md). Este archivo conserva una vista breve de orientación; los documentos enlazados contienen el detalle requisito por requisito y las reglas que operacionalizan su cumplimiento.

## Funcionales

1. La persona puede registrarse, iniciar y cerrar sesión.
2. Puede crear, editar, eliminar y buscar movimientos de ingreso y gasto con fecha, categoría, descripción y monto COP.
3. Puede definir presupuestos mensuales por categoría y ver estado OK (<80%), alerta (>=80% y <100%) o excedido (>=100%).
4. Puede crear metas de ahorro, registrar aportes y consultar avance y aporte mensual sugerido.
5. Puede consultar balance, totales, gastos por categoría y reportes visuales.
6. Puede consultar consejos y cursos de educación financiera.
7. El administrador puede gestionar usuarios, categorías, contenido educativo y auditoría.
8. Génesis expone automáticamente el análisis y diseño del sistema.

## No funcionales

- Interfaz responsive con navegación usable en móvil y soporte de preferencia de tema oscuro.
- Interfaz en español colombiano; montos de presentación en COP.
- Validación de entradas y separación de responsabilidades por módulos.
- Integridad relacional con PK, FK, UNIQUE, NOT NULL y CHECK en MySQL.
- En producción, autenticación, autorización y almacenamiento deben residir en servidor seguro.
