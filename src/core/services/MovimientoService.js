import { api } from '../utils/apiClient.js';
export default class MovimientoService {
  list(filters = {}) { return api('/movimientos', { query: filters }); }
  save(value) {
    const body = { ...value, categoriaId: Number(value.categoriaId), tipo: String(value.tipo).toUpperCase(), montoCop: Number(value.montoCop ?? value.monto) };
    delete body.id;
    return api(value.id ? `/movimientos/${value.id}` : '/movimientos', { method: value.id ? 'PUT' : 'POST', body });
  }
  delete(id) { return api(`/movimientos/${id}`, { method: 'DELETE' }); }
}
