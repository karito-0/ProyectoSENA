import AuthService from '../../core/services/AuthService.js';
import MovimientoService from '../../core/services/MovimientoService.js';
import { api } from '../../core/utils/apiClient.js';
import MovimientoValidator from '../../core/validators/MovimientoValidator.js';
import { formatCOP } from '../../core/utils/currency.js';

const auth = new AuthService();
if (!auth.currentUser()) location.href = '../auth/login.html';
const service = new MovimientoService();
const form = document.querySelector('#movement-form');
const list = document.querySelector('#movement-list');
const search = document.querySelector('#search');
const categorySelect = form.elements.categoriaId;
const tipoSelect = form.elements.tipo;
let editing = null;
let rows = [];
let categories = [];
const filters = document.createElement('div');
filters.className = 'movement-filters';
filters.innerHTML = '<div class="filters-grid"><label>Tipo<select name="filterType"><option value="">Todos los tipos</option><option value="INGRESO">Ingresos</option><option value="GASTO">Gastos</option></select></label><label>Categoría<select name="filterCategory"><option value="">Todas las categorías</option></select></label><label>Desde<input name="filterFrom" type="date"></label><label>Hasta<input name="filterTo" type="date"></label></div><button type="button" class="filters-clear" data-clear-filters>Limpiar filtros</button>';
document.querySelector('#filters-slot').appendChild(filters);

function message(text, isError = false) {
  const output = document.querySelector('[data-message]');
  output.textContent = text;
  output.setAttribute('role', isError ? 'alert' : 'status');
}

async function loadCategories() {
  const selectedType = form.elements.tipo.value.toUpperCase();
  categories = await api('/categorias');
  const current = categorySelect.value;
  categorySelect.replaceChildren(new Option('Selecciona una categoría', ''));
  categories.filter((item) => item.tipoMovimiento === selectedType).forEach((category) => {
    categorySelect.add(new Option(category.nombre, category.id));
  });
  if (categories.some((item) => String(item.id) === current && item.tipoMovimiento === selectedType)) categorySelect.value = current;
  const filterCategory = filters.querySelector('[name="filterCategory"]');
  const selectedCategory = filterCategory.value;
  filterCategory.replaceChildren(new Option('Todas las categorías', ''));
  categories.forEach((category) => filterCategory.add(new Option(category.nombre, category.id)));
  filterCategory.value = selectedCategory;
}

function cell(text, className = '') {
  const td = document.createElement('td');
  if (className) td.className = className;
  td.textContent = text;
  return td;
}

function render() {
  const query = search.value.trim().toLocaleLowerCase('es-CO');
  const filtered = rows.filter((item) => `${item.descripcion} ${item.tipo} ${item.categoriaNombre || ''}`.toLocaleLowerCase('es-CO').includes(query));
  list.replaceChildren();
  if (!filtered.length) {
    const empty = document.createElement('tr');
    const td = document.createElement('td');
    td.colSpan = 6;
    td.innerHTML = '<div class="mov-empty"><strong>Sin movimientos</strong><span>Ajusta los filtros o registra un nuevo movimiento.</span></div>';
    empty.append(td);
    list.append(empty);
    return;
  }
  for (const item of filtered) {
    const row = document.createElement('tr');
    const isExpense = item.tipo === 'GASTO';
    row.className = isExpense ? 'mov-gasto' : 'mov-ingreso';
    const categoryName = categories.find((category) => String(category.id) === String(item.categoriaId))?.nombre || item.categoriaNombre || String(item.categoriaId);
    const dateText = item.fecha ? new Date(`${item.fecha}T12:00:00`).toLocaleDateString('es-CO', { day: 'numeric', month: 'short', year: 'numeric' }) : item.fecha;

    row.append(cell(dateText, 'cell-date'));

    const catCell = document.createElement('td');
    const badge = document.createElement('span');
    badge.className = `cat-badge ${isExpense ? 'badge-expense' : 'badge-income'}`;
    badge.textContent = categoryName;
    catCell.append(badge);
    row.append(catCell);

    row.append(cell(item.descripcion, 'cell-desc'));
    row.append(cell(isExpense ? 'Gasto' : 'Ingreso', 'cell-type'));

    const amountCell = document.createElement('td');
    const amount = document.createElement('strong');
    amount.className = `mov-amount ${isExpense ? 'amount-expense' : 'amount-income'}`;
    amount.textContent = `${isExpense ? '−' : '+'}${formatCOP(item.montoCop)}`;
    amountCell.append(amount);
    row.append(amountCell);

    const actions = document.createElement('td');
    actions.className = 'cell-actions';
    const edit = document.createElement('button');
    edit.type = 'button'; edit.className = 'row-action'; edit.textContent = 'Editar'; edit.dataset.edit = item.id;
    const remove = document.createElement('button');
    remove.type = 'button'; remove.className = 'row-action danger'; remove.textContent = 'Eliminar'; remove.dataset.delete = item.id;
    actions.append(edit, remove);
    row.append(actions);
    list.append(row);
  }
}

