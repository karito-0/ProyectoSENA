export default class LoginValidator {
  static validate({ correo = '', password = '' }) { const errors = {}; if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo.trim())) errors.correo = 'Ingresa un correo válido.'; if (!password) errors.password = 'La contraseña es obligatoria.'; return { valid: Object.keys(errors).length === 0, errors }; }
}
