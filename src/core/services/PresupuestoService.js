import { api } from '../utils/apiClient.js';
export default class PresupuestoService {
  list() { return api('/presupuestos'); }
  save(value) {
    const [year, month] = String(value.periodo || '').split('-').map(Number);
    const end = new Date(Date.UTC(year, month, 1)).toISOString().slice(0, 10);
    const body = { categoriaId: Number(value.categoriaId), montoLimiteCop: Number(value.montoLimiteCop ?? value.monto), periodoInicio: value.periodoInicio || `${value.periodo}-01`, periodoFinExclusivo: value.periodoFinExclusivo || end, periodoGranularidad: value.periodoGranularidad || 'MES' };
    return api(value.id ? `/presupuestos/${value.id}` : '/presupuestos', { method: value.id ? 'PUT' : 'POST', body });
  }
  delete(id) { return api(`/presupuestos/${id}`, { method: 'DELETE' }); }
}