async function refresh() { rows = await service.list({ desde: filters.querySelector('[name="filterFrom"]').value, hasta: filters.querySelector('[name="filterTo"]').value, tipo: filters.querySelector('[name="filterType"]').value, categoriaId: filters.querySelector('[name="filterCategory"]').value }); render(); }

const tipoPills = [...document.querySelectorAll('.tipo-pill')];
function syncTipoPills() {
  const value = tipoSelect.value;
  tipoPills.forEach((pill) => pill.classList.toggle('active', pill.dataset.tipo === value));
}
tipoPills.forEach((pill) => pill.addEventListener('click', () => {
  tipoSelect.value = pill.dataset.tipo;
  syncTipoPills();
  tipoSelect.dispatchEvent(new Event('change', { bubbles: true }));
}));
tipoSelect.addEventListener('change', syncTipoPills);
syncTipoPills();

tipoSelect.addEventListener('change', () => loadCategories().catch((error) => message(error.message, true)));
form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const value = Object.fromEntries(new FormData(form));
  const check = MovimientoValidator.validate({ ...value, tipo: value.tipo.toLowerCase(), monto: value.montoCop ?? value.monto });
  if (!check.valid) { message(Object.values(check.errors)[0], true); return; }
  const submit = form.querySelector('button[type="submit"]');
  const originalText = submit.textContent;
  submit.disabled = true;
  submit.textContent = 'Guardando…';
  try {
    await service.save({ ...value, id: editing, tipo: value.tipo.toUpperCase(), montoCop: value.monto });
    editing = null; form.reset(); syncTipoPills(); await loadCategories(); await refresh(); message('Movimiento guardado.');
  } catch (error) { message(error.message, true); }
  finally { submit.disabled = false; submit.textContent = originalText; }
});

list.addEventListener('click', async (event) => {
  const id = event.target.dataset.delete;
  try {
    if (id) { await service.delete(id); await refresh(); message('Movimiento eliminado.'); }
    const editId = event.target.dataset.edit;
    if (editId) {
      const item = rows.find((movement) => String(movement.id) === editId);
      if (!item) return;
      editing = item.id;
      tipoSelect.value = item.tipo.toLowerCase();
      syncTipoPills();
      await loadCategories();
      form.elements.categoriaId.value = item.categoriaId;
      form.elements.fecha.value = item.fecha;
      form.elements.descripcion.value = item.descripcion;
      form.elements.monto.value = item.montoCop;
      message('Edita los datos y guarda los cambios.');
    }
  } catch (error) { message(error.message, true); }
});

filters.addEventListener('click', (event) => {
  if (!event.target.matches('[data-clear-filters]')) return;
  filters.querySelector('[name="filterType"]').value = '';
  filters.querySelector('[name="filterFrom"]').value = '';
  filters.querySelector('[name="filterTo"]').value = '';
  filters.querySelector('[name="filterCategory"]').value = '';
  refresh().catch((error) => message(error.message, true));
});
filters.addEventListener('change', () => refresh().catch((error) => message(error.message, true)));
search.addEventListener('input', render);

document.querySelector('[data-logout]')?.addEventListener('click', async () => { await auth.logout(); location.href = '../auth/login.html'; });

const navToggle = document.querySelector('[data-nav-toggle]');
const sidebar = document.querySelector('.mov-sidebar');
const backdrop = document.querySelector('[data-nav-backdrop]');

function setNav(open) {
  sidebar?.classList.toggle('open', open);
  backdrop?.toggleAttribute('hidden', !open);
  navToggle?.setAttribute('aria-expanded', String(open));
}

navToggle?.addEventListener('click', () => setNav(!sidebar.classList.contains('open')));
backdrop?.addEventListener('click', () => setNav(false));
sidebar?.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => setNav(false)));

loadCategories().then(refresh).catch((error) => message(error.message, true));
