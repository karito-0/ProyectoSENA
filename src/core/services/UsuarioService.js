import { api } from '../utils/apiClient.js';
export default class UsuarioService {
  list() { return api('/admin/users'); }
  get(id) { return api(`/admin/users/${id}`); }
  roles() { return api('/admin/roles'); }
  setRole(id, roleId) { return api(`/admin/users/${id}/role`, { method: 'PATCH', query: { roleId } }); }
  current() { return api('/users/me'); }
  updateProfile(value) { return api('/users/me', { method: 'PATCH', body: value }); }
  setActive(id, active) { return api(`/admin/users/${id}/active`, { method: 'PATCH', query: { value: active } }); }
  remove(id) { return api(`/admin/users/${id}`, { method: 'DELETE' }); }
}
