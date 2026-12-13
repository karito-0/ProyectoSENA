import { api, session } from '../utils/apiClient.js';
export default class ReporteService {
  summary(desde, hasta) { return api('/reportes/resumen', { query: { desde, hasta } }); }
  list() { return api('/reportes'); }
  create(desde, hasta, granularidad = 'MES') { return api('/reportes', { method: 'POST', body: { desde, hasta, granularidad } }); }
  async export(desde, hasta) {
    const base = (window.FINANSMART_API_URL || 'http://localhost:8080/api').replace(/\/$/, '');
    const response = await fetch(`${base}/reportes/exportar?desde=${desde}&hasta=${hasta}`, { headers: { Authorization: `Bearer ${session.token()}` } });
    if (!response.ok) throw new Error('No fue posible exportar el reporte.');
    return response.blob();
  }
}
