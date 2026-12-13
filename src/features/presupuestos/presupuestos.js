import AuthService from '../../core/services/AuthService.js';
import PresupuestoService from '../../core/services/PresupuestoService.js';
import { api } from '../../core/utils/apiClient.js';
import { formatCOP } from '../../core/utils/currency.js';

const auth = new AuthService();
if (!auth.currentUser()) location.href = '../auth/login.html';
const service = new PresupuestoService();
const form = document.querySelector('form');
const list = document.querySelector('[data-list]');
const categoryInput = form.elements.categoriaId;
const categorySelect = document.createElement('select');
categorySelect.name = categoryInput.name; categorySelect.required = true;
categoryInput.replaceWith(categorySelect);
let budgets = [];
let categories = [];

async function initCategories() {
  categories = await api('/categorias?tipo=GASTO');
  categorySelect.replaceChildren(new Option('Selecciona una categoría', ''));
  categories.forEach((item) => categorySelect.add(new Option(item.nombre, item.id)));
}

function monthLabel(periodoInicio) {
  if (!periodoInicio) return '';
  const [year, month] = String(periodoInicio).slice(0, 7).split('-').map(Number);
  return new Date(year, month - 1, 1).toLocaleDateString('es-CO', { month: 'long', year: 'numeric' });
}

function render() {
  list.replaceChildren();
  list.classList.add('budget-grid');
  if (!budgets.length) {
    const empty = document.createElement('div');
    empty.className = 'budget-empty';
    empty.innerHTML = `
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="2" y="6" width="20" height="14" rx="3"/><path d="M2 10h20"/><path d="M16 15h2"/></svg>
      <strong>Aún no tienes presupuestos</strong>
      <p>Crea tu primer presupuesto mensual para controlar tus gastos por categoría.</p>`;
    list.append(empty);
    return;
  }
  budgets.forEach((budget) => {
    const card = document.createElement('article');
    card.className = 'budget-item';

    const head = document.createElement('div');
    head.className = 'budget-item-head';
    const title = document.createElement('h3');
    title.textContent = categories.find((item) => String(item.id) === String(budget.categoriaId))?.nombre || `Categoría ${budget.categoriaId}`;
    const state = document.createElement('span');
    const estado = String(budget.estado || 'OK').toLowerCase();
    state.className = `budget-badge status-${estado}`;
    state.textContent = budget.estado;
    head.append(title, state);

    const period = document.createElement('p');
    period.className = 'budget-period';
    period.textContent = monthLabel(budget.periodoInicio);

    const amounts = document.createElement('p');
    amounts.className = 'budget-amounts';
    amounts.innerHTML = `<strong>${formatCOP(budget.gastadoCop)}</strong> gastados de ${formatCOP(budget.montoLimiteCop)}`;

    const pct = Math.min(100, Number(budget.porcentaje) || 0);
    const track = document.createElement('div');
    track.className = 'budget-progress';
    const bar = document.createElement('span');
    bar.className = `progress-fill status-${estado}`;
    bar.style.width = `${pct}%`;
    track.append(bar);

    const pctText = document.createElement('p');
    pctText.className = 'budget-pct';
    pctText.textContent = `${Math.round(Number(budget.porcentaje) || 0)}% del límite consumido`;

    const actions = document.createElement('div');
    actions.className = 'budget-actions';
    const edit = document.createElement('button');
    edit.type = 'button'; edit.className = 'row-action'; edit.textContent = 'Editar'; edit.dataset.edit = budget.id;
    const remove = document.createElement('button');
    remove.type = 'button'; remove.className = 'row-action danger'; remove.textContent = 'Eliminar'; remove.dataset.delete = budget.id;
    actions.append(edit, remove);

    card.append(head, period, amounts, track, pctText, actions);
    list.append(card);
  });
}

async function refresh() { budgets = await service.list(); render(); }
form.addEventListener('submit', async (event) => {
  event.preventDefault();
  try { await service.save(Object.fromEntries(new FormData(form))); form.reset(); await refresh(); }
  catch (error) { alert(error.message); }
});
list.addEventListener('click', async (event) => {
  try {
    const id = event.target.dataset.edit;
    if (id) {
      const item = budgets.find((budget) => String(budget.id) === id);
      const monto = prompt('Nuevo límite en COP', item.montoLimiteCop);
      if (monto) await service.save({ ...item, montoLimiteCop: monto, periodo: item.periodoInicio.slice(0, 7) });
    }
    const remove = event.target.dataset.delete;
    if (remove && confirm('¿Eliminar este presupuesto?')) await service.delete(remove);
    await refresh();
  } catch (error) { alert(error.message); }
});
document.querySelector('[data-logout]')?.addEventListener('click', async () => { await auth.logout(); location.href = '../auth/login.html'; });

const navToggle = document.querySelector('[data-nav-toggle]');
const sidebar = document.querySelector('.pres-sidebar');
const backdrop = document.querySelector('[data-nav-backdrop]');

function setNav(open) {
  sidebar?.classList.toggle('open', open);
  backdrop?.toggleAttribute('hidden', !open);
  navToggle?.setAttribute('aria-expanded', String(open));
}

navToggle?.addEventListener('click', () => setNav(!sidebar.classList.contains('open')));
backdrop?.addEventListener('click', () => setNav(false));
sidebar?.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => setNav(false)));

initCategories().then(refresh).catch((error) => { list.textContent = error.message; });
