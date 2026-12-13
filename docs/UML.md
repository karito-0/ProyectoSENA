# Modelo UML de FinanSmart

**Versión:** 1.0 · **Estado:** Modelo de dominio inicial · **Notación:** UML 2.5 · **Moneda:** COP

## 1. Propósito y alcance

Este documento especifica el modelo estático de dominio de FinanSmart y sus vistas UML. Expresa conceptos del negocio, responsabilidades, estado y comportamiento; no define tablas, columnas SQL, claves físicas, índices ni estrategia de persistencia. Los identificadores de las clases son conceptuales y los tipos monetarios se expresan en COP. El modelo constituye una entrada para el diseño posterior del DER, normalización, diccionario de datos y esquema persistente, no los sustituye.

La línea base funcional es RF-001–RF-042 y los casos de uso CU-001–CU-042. Los requisitos no funcionales RNF-001–RNF-020 se aplican transversalmente, en particular seguridad, integridad, auditoría y mantenibilidad. Las reglas de negocio vigentes se referencian por su tema y no se reescriben aquí.

## 2. Convenciones de modelado

- `+` indica operación pública; `-` indica estado encapsulado; `#` indica extensión protegida.
- Las colecciones se expresan como `List<T>` en el modelo conceptual. Esto no determina cómo serán almacenadas.
- En Mermaid, los genéricos se escriben con `~`; los mapas de dos tipos se representan como `Map~Clave:Valor~`, equivalente a `Map<Clave, Valor>` en el catálogo y PlantUML.
- `Decimal` representa cantidades monetarias con precisión decimal; no se usa coma flotante binaria para COP.
- `Periodo` es un objeto de valor que delimita un intervalo calendario. Su igualdad depende de sus límites y granularidad.
- Las asociaciones expresan conocimiento estructural; las dependencias punteadas expresan uso temporal entre responsabilidades.
- Composición se reserva para pertenencia de ciclo de vida o valor: una sesión pertenece a una identidad de usuario, un aporte pertenece a una meta y el período es un valor contenido por Presupuesto o Reporte. Movimiento, Presupuesto, Meta, Reporte y Recomendacion tienen asociación de propiedad con Usuario; esta no implica borrado en cascada y respeta retención y auditoría.
- `Administrador` es un Usuario cuyo Rol le concede capacidades administrativas; no se crea una subclase `Administrador`, porque el rol es una asignación de autorización y no una identidad de dominio distinta.
- La auditoría referencia el tipo e identificador lógico del objeto afectado. No se dibuja una FK polimórfica ficticia hacia todas las clases.

## 3. Catálogo de clases

### Rol

#### Responsabilidad
Representar un conjunto nombrado de capacidades asignables a usuarios y permitir que la autorización consulte permisos explícitos. Un Rol describe autorización; no implementa autenticación ni contiene datos de una persona.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | RoleId | - |
| nombre | String | - |
| permisos | Set<Permiso> | - |
| activo | Boolean | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| permite | permiso: Permiso | Boolean |
| agregarPermiso | permiso: Permiso | void |
| revocarPermiso | permiso: Permiso | void |
| desactivar | — | void |

#### Relaciones
Asociación con Usuario: cada usuario tiene un rol vigente; un rol puede estar asignado a muchos usuarios. `permite` se consulta como dependencia por el servicio de autorización. No hay herencia entre rol y usuario.

#### Cardinalidades
Rol `1` — Usuario `0..*`; cada Usuario se asocia con exactamente `1` Rol activo en la línea base.

#### Requisitos Relacionados
RF-001, RF-002, RF-034, RF-038, RF-039; RNF-001, RNF-016, RNF-018.

#### Casos de Uso Relacionados
CU-001, CU-002, CU-034, CU-038, CU-039.

### Usuario

#### Responsabilidad
Mantener la identidad de la persona y las preferencias/estado de cuenta que son propios del dominio. Es propietario de sus movimientos, presupuestos, metas, reportes y recomendaciones. Las verificaciones de credenciales y autorización se delegan a servicios especializados.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | UserId | - |
| nombreCompleto | String | - |
| correoNormalizado | Email | - |
| hashCredencial | PasswordHash | - |
| estadoCuenta | EstadoCuenta | - |
| fechaRegistro | Instant | - |
| zonaHoraria | ZoneId | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| cambiarNombre | nombre: String | void |
| cambiarCorreo | correo: Email | void |
| suspender | motivo: String | void |
| reactivar | — | void |
| puedeOperar | — | Boolean |
| asignarRol | rol: Rol | void |

