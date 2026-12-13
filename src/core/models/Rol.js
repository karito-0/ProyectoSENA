export default class Rol {
  constructor({ id = null, nombre, descripcion = '' }) { Object.assign(this, { id, nombre, descripcion }); }
  getId() { return this.id; } setId(v) { this.id = v; }
  getNombre() { return this.nombre; } setNombre(v) { this.nombre = v; }
  getDescripcion() { return this.descripcion; } setDescripcion(v) { this.descripcion = v; }
}
