import { api } from '../utils/apiClient.js';

function localIsoDate(date = new Date()) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
}

export default class MetaService {
  list() { return api('/metas'); }
  save(value) {
    const body = { nombre: value.nombre, objetivoCop: Number(value.objetivoCop ?? value.objetivo), fechaObjetivo: value.fechaObjetivo ?? value.fechaLimite, estado: value.estado || 'ACTIVA' };
    return api(value.id ? `/metas/${value.id}` : '/metas', { method: value.id ? 'PUT' : 'POST', body });
  }
  delete(id) { return api(`/metas/${id}`, { method: 'DELETE' }); }
  contribute(id, montoCop, fecha = localIsoDate(), nota = null) { return api(`/metas/${id}/aportes`, { method: 'POST', body: { montoCop: Number(montoCop), fecha, nota } }); }
  contributions(id) { return api(`/metas/${id}/aportes`); }
}
