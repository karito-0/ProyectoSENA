export default class Categoria {
  constructor({ id = null, nombre, tipo = 'gasto', color = '#15569B', activa = true }) { Object.assign(this, { id, nombre, tipo, color, activa }); }
  getId() { return this.id; } setId(v) { this.id = v; }
  getNombre() { return this.nombre; } setNombre(v) { this.nombre = v; }
  getTipo() { return this.tipo; } setTipo(v) { this.tipo = v; }
  getColor() { return this.color; } setColor(v) { this.color = v; }
  getActiva() { return this.activa; } setActiva(v) { this.activa = Boolean(v); }
}
