export default class Meta {
  constructor({ id = null, usuarioId, nombre, objetivo, ahorrado = 0, fechaLimite = null }) { Object.assign(this, { id, usuarioId, nombre, objetivo: Number(objetivo), ahorrado: Number(ahorrado), fechaLimite, moneda: 'COP' }); }
  getId() { return this.id; } setId(v) { this.id = v; }
  getUsuarioId() { return this.usuarioId; } setUsuarioId(v) { this.usuarioId = v; }
  getNombre() { return this.nombre; } setNombre(v) { this.nombre = v; }
  getObjetivo() { return this.objetivo; } setObjetivo(v) { this.objetivo = Number(v); }
  getAhorrado() { return this.ahorrado; } setAhorrado(v) { this.ahorrado = Number(v); }
  getFechaLimite() { return this.fechaLimite; } setFechaLimite(v) { this.fechaLimite = v; }
}
