const API_BASE = (window.FINANSMART_API_URL || 'http://localhost:8080/api').replace(/\/$/, '');
const TOKEN_KEY = 'finansmart:access-token';
const USER_KEY = 'finansmart:current-user';

export const session = {
  token: () => sessionStorage.getItem(TOKEN_KEY),
  user: () => {
    try { return JSON.parse(sessionStorage.getItem(USER_KEY) || 'null'); } catch { return null; }
  },
  save: (auth) => {
    sessionStorage.setItem(TOKEN_KEY, auth.token);
    sessionStorage.setItem(USER_KEY, JSON.stringify({
      ...auth.usuario,
      nombre: auth.usuario.nombreCompleto,
      rol: auth.usuario.rol.toLowerCase(),
    }));
  },
  clear: () => { sessionStorage.removeItem(TOKEN_KEY); sessionStorage.removeItem(USER_KEY); },
};

export async function api(path, { method = 'GET', body, headers = {}, query } = {}) {
  const url = new URL(`${API_BASE}${path}`);
  Object.entries(query || {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') url.searchParams.set(key, value);
  });
  const requestHeaders = new Headers(headers);
  if (body !== undefined) requestHeaders.set('Content-Type', 'application/json');
  if (session.token()) requestHeaders.set('Authorization', `Bearer ${session.token()}`);
  const response = await fetch(url, { method, headers: requestHeaders, body: body === undefined ? undefined : JSON.stringify(body) });
  if (response.status === 401) {
    session.clear();
    if (!location.pathname.endsWith('/login.html')) location.href = new URL('../../features/auth/login.html', import.meta.url).href;
  }
  if (response.status === 204) return null;
  const payload = await response.json().catch(() => null);
  if (!response.ok) throw new Error(payload?.mensaje || 'No fue posible completar la solicitud.');
  return payload;
}