#### Relaciones
Asociación con Rol; composición con sesiones activas. Mantiene asociaciones de propiedad con sus agregados financieros (Movimiento, Presupuesto, Meta, Reporte y Recomendacion), que pueden conservarse según retención aunque la cuenta se suspenda o cierre. Relación de actor con Auditoria para eventos iniciados por una identidad autenticada. En lecturas administrativas, un Usuario con rol autorizado puede consultar otros usuarios, sin convertirse en propietario de sus agregados.

#### Cardinalidades
Usuario `1` — Sesion `0..*`; Usuario `1` — Movimiento `0..*`; Usuario `1` — Presupuesto `0..*`; Usuario `1` — Meta `0..*`; Usuario `1` — Reporte `0..*`; Usuario `1` — Recomendacion `0..*`; Usuario `0..1` — Auditoria `0..*` como actor (eventos del sistema pueden carecer de actor humano).

#### Requisitos Relacionados
RF-001–RF-003, RF-023–RF-034, RF-038–RF-039; RNF-001, RNF-002, RNF-013, RNF-016, RNF-018.

#### Casos de Uso Relacionados
CU-001–CU-003, CU-023–CU-034, CU-038–CU-039.

### Sesion

#### Responsabilidad
Representar una autorización temporal ya autenticada, con expiración y revocación. No conserva la contraseña en claro ni reemplaza las credenciales del Usuario.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | SessionId | - |
| tokenDigest | TokenDigest | - |
| emitidaEn | Instant | - |
| expiraEn | Instant | - |
| revocadaEn | Instant? | - |
| contextoCliente | ClientContext | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| estaVigente | ahora: Instant | Boolean |
| revocar | instante: Instant | void |
| renovar | nuevaExpiracion: Instant | void |

#### Relaciones
Composición con Usuario. `ServicioAutenticacion` crea, valida, renueva o revoca sesiones. La expiración se aplica en cada operación protegida.

#### Cardinalidades
Usuario `1` — Sesion `0..*`.

#### Requisitos Relacionados
RF-002, RF-003; RNF-001, RNF-019, RNF-020.

#### Casos de Uso Relacionados
CU-002, CU-003.

### Categoria

#### Responsabilidad
Clasificar movimientos y establecer la dimensión de gasto que puede presupuestarse y agregarse en reportes. La categoría distingue el tipo de flujo (`INGRESO` o `GASTO`) para impedir clasificaciones incompatibles.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | CategoryId | - |
| nombre | String | - |
| tipoMovimiento | TipoMovimiento | - |
| descripcion | String? | - |
| color | ColorToken | - |
| activa | Boolean | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| renombrar | nombre: String | void |
| activar | — | void |
| desactivar | — | void |
| admite | tipo: TipoMovimiento | Boolean |

#### Relaciones
Asociación con Movimiento y Presupuesto. Desactivarla impide nuevas asignaciones, pero el historial financiero y reportes deben conservar el significado de la categoría usada.

#### Cardinalidades
Categoria `1` — Movimiento `0..*`; Categoria `1` — Presupuesto `0..*`.

#### Requisitos Relacionados
RF-004–RF-005, RF-010–RF-016, RF-026, RF-035; RNF-013, RNF-016.

#### Casos de Uso Relacionados
CU-004, CU-005, CU-010–CU-016, CU-026, CU-035.

### Movimiento

#### Responsabilidad
Representar una operación financiera individual, de ingreso o gasto, perteneciente a un Usuario. Su monto es positivo y su sentido se expresa en `tipo`; su semántica se conserva al editar, consultar, buscar, filtrar y agregar.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | MovementId | - |
| tipo | TipoMovimiento | - |
| fecha | LocalDate | - |
| montoCOP | Decimal | - |
| descripcion | String | - |
| creadoEn | Instant | - |
| actualizadoEn | Instant | - |
| estado | EstadoRegistro | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| editarDetalle | fecha: LocalDate, categoría: Categoria, descripción: String | void |
| corregirMonto | monto: Decimal | void |
| esIngreso | — | Boolean |
| esGasto | — | Boolean |
| perteneceA | usuarioId: UserId | Boolean |
| aplicarCriterio | criterio: CriterioMovimiento | Boolean |

#### Relaciones
Asociación con Usuario (propietario) y Categoria (clasificación obligatoria). Servicios de presupuesto y reporte observan su alta, modificación o baja para recalcular agregados. El tipo debe ser compatible con la categoría.

