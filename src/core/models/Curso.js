export default class Curso {
  constructor({ id = null, titulo, descripcion = '', nivel = 'Inicial', duracionMinutos = 0, url = '', publicado = true }) { Object.assign(this, { id, titulo, descripcion, nivel, duracionMinutos, url, publicado }); }
  getId() { return this.id; } setId(v) { this.id = v; }
  getTitulo() { return this.titulo; } setTitulo(v) { this.titulo = v; }
  getDescripcion() { return this.descripcion; } setDescripcion(v) { this.descripcion = v; }
  getNivel() { return this.nivel; } setNivel(v) { this.nivel = v; }
  getDuracionMinutos() { return this.duracionMinutos; } setDuracionMinutos(v) { this.duracionMinutos = Number(v); }
  getUrl() { return this.url; } setUrl(v) { this.url = v; }
  getPublicado() { return this.publicado; } setPublicado(v) { this.publicado = Boolean(v); }
}
