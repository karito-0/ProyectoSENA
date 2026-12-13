export const formatDate = (value, options = {}) => new Intl.DateTimeFormat('es-CO', { dateStyle: 'medium', timeZone: 'UTC', ...options }).format(new Date(`${String(value).slice(0, 10)}T12:00:00Z`));
export const todayISO = () => new Date().toISOString().slice(0, 10);
