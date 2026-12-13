import { api } from '../utils/apiClient.js';
export default class PresupuestoService {
  list() { return api('/presupuestos'); }
  save(value) {
    let periodoInicio = value.periodoInicio;
    let periodoFinExclusivo = value.periodoFinExclusivo;
    if (!periodoInicio || !periodoFinExclusivo) {
      const [year, month] = String(value.periodo || '').split('-').map(Number);
      periodoInicio = periodoInicio || `${value.periodo}-01`;
      periodoFinExclusivo = periodoFinExclusivo || new Date(Date.UTC(year, month, 1)).toISOString().slice(0, 10);
    }
    const body = { categoriaId: Number(value.categoriaId), montoLimiteCop: Number(value.montoLimiteCop ?? value.monto), periodoInicio, periodoFinExclusivo, periodoGranularidad: value.periodoGranularidad || 'MES' };
    return api(value.id ? `/presupuestos/${value.id}` : '/presupuestos', { method: value.id ? 'PUT' : 'POST', body });
  }
  delete(id) { return api(`/presupuestos/${id}`, { method: 'DELETE' }); }
}
