export default class Reporte {
  constructor({ id = null, usuarioId, tipo, desde, hasta, datos = {} }) { Object.assign(this, { id, usuarioId, tipo, desde, hasta, datos, generadoEn: new Date().toISOString() }); }
  getId() { return this.id; } setId(v) { this.id = v; }
  getUsuarioId() { return this.usuarioId; } setUsuarioId(v) { this.usuarioId = v; }
  getTipo() { return this.tipo; } setTipo(v) { this.tipo = v; }
  getDesde() { return this.desde; } setDesde(v) { this.desde = v; }
  getHasta() { return this.hasta; } setHasta(v) { this.hasta = v; }
  getDatos() { return this.datos; } setDatos(v) { this.datos = v; }
}
