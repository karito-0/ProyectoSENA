export default class MetaValidator {
  static validate(value) { const errors = {}; if (!String(value.nombre || '').trim()) errors.nombre = 'Escribe un nombre para la meta.'; if (!Number.isFinite(Number(value.objetivo)) || Number(value.objetivo) <= 0) errors.objetivo = 'El objetivo debe ser mayor que cero.'; if (value.fechaLimite && Number.isNaN(Date.parse(value.fechaLimite))) errors.fechaLimite = 'La fecha no es válida.'; return { valid: !Object.keys(errors).length, errors }; }
}
