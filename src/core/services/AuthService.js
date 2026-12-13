import { api, session } from '../utils/apiClient.js';

export default class AuthService {
  async register({ nombre, correo, password }) {
    const result = await api('/auth/register', {
      method: 'POST',
      body: { nombreCompleto: nombre.trim(), correo: correo.trim(), password, zonaHoraria: Intl.DateTimeFormat().resolvedOptions().timeZone || 'America/Bogota' },
    });
    session.save(result);
    return session.user();
  }

  async login({ correo, password }) {
    const result = await api('/auth/login', { method: 'POST', body: { correo: correo.trim(), password } });
    session.save(result);
    return session.user();
  }

  async logout() {
    try { await api('/auth/logout', { method: 'POST' }); } finally { session.clear(); }
  }

  currentUser() { return session.user(); }

  requireSession() {
    const user = this.currentUser();
    if (!user) location.href = '../auth/login.html';
    return user;
  }
}