#### Cardinalidades
Usuario `1` — Movimiento `0..*`; Categoria `1` — Movimiento `0..*`.

#### Requisitos Relacionados
RF-004–RF-010, RF-014, RF-023–RF-030, RF-033; RNF-008, RNF-013, RNF-016, RNF-018.

#### Casos de Uso Relacionados
CU-004–CU-010, CU-014, CU-023–CU-030, CU-033.

### Periodo

#### Responsabilidad
Definir un intervalo calendario cerrado/abierto de consulta o planificación, con granularidad explícita. Evita que Presupuesto y Reporte implementen convenciones de fecha divergentes.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| inicio | LocalDate | - |
| finExclusivo | LocalDate | - |
| granularidad | GranularidadPeriodo | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| contiene | fecha: LocalDate | Boolean |
| traslapa | otro: Periodo | Boolean |
| cantidadMesesRestantes | desde: LocalDate | Integer |
| validar | — | void |

#### Relaciones
Objeto de valor embebido conceptualmente en Presupuesto y usado como criterio por Reporte. No tiene identidad propia fuera de los objetos que lo emplean.

#### Cardinalidades
Presupuesto `1` — Periodo `1`; Reporte `1` — Periodo `1` como criterio de consulta.

#### Requisitos Relacionados
RF-011–RF-016, RF-022, RF-027–RF-030.

#### Casos de Uso Relacionados
CU-011–CU-016, CU-022, CU-027–CU-030.

### Presupuesto

#### Responsabilidad
Definir el límite de gasto de un usuario para una categoría y período y derivar su consumo y estado actual. El estado es resultado de cálculo y no una decisión manual independiente.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | BudgetId | - |
| montoLimiteCOP | Decimal | - |
| periodo | Periodo | - |
| gastadoCOP | Decimal | - |
| porcentajeUso | Decimal | - |
| estado | EstadoPresupuesto | - |
| actualizadoEn | Instant | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| recalcularConsumo | movimientos: Collection<Movimiento> | Decimal |
| calcularPorcentaje | — | Decimal |
| derivarEstado | — | EstadoPresupuesto |
| actualizarLimite | monto: Decimal | void |
| aplicaA | movimiento: Movimiento | Boolean |

#### Relaciones
Asociación con Usuario, Categoria y Periodo. Depende de los gastos que correspondan a su propietario, categoría y ventana temporal. El alta, edición, baja o recategorización de un gasto obliga a actualizar el consumo derivado.

#### Cardinalidades
Usuario `1` — Presupuesto `0..*`; Categoria `1` — Presupuesto `0..*`; Presupuesto `1` — Periodo `1`. La unicidad de presupuesto por propietario/categoría/período es regla de dominio a validar en el diseño persistente, no una decisión de este UML.

#### Requisitos Relacionados
RF-011–RF-016, RF-025–RF-028, RF-033; RNF-008, RNF-013, RNF-016.

#### Casos de Uso Relacionados
CU-011–CU-016, CU-025, CU-027–CU-028, CU-033.

### Meta

#### Responsabilidad
Expresar un objetivo cuantificable de ahorro de un Usuario y coordinar el saldo acumulado, la fecha objetivo y el estado de cumplimiento. El saldo es explicable por los aportes asociados.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | GoalId | - |
| nombre | String | - |
| objetivoCOP | Decimal | - |
| ahorradoCOP | Decimal | - |
| fechaObjetivo | LocalDate | - |
| estado | EstadoMeta | - |
| porcentajeAvance | Decimal | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| registrarAporte | aporte: AporteMeta | void |
| recalcularAvance | — | Decimal |
| sugerirAporteMensual | fechaCorte: LocalDate | Decimal |
| actualizarObjetivo | monto: Decimal, fecha: LocalDate | void |
| verificarCumplimiento | — | Boolean |
| cerrarPorCumplimiento | — | void |

#### Relaciones
Asociación con Usuario; composición con AporteMeta. Reporte y MotorRecomendaciones pueden consultar su avance. El cumplimiento modifica el estado del objetivo, preservando su historial de aportes.

#### Cardinalidades
Usuario `1` — Meta `0..*`; Meta `1` — AporteMeta `0..*`.

#### Requisitos Relacionados
RF-017–RF-022, RF-023, RF-029, RF-033; RNF-013, RNF-016, RNF-018.

#### Casos de Uso Relacionados
CU-017–CU-022, CU-023, CU-029, CU-033.

### AporteMeta

