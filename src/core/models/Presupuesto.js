export default class Presupuesto {
  constructor({ id = null, usuarioId, categoriaId, monto, periodo, gastado = 0 }) { Object.assign(this, { id, usuarioId, categoriaId, monto: Number(monto), periodo, gastado: Number(gastado), moneda: 'COP' }); }
  getId() { return this.id; } setId(v) { this.id = v; }
  getUsuarioId() { return this.usuarioId; } setUsuarioId(v) { this.usuarioId = v; }
  getCategoriaId() { return this.categoriaId; } setCategoriaId(v) { this.categoriaId = v; }
  getMonto() { return this.monto; } setMonto(v) { this.monto = Number(v); }
  getPeriodo() { return this.periodo; } setPeriodo(v) { this.periodo = v; }
  getGastado() { return this.gastado; } setGastado(v) { this.gastado = Number(v); }
}
