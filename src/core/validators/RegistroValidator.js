export default class RegistroValidator {
  static validate({ nombre = '', correo = '', password = '', confirmacion = '' }) { const errors = {}; if (nombre.trim().length < 2) errors.nombre = 'Escribe tu nombre (mínimo 2 caracteres).'; if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo.trim())) errors.correo = 'Ingresa un correo válido.'; if (password.length < 8) errors.password = 'Usa al menos 8 caracteres.'; if (password !== confirmacion) errors.confirmacion = 'Las contraseñas no coinciden.'; return { valid: Object.keys(errors).length === 0, errors }; }
}