#### Responsabilidad
Registrar un incremento de ahorro con monto, fecha y descripción, separado del objetivo acumulado. Permite explicar el saldo y preservar el detalle de cada contribución.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | ContributionId | - |
| montoCOP | Decimal | - |
| fecha | LocalDate | - |
| nota | String? | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| validarMonto | — | void |
| cambiarNota | nota: String | void |
| esPosteriorA | fechaCorte: LocalDate | Boolean |

#### Relaciones
Composición con Meta: el aporte no tiene significado fuera de la meta. El agregado Meta actualiza su saldo mediante registrarAporte; el aporte no escribe por su cuenta el total acumulado.

#### Cardinalidades
Meta `1` — AporteMeta `0..*`.

#### Requisitos Relacionados
RF-020–RF-022; RNF-013, RNF-018.

#### Casos de Uso Relacionados
CU-020–CU-022.

### Reporte

#### Responsabilidad
Representar una consulta financiera reproducible sobre un período: balance, ingresos, gastos, desglose categórico, tasa de ahorro y series para visualización. Mantiene separado el resultado calculado del movimiento origen.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | ReportId | - |
| periodo | Periodo | - |
| generadoEn | Instant | - |
| ingresosCOP | Decimal | - |
| gastosCOP | Decimal | - |
| balanceCOP | Decimal | - |
| tasaAhorro | Decimal? | - |
| gastosPorCategoria | Map<CategoriaId, Decimal> | - |
| series | List<PuntoSerie> | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| calcularBalance | — | Decimal |
| calcularTasaAhorro | — | Decimal? |
| desglosarPorCategoria | — | Map<CategoriaId, Decimal> |
| aFormato | formato: FormatoExportacion | Exportable |

#### Relaciones
Pertenece a Usuario y referencia un Periodo. `ServicioReporte` lo construye desde movimientos elegibles y prepara representación gráfica o exportable. El reporte no duplica ni se convierte en propietario de los movimientos.

#### Cardinalidades
Usuario `1` — Reporte `0..*`; Reporte `1` — Periodo `1`; Reporte `0..*` — Categoria `0..*` a través de valores agregados, sin asociación de propiedad con los movimientos.

#### Requisitos Relacionados
RF-023–RF-030, RF-039; RNF-001, RNF-008, RNF-010, RNF-013.

#### Casos de Uso Relacionados
CU-023–CU-030, CU-039.

### Curso

#### Responsabilidad
Representar una unidad educativa financiera publicada, con metadatos suficientes para descubrir, consultar y administrar su disponibilidad.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | CourseId | - |
| titulo | String | - |
| descripcion | String | - |
| nivel | NivelCurso | - |
| duracionMinutos | Integer | - |
| uriContenido | URI | - |
| estadoPublicacion | EstadoPublicacion | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| publicar | — | void |
| retirar | motivo: String | void |
| editarContenido | contenido: CourseContent | void |
| estaDisponible | fecha: LocalDate | Boolean |

#### Relaciones
Gestionado por capacidades administrativas (RF-036); consultado por usuarios mediante RF-032. La referencia URI identifica el recurso educativo, no impone almacenamiento de contenido dentro de la clase.

#### Cardinalidades
Curso `0..*` es visible para muchos usuarios; no se introduce inscripción/progreso individual porque RF-032 solo establece consulta de cursos.

#### Requisitos Relacionados
RF-032, RF-036; RNF-008, RNF-018, RNF-019.

#### Casos de Uso Relacionados
CU-032, CU-036.

### Consejo

#### Responsabilidad
Representar una pieza editorial de orientación financiera, su vigencia, tema y condiciones de exposición. No contiene datos personales ni decisiones de recomendación individual.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | AdviceId | - |
| titulo | String | - |
| contenido | String | - |
| tema | TemaFinanciero | - |
| vigenciaDesde | LocalDate | - |
| vigenciaHasta | LocalDate? | - |
| estadoPublicacion | EstadoPublicacion | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| publicar | — | void |
| retirar | motivo: String | void |
| vigenteEn | fecha: LocalDate | Boolean |
| editar | datos: AdviceContent | void |

#### Relaciones
Administrado por RF-037 y consultado por RF-031. El MotorRecomendaciones puede seleccionar contenido vigente como referencia, pero no altera su publicación.

#### Cardinalidades
Consejo `0..*` disponible para cada consulta de usuario; la selección personalizada se refleja en Recomendacion, no en una relación de propiedad con el Consejo.

#### Requisitos Relacionados
RF-031, RF-033, RF-037; RNF-008, RNF-018, RNF-019.

