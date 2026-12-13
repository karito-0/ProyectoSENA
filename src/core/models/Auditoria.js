export default class Auditoria {
  constructor({ id = null, usuarioId = null, accion, entidad, entidadId = null, detalle = {}, fecha = new Date().toISOString() }) { Object.assign(this, { id, usuarioId, accion, entidad, entidadId, detalle, fecha }); }
  getId() { return this.id; } setId(v) { this.id = v; }
  getUsuarioId() { return this.usuarioId; } setUsuarioId(v) { this.usuarioId = v; }
  getAccion() { return this.accion; } setAccion(v) { this.accion = v; }
  getEntidad() { return this.entidad; } setEntidad(v) { this.entidad = v; }
  getEntidadId() { return this.entidadId; } setEntidadId(v) { this.entidadId = v; }
  getDetalle() { return this.detalle; } setDetalle(v) { this.detalle = v; }
  getFecha() { return this.fecha; } setFecha(v) { this.fecha = v; }
}
