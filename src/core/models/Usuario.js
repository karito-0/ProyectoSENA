export default class Usuario {
  constructor({ id = null, nombre, correo, passwordHash = null, rolId = 1, activo = true, creadoEn = new Date().toISOString() }) {
    Object.assign(this, { id, nombre, correo, passwordHash, rolId, activo, creadoEn });
  }
  getId() { return this.id; } setId(value) { this.id = value; }
  getNombre() { return this.nombre; } setNombre(value) { this.nombre = value; }
  getCorreo() { return this.correo; } setCorreo(value) { this.correo = value; }
  getPasswordHash() { return this.passwordHash; } setPasswordHash(value) { this.passwordHash = value; }
  getRolId() { return this.rolId; } setRolId(value) { this.rolId = value; }
  getActivo() { return this.activo; } setActivo(value) { this.activo = Boolean(value); }
  getCreadoEn() { return this.creadoEn; } setCreadoEn(value) { this.creadoEn = value; }
  toJSON() { const { passwordHash, ...safe } = this; return safe; }
}