#### Casos de Uso Relacionados
CU-031, CU-033, CU-037.

### Recomendacion

#### Responsabilidad
Presentar una sugerencia generada para un usuario a partir de indicadores financieros pertinentes, con explicación y fecha de vigencia. La salida debe poder rastrearse a señales calculadas, sin tratarse como transacción ni consejo universal.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | RecommendationId | - |
| tipo | TipoRecomendacion | - |
| titulo | String | - |
| explicacion | String | - |
| prioridad | Prioridad | - |
| generadaEn | Instant | - |
| vigenteHasta | Instant? | - |
| evidencias | List<IndicadorFinanciero> | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| estaVigente | ahora: Instant | Boolean |
| explicar | — | String |
| invalidar | motivo: String | void |

#### Relaciones
Pertenece a Usuario; es generada por MotorRecomendaciones, que depende de reportes, presupuestos, metas y movimientos agregados. La recomendación no modifica automáticamente dinero, metas ni presupuestos.

#### Cardinalidades
Usuario `1` — Recomendacion `0..*`; MotorRecomendaciones `1` — Recomendacion `0..*` (dependencia de creación).

#### Requisitos Relacionados
RF-033, RF-023–RF-029; RNF-001, RNF-008, RNF-019.

#### Casos de Uso Relacionados
CU-033, CU-023–CU-029.

### Auditoria

#### Responsabilidad
Conservar evidencia de acciones relevantes: actor, instante, acción, recurso lógico afectado y resultado. Se trata como registro histórico append-only; la consulta administrativa no otorga facultad de reescritura.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | AuditEventId | - |
| actorId | UserId? | - |
| accion | AuditAction | - |
| tipoRecurso | String | - |
| idRecurso | String? | - |
| instante | Instant | - |
| resultado | ResultadoOperacion | - |
| correlacionId | CorrelationId | - |
| detalleSeguro | Map<String, Scalar> | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| registrar | evento: AuditEvent | Auditoria |
| filtrar | criterio: CriterioAuditoria | Page<Auditoria> |
| verificarIntegridad | — | Boolean |

#### Relaciones
Asociación opcional con Usuario como actor; el ID de recurso es referencia lógica polimórfica, no navegación ORM/FK. Servicios de aplicación emiten eventos después de las acciones críticas y el servicio de administración los consulta.

#### Cardinalidades
Usuario `0..1` — Auditoria `0..*`; un evento tiene a lo sumo un actor humano autenticado. Cada evento apunta a cero o un recurso lógico afectado.

#### Requisitos Relacionados
RF-006–RF-007, RF-020, RF-034–RF-039; RNF-018, RNF-020.

#### Casos de Uso Relacionados
CU-006–CU-007, CU-020, CU-034–CU-039, CU-043.

### DocumentoGenesis

#### Responsabilidad
Representar una pieza versionada de documentación del sistema que Génesis puede descubrir y presentar según clasificación y estado de publicación.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| id | ArtifactId | - |
| titulo | String | - |
| tipoDocumento | TipoDocumento | - |
| version | String | - |
| uriFuente | URI | - |
| actualizadoEn | Instant | - |
| estado | EstadoPublicacion | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| publicar | — | void |
| retirar | motivo: String | void |
| obtenerReferencia | formato: FormatoDocumento | URI |
| estaDisponible | — | Boolean |

#### Relaciones
Generalización con DiagramaGenesis: un diagrama es un tipo especializado de DocumentoGenesis, no una parte compuesta del documento. Génesis presenta el artefacto, no muta el contenido de la línea base.

#### Cardinalidades
DiagramaGenesis `1` — DocumentoGenesis `1` por especialización (generalización; no asociación de propiedad).

#### Requisitos Relacionados
RF-040–RF-042; RNF-004, RNF-009, RNF-010, RNF-012, RNF-015.

#### Casos de Uso Relacionados
CU-040–CU-042.

### DiagramaGenesis

#### Responsabilidad
Especializar un artefacto documental como diagrama UML, DER, casos de uso o arquitectura con fuentes editables y una representación renderizada. Facilita que Génesis muestre una imagen y conserve trazabilidad a su fuente.

#### Atributos
| Nombre | Tipo | Visibilidad |
|---|---|---|
| tipoDiagrama | TipoDiagrama | - |
| formatoFuente | FormatoDiagrama | - |
| uriFuenteEditable | URI | - |
| uriRender | URI? | - |
| modulos | Set<ModuloSistema> | - |
| baselineRefs | Set<RequirementId> | - |

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| resolverRender | formato: FormatoImagen | URI? |
| listarTrazabilidad | — | Set<RequirementId> |
| validarCorrespondencia | — | ResultadoValidacion |

