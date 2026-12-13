import AuthService from '../../core/services/AuthService.js';
import MovimientoService from '../../core/services/MovimientoService.js';
import MetaService from '../../core/services/MetaService.js';
import { api } from '../../core/utils/apiClient.js';
import { formatCOP } from '../../core/utils/currency.js';

const auth = new AuthService();
const user = auth.currentUser();
if (!user) location.href = '../auth/login.html';
else {
  if (String(user.rol || '').toLowerCase() === 'administrador') {
    const nav = document.querySelector('.dashboard-sidebar nav');
    if (nav && !nav.querySelector('[href$="admin.html"]')) {
      const link = document.createElement('a');
      link.href = '../administrador/admin.html';
      link.innerHTML = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>Administración';
      nav.append(link);
    }
  }
  loadDashboard(user).catch((error) => { document.querySelector('.main-content').prepend(Object.assign(document.createElement('p'), { textContent: error.message, role: 'alert' })); });
}

async function loadDashboard(user) {
  document.querySelector('[data-user-name]').textContent = user.nombre.split(' ')[0];
  const [movements, goals, categories] = await Promise.all([new MovimientoService().list(), new MetaService().list(), api('/categorias')]);
  const income = movements.filter((m) => m.tipo === 'INGRESO').reduce((sum, m) => sum + Number(m.montoCop), 0);
  const expense = movements.filter((m) => m.tipo === 'GASTO').reduce((sum, m) => sum + Number(m.montoCop), 0);
  document.querySelector('[data-balance]').textContent = formatCOP(income - expense);
  document.querySelector('[data-income]').textContent = formatCOP(income);
  document.querySelector('[data-expense]').textContent = formatCOP(expense);
  document.querySelector('[data-goals]').textContent = goals.length;
  const list = document.querySelector('[data-recent]');
  list.replaceChildren();

  if (!movements.length) {
    const empty = document.createElement('li');
    empty.className = 'activity-empty';
    empty.innerHTML = `
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M3 3v18h18"/><path d="M7 14l4-4 3 3 5-6"/></svg>
      <strong>Aún no tienes movimientos</strong>
      <p>Registra tu primer ingreso o gasto para ver tu actividad aquí.</p>
      <a class="panel-link" href="../movimientos/movimientos.html">Registrar movimiento →</a>`;
    list.append(empty);
    return;
  }

  movements.slice(0, 5).forEach((movement) => {
    const item = document.createElement('li');

    const main = document.createElement('span');
    main.className = 'activity-main';

    const description = document.createElement('span');
    description.className = 'activity-desc';
    description.textContent = movement.descripcion;

    const meta = document.createElement('span');
    meta.className = 'activity-meta';
    const category = categories.find((c) => String(c.id) === String(movement.categoriaId))?.nombre || movement.categoriaNombre || 'Sin categoría';
    const date = movement.fecha ? new Date(`${movement.fecha}T12:00:00`).toLocaleDateString('es-CO', { day: 'numeric', month: 'short', year: 'numeric' }) : '';
    meta.textContent = [category, date].filter(Boolean).join(' · ');

    const amount = document.createElement('strong');
    const isExpense = movement.tipo === 'GASTO';
    amount.className = `activity-amount ${isExpense ? 'amount-expense' : 'amount-income'}`;
    amount.textContent = `${isExpense ? '−' : '+'}${formatCOP(movement.montoCop)}`;

    main.append(description, meta);
    item.append(main, amount);
    list.append(item);
  });
}

document.querySelector('[data-logout]')?.addEventListener('click', async () => { await auth.logout(); location.href = '../auth/login.html'; });

const navToggle = document.querySelector('[data-nav-toggle]');
const sidebar = document.querySelector('.dashboard-sidebar');
const backdrop = document.querySelector('[data-nav-backdrop]');

function setNav(open) {
  sidebar?.classList.toggle('open', open);
  backdrop?.toggleAttribute('hidden', !open);
  navToggle?.setAttribute('aria-expanded', String(open));
}

navToggle?.addEventListener('click', () => setNav(!sidebar.classList.contains('open')));
backdrop?.addEventListener('click', () => setNav(false));
sidebar?.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => setNav(false)));
