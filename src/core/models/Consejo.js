export default class Consejo {
  constructor({ id = null, titulo, contenido, categoria = 'general', publicado = true }) { Object.assign(this, { id, titulo, contenido, categoria, publicado }); }
  getId() { return this.id; } setId(v) { this.id = v; }
  getTitulo() { return this.titulo; } setTitulo(v) { this.titulo = v; }
  getContenido() { return this.contenido; } setContenido(v) { this.contenido = v; }
  getCategoria() { return this.categoria; } setCategoria(v) { this.categoria = v; }
  getPublicado() { return this.publicado; } setPublicado(v) { this.publicado = Boolean(v); }
}