#### Relaciones
Especialización de DocumentoGenesis; cada instancia de DiagramaGenesis es un documento/versionado. Sus archivos fuente y render son artefactos del mismo concepto, no clases del dominio financiero.

#### Cardinalidades
Generalización DiagramaGenesis → DocumentoGenesis; un DiagramaGenesis puede referenciar `0..*` requisitos.

#### Requisitos Relacionados
RF-040–RF-042; RNF-010, RNF-012, RNF-015.

#### Casos de Uso Relacionados
CU-040–CU-042.

### ServicioAutenticacion

#### Responsabilidad
Coordinar el registro, verificación de credenciales, creación/revocación de Sesion y resolución del Usuario autenticado. El hashing se delega a un proveedor de credenciales, nunca a la entidad Usuario.

#### Atributos
Sin estado de negocio persistente. Dependencias inyectadas: repositorio de usuarios, proveedor de hash y emisor de tokens.

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| registrar | datos: RegistroUsuario | Usuario |
| iniciarSesion | correo: Email, secreto: Secret | Sesion |
| cerrarSesion | sesion: Sesion | void |
| validarSesion | token: Token | Usuario |

#### Relaciones
Dependencia hacia Usuario, Rol y Sesion; crea y revoca el ciclo de vida de la sesión. No guarda secretos en claro.

#### Cardinalidades
Dependencia de uso, sin cardinalidad estructural persistente.

#### Requisitos Relacionados
RF-001–RF-003; RNF-001, RNF-002, RNF-019, RNF-020.

#### Casos de Uso Relacionados
CU-001–CU-003.

### ServicioReporte

#### Responsabilidad
Aplicar criterios de periodo y propietario, agregar movimientos, producir reporte comparativo y delegar serialización a adaptadores de exportación.

#### Atributos
Sin estado de negocio persistente. Colaboradores: repositorios de movimientos y reportes, reloj y exportadores.

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| generar | usuario: Usuario, periodo: Periodo | Reporte |
| comparar | usuario: Usuario, periodos: List<Periodo> | List<Reporte> |
| exportar | reporte: Reporte, formato: FormatoExportacion | Exportable |

#### Relaciones
Dependencia hacia Movimiento, Categoria, Periodo y Reporte. Exporta exclusivamente el reporte autorizado para el usuario solicitante.

#### Cardinalidades
Dependencia de uso, sin cardinalidad estructural persistente.

#### Requisitos Relacionados
RF-023–RF-030, RF-039; RNF-001, RNF-008, RNF-013.

#### Casos de Uso Relacionados
CU-023–CU-030, CU-039.

### MotorRecomendaciones

#### Responsabilidad
Derivar recomendaciones explicables a partir de indicadores agregados disponibles, aplicando reglas deterministas y vigencia. No ejecuta operaciones financieras en nombre del usuario.

#### Atributos
Sin estado de negocio persistente. Reglas activas y versión del algoritmo son configuración de despliegue.

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| generarPara | usuario: Usuario, corte: LocalDate | List<Recomendacion> |
| evaluarPresupuesto | presupuesto: Presupuesto | List<IndicadorFinanciero> |
| evaluarMeta | meta: Meta | List<IndicadorFinanciero> |
| explicarIndicadores | indicadores: List<IndicadorFinanciero> | String |

#### Relaciones
Dependencia de lectura hacia Presupuesto, Meta, Reporte y movimientos agregados; crea Recomendacion para un Usuario. No cambia montos o estado de las fuentes.

#### Cardinalidades
Dependencia de uso, sin cardinalidad estructural persistente.

#### Requisitos Relacionados
RF-033, RF-014–RF-015, RF-021–RF-029; RNF-001, RNF-008, RNF-019.

#### Casos de Uso Relacionados
CU-033, CU-014–CU-015, CU-021–CU-029.

### ServicioAuditoria

#### Responsabilidad
Recibir eventos de acciones relevantes, normalizar metadatos seguros y ofrecer consultas autorizadas con filtros/paginación. No ofrece operaciones de edición o borrado de evidencia.

#### Atributos
Sin estado de negocio persistente. Colaboradores: repositorio append-only, reloj y contexto de correlación.

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| registrarEvento | evento: AuditEvent | Auditoria |
| consultar | criterio: CriterioAuditoria | Page<Auditoria> |
| verificarCadena | rango: Periodo | ResultadoIntegridad |

