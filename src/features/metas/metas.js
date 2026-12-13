import AuthService from '../../core/services/AuthService.js';
import MetaService from '../../core/services/MetaService.js';
import MetaValidator from '../../core/validators/MetaValidator.js';
import { formatCOP } from '../../core/utils/currency.js';
import { goalPercent, monthlyContribution } from '../../core/utils/calculations.js';

const auth = new AuthService();
if (!auth.currentUser()) location.href = '../auth/login.html';
const service = new MetaService();
const form = document.querySelector('form');
const list = document.querySelector('[data-list]');
form.elements.fechaLimite.required = true;
let goals = [];

function text(tag, value, className = '') { const node = document.createElement(tag); node.textContent = value; if (className) node.className = className; return node; }

function deadlineInfo(fechaObjetivo) {
  if (!fechaObjetivo) return { label: '', tone: '' };
  const days = Math.ceil((new Date(`${fechaObjetivo}T00:00:00`) - new Date()) / 86400000);
  const date = new Date(`${fechaObjetivo}T12:00:00`).toLocaleDateString('es-CO', { day: 'numeric', month: 'short', year: 'numeric' });
  if (days < 0) return { label: `Venció el ${date}`, tone: 'overdue' };
  if (days === 0) return { label: 'Vence hoy', tone: 'soon' };
  if (days <= 30) return { label: `${days} días restantes · ${date}`, tone: 'soon' };
  return { label: `Límite: ${date}`, tone: '' };
}

async function render() {
  goals = await service.list();
  list.replaceChildren();
  if (!goals.length) {
    const empty = document.createElement('div');
    empty.className = 'goal-empty';
    empty.innerHTML = `
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="10"/><circle cx="12" cy="12" r="6"/><circle cx="12" cy="12" r="2"/></svg>
      <strong>Aún no tienes metas de ahorro</strong>
      <p>Define tu primer objetivo y empieza a construir tu futuro financiero.</p>`;
    list.append(empty);
    return;
  }
  for (const goal of goals) {
    const card = document.createElement('article'); card.className = 'goal-item';

    const head = document.createElement('div'); head.className = 'goal-item-head';
    const deadline = deadlineInfo(goal.fechaObjetivo);
    const badge = text('span', deadline.label || 'Sin fecha límite', `goal-badge ${deadline.tone}`.trim());
    head.append(text('h2', goal.nombre, 'goal-name'), badge);

    const amounts = document.createElement('p'); amounts.className = 'goal-amounts';
    amounts.innerHTML = `<strong>${formatCOP(goal.ahorradoCop)}</strong> ahorrados de ${formatCOP(goal.objetivoCop)}`;

    const pct = Math.min(100, goalPercent(goal.ahorradoCop, goal.objetivoCop));
    const track = document.createElement('div'); track.className = 'goal-progress';
    const bar = document.createElement('span'); bar.className = 'goal-fill'; bar.style.width = `${pct}%`; track.append(bar);

    const pctText = text('p', `${Math.round(goalPercent(goal.ahorradoCop, goal.objetivoCop))}% completado`, 'goal-pct');

    const months = Math.max(1, Math.ceil((new Date(`${goal.fechaObjetivo}T00:00:00`) - new Date()) / (30 * 86400000)));
    const suggested = text('p', `Aporte sugerido: ${formatCOP(monthlyContribution(goal.objetivoCop, goal.ahorradoCop, months))}`, 'goal-suggested');

    const actions = document.createElement('div'); actions.className = 'goal-actions';
    const add = document.createElement('button'); add.type = 'button'; add.className = 'row-action primary'; add.dataset.add = goal.id; add.textContent = 'Registrar ahorro';
    const history = document.createElement('button'); history.type = 'button'; history.className = 'row-action'; history.dataset.history = goal.id; history.textContent = 'Ver aportes';
    const edit = document.createElement('button'); edit.type = 'button'; edit.className = 'row-action'; edit.dataset.edit = goal.id; edit.textContent = 'Editar';
    const remove = document.createElement('button'); remove.type = 'button'; remove.className = 'row-action danger'; remove.dataset.delete = goal.id; remove.textContent = 'Eliminar';
    actions.append(add, history, edit, remove);

    card.append(head, amounts, track, pctText, suggested, actions);
    list.append(card);
  }
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const value = Object.fromEntries(new FormData(form));
  if (!value.fechaLimite) { form.elements.fechaLimite.focus(); return; }
  const check = MetaValidator.validate(value);
  if (!check.valid) { alert(Object.values(check.errors)[0]); return; }
  try { await service.save(value); form.reset(); await render(); }
  catch (error) { alert(error.message); }
});

list.addEventListener('click', async (event) => {
  try {
    const id = event.target.dataset.add;
    if (id) { const amount = Number(prompt('¿Cuánto ahorraste? (COP)')); if (amount > 0) await service.contribute(id, amount); }
    const historyId = event.target.dataset.history;
    if (historyId) { const entries = await service.contributions(historyId); alert(entries.length ? entries.map((entry) => `${entry.fecha}: ${formatCOP(entry.montoCop)}${entry.nota ? ` — ${entry.nota}` : ''}`).join('\n') : 'Esta meta aún no tiene aportes.'); }
    const editId = event.target.dataset.edit;
    if (editId) {
      const goal = goals.find((item) => String(item.id) === editId);
      const nombre = prompt('Nombre de la meta', goal.nombre);
      const objetivoCop = prompt('Objetivo en COP', goal.objetivoCop);
      const fechaObjetivo = prompt('Fecha objetivo (AAAA-MM-DD)', goal.fechaObjetivo);
      if (nombre && objetivoCop && fechaObjetivo) await service.save({ ...goal, nombre, objetivoCop, fechaObjetivo });
    }
    const deleteId = event.target.dataset.delete;
    if (deleteId && confirm('¿Eliminar esta meta?')) await service.delete(deleteId);
    await render();
  } catch (error) { alert(error.message); }
});

document.querySelector('[data-logout]')?.addEventListener('click', async () => { await auth.logout(); location.href = '../auth/login.html'; });

const navToggle = document.querySelector('[data-nav-toggle]');
const sidebar = document.querySelector('.meta-sidebar');
const backdrop = document.querySelector('[data-nav-backdrop]');

function setNav(open) {
  sidebar?.classList.toggle('open', open);
  backdrop?.toggleAttribute('hidden', !open);
  navToggle?.setAttribute('aria-expanded', String(open));
}

navToggle?.addEventListener('click', () => setNav(!sidebar.classList.contains('open')));
backdrop?.addEventListener('click', () => setNav(false));
sidebar?.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => setNav(false)));

render().catch((error) => { list.textContent = error.message; });
