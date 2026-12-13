export default class Movimiento {
  constructor({ id = null, usuarioId, categoriaId, tipo = 'gasto', descripcion, monto, fecha = new Date().toISOString().slice(0, 10) }) { Object.assign(this, { id, usuarioId, categoriaId, tipo, descripcion, monto: Number(monto), fecha, moneda: 'COP' }); }
  getId() { return this.id; } setId(v) { this.id = v; }
  getUsuarioId() { return this.usuarioId; } setUsuarioId(v) { this.usuarioId = v; }
  getCategoriaId() { return this.categoriaId; } setCategoriaId(v) { this.categoriaId = v; }
  getTipo() { return this.tipo; } setTipo(v) { this.tipo = v; }
  getDescripcion() { return this.descripcion; } setDescripcion(v) { this.descripcion = v; }
  getMonto() { return this.monto; } setMonto(v) { this.monto = Number(v); }
  getFecha() { return this.fecha; } setFecha(v) { this.fecha = v; }
}