#### Relaciones
Dependencia desde servicios de autenticación, administración y finanzas; interacción con Auditoria y Usuario actor. La emisión es parte del flujo de las operaciones críticas, con manejo de consistencia explícito.

#### Cardinalidades
Dependencia de uso; ServicioAuditoria administra conceptualmente `0..*` eventos Auditoria.

#### Requisitos Relacionados
RF-038, RNF-018, RNF-020; RF-006–RF-007, RF-020, RF-034–RF-037.

#### Casos de Uso Relacionados
CU-038, CU-006–CU-007, CU-020, CU-034–CU-037, CU-043.

### ServicioGenesis

#### Responsabilidad
Resolver, validar y entregar artefactos documentales versionados a la interfaz Génesis, manteniendo la asociación entre fuentes editables, requisitos de línea base y renders.

#### Atributos
Sin estado de negocio persistente. Colaboradores: catálogo de artefactos y resolvedor seguro de recursos estáticos.

#### Métodos
| Nombre | Parámetros | Retorno |
|---|---|---|
| listarDocumentos | tipo: TipoDocumento? | List<DocumentoGenesis> |
| obtenerDiagrama | id: ArtifactId, formato: FormatoDocumento | URI |
| validarTrazabilidad | id: ArtifactId | ResultadoValidacion |

#### Relaciones
Dependencia hacia DocumentoGenesis y DiagramaGenesis. Lee el catálogo documental; no genera ni altera requisitos, casos de uso o reglas.

#### Cardinalidades
Dependencia de uso; un ServicioGenesis puede resolver `0..*` documentos.

#### Requisitos Relacionados
RF-040–RF-042; RNF-004, RNF-009, RNF-010, RNF-012, RNF-015.

#### Casos de Uso Relacionados
CU-040–CU-042.

## 4. Vistas de diagramas

Cada vista tiene fuentes hermanas bajo `docs/diagramas/uml/<vista>/`: archivo `.puml` editable y archivo `.mmd` para Mermaid. Las fuentes contienen las mismas clases, atributos, operaciones y relaciones de la vista. Las cardinalidades aparecen en los extremos de asociaciones; dependencias de uso no tienen cardinalidad estructural. Los formatos fuente son la referencia para renderizar imágenes.

### 4.1 UML-General

**Explicación:** vista de contexto estático de todas las clases del dominio, servicios coordinadores y colaboraciones principales. Se conserva deliberadamente el límite entre entidades financieras, servicios de aplicación y artefactos de Génesis. Las relaciones más densas se distribuyen espacialmente para hacer legibles las áreas sin convertir cada uso en una asociación persistente.

**PlantUML:** `docs/diagramas/uml/general/UML-General.puml`  
**Mermaid:** `docs/diagramas/uml/general/UML-General.mmd`  
**Render:** ![UML-General](../../../docs/diagramas/uml/general/UML-General.svg)
### 4.2 UML-Dominio

**Explicación:** concentra Usuario, Movimiento, Categoria, Periodo, Presupuesto, Meta y AporteMeta, junto con Reporte y MotorRecomendaciones como consumidores de indicadores. Explicita propiedad, cardinalidades, composición del historial de aportes y dependencia de actualización del consumo.

**PlantUML:** `docs/diagramas/uml/dominio/UML-Dominio.puml`  
**Mermaid:** `docs/diagramas/uml/dominio/UML-Dominio.mmd`  
**Render:** ![UML-Dominio](../../../docs/diagramas/uml/dominio/UML-Dominio.svg)
### 4.3 UML-Seguridad

**Explicación:** muestra identidad, rol, permisos, sesión, servicio de autenticación y auditoría. El enlace lógico entre Auditoria y el recurso afectado se representa como dato tipado, no como asociación referencial polimórfica. Los eventos pueden tener actor nulo cuando son eventos del sistema.

**PlantUML:** `docs/diagramas/uml/seguridad/UML-Seguridad.puml`  
**Mermaid:** `docs/diagramas/uml/seguridad/UML-Seguridad.mmd`  
**Render:** ![UML-Seguridad](../../../docs/diagramas/uml/seguridad/UML-Seguridad.svg)
### 4.4 UML-Administracion

**Explicación:** muestra los contenidos educativos administrables (Curso y Consejo), las capacidades concedidas al Usuario por Rol y la emisión/consulta de Auditoria. No crea una entidad Administrador paralela: el actor administrativo sigue siendo Usuario y sus acciones deben estar autorizadas por Rol.

**PlantUML:** `docs/diagramas/uml/administracion/UML-Administracion.puml`  
**Mermaid:** `docs/diagramas/uml/administracion/UML-Administracion.mmd`  
**Render:** ![UML-Administracion](../../../docs/diagramas/uml/administracion/UML-Administracion.svg)
### 4.5 UML-Genesis

**Explicación:** representa catálogo, documentos, especialización de diagramas y servicio de consulta. Las referencias a requisitos mantienen trazabilidad documental y no equivalen a relaciones de dominio financiero. El render se resuelve desde una fuente editable versionada.

**PlantUML:** `docs/diagramas/uml/genesis/UML-Genesis.puml`  
**Mermaid:** `docs/diagramas/uml/genesis/UML-Genesis.mmd`  
**Render:** ![UML-Genesis](../../../docs/diagramas/uml/genesis/UML-Genesis.svg)
## 5. Trazabilidad de clases

| Área | Clases principales | Requisitos funcionales | Casos de uso |
|---|---|---|---|
| Identidad y acceso | Usuario, Rol, Sesion, ServicioAutenticacion | RF-001–RF-003, RF-034 | CU-001–CU-003, CU-034 |
| Movimientos y categorías | Movimiento, Categoria | RF-004–RF-010, RF-026, RF-035 | CU-004–CU-010, CU-026, CU-035 |
| Presupuestos | Presupuesto, Periodo | RF-011–RF-016 | CU-011–CU-016 |
| Metas | Meta, AporteMeta | RF-017–RF-022 | CU-017–CU-022 |
| Analítica | Reporte, ServicioReporte | RF-023–RF-030, RF-039 | CU-023–CU-030, CU-039 |
| Educación y personalización | Curso, Consejo, Recomendacion, MotorRecomendaciones | RF-031–RF-033, RF-036–RF-037 | CU-031–CU-033, CU-036–CU-037 |
| Evidencia | Auditoria, ServicioAuditoria | RF-038, RNF-018, RNF-020 | CU-038; eventos asociados a CU-006, CU-007, CU-020, CU-034–CU-037 |
| Documentación del sistema | DocumentoGenesis, DiagramaGenesis, ServicioGenesis | RF-040–RF-042 | CU-040–CU-042 |

## 6. Decisiones de dominio y límites

1. **Propiedad financiera:** toda operación personal pertenece a un Usuario; los servicios deben aplicar aislamiento por identidad antes de consultar o modificarla.
2. **Monto y sentido:** Movimiento almacena monto positivo y tipo separado. Los agregados calculan ingreso/gasto por tipo, evitando signos ambiguos.
3. **Presupuesto derivado:** `gastadoCOP`, `porcentajeUso` y `estado` son proyecciones calculadas a partir de gastos aplicables. La implementación puede cachearlas, pero debe mantener consistencia ante cambios de movimiento.
4. **Ahorro explicable:** `ahorradoCOP` en Meta se deriva de AporteMeta. Ajustes y bajas deben preservar evidencia según auditoría y política de retención.
5. **Reportes reproducibles:** cada Reporte lleva un periodo y fecha de generación. Si se persiste un snapshot, su semántica histórica debe distinguirse de una consulta recalculada.
6. **Recomendaciones no ejecutables:** MotorRecomendaciones devuelve información explicable, nunca ejecuta transferencias, altera un presupuesto ni registra movimientos.
7. **Catálogo administrable:** categorías, cursos y consejos se desactivan/retiran para evitar romper referencias históricas; los detalles de retención se concretarán en reglas de negocio y diseño persistente.
8. **Auditoría:** los eventos no se editan ni eliminan desde funciones de negocio. Para correcciones se registra un evento compensatorio; el detalle excluye secretos, tokens y credenciales.
9. **Génesis como lector:** ServicioGenesis sirve artefactos versionados y resuelve fuentes/renders; no modifica la línea base documental desde la interfaz.

## 7. Derivación posterior a diseño de datos

Antes de derivar DER o `schema.sql`, se deben resolver mediante las reglas de negocio: política de baja lógica/retención, unicidad de correo normalizado, granularidad exacta de Periodo, tratamiento de categorías personales/globales, definición de tasa de ahorro cuando ingresos son cero, y atomicidad entre cambios financieros y auditoría. En esta etapa no se fijan claves físicas ni tipos SQL. Los value objects y estructuras calculadas (Periodo, permisos, series, agregados y evidencias) deberán normalizarse según sus reglas de persistencia definitivas.

