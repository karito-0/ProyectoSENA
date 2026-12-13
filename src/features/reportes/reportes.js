import AuthService from '../../core/services/AuthService.js';
import ReporteService from '../../core/services/ReporteService.js';
import MovimientoService from '../../core/services/MovimientoService.js';
import { api } from '../../core/utils/apiClient.js';
import { formatCOP } from '../../core/utils/currency.js';

const auth = new AuthService();
if (!auth.currentUser()) location.href = '../auth/login.html';
const service = new ReporteService();
const movementService = new MovimientoService();
const root = document.querySelector('[data-report]');
const today = new Date();
const isoDay = (date) => `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
const monthStart = isoDay(new Date(today.getFullYear(), today.getMonth(), 1));
const monthEnd = isoDay(today);
const controls = document.createElement('form');
controls.className = 'report-controls';
controls.innerHTML = '<div class="controls-fields"><label>Desde<input name="desde" type="date" required></label><label>Hasta<input name="hasta" type="date" required></label></div><div class="controls-actions"><button class="button btn-primary" type="submit">Consultar periodo</button><button class="button btn-secondary" type="button" data-snapshot>Guardar reporte</button><button class="button btn-export" type="button" data-export><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><path d="M7 10l5 5 5-5"/><path d="M12 15V3"/></svg>Exportar CSV</button><p data-report-message role="status"></p></div>';
controls.elements.desde.value = monthStart;
controls.elements.hasta.value = monthEnd;
root.before(controls);

function el(tag, className, text) { const node = document.createElement(tag); if (className) node.className = className; if (text != null) node.textContent = text; return node; }

function panel(title, subtitle) {
  const node = el('article', 'report-panel');
  const head = el('div', 'report-panel-head');
  head.append(el('h2', '', title));
  if (subtitle) head.append(el('p', '', subtitle));
  node.append(head);
  return node;
}

function kpi(label, value, hint, icon, tone) {
  const card = el('article', 'kpi-card');
  const head = el('div', 'kpi-head');
  head.append(el('span', 'kpi-label', label));
  const iconBox = el('span', `kpi-icon ${tone}`);
  iconBox.innerHTML = icon;
  head.append(iconBox);
  card.append(head, el('strong', 'kpi-value', value), el('small', '', hint));
  return card;
}

const ICONS = {
  income: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 7l5 5-5 5"/><path d="M2 12h20"/></svg>',
  expense: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M7 17l5-5-5-5"/><path d="M2 12h20"/></svg>',
  balance: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2v20"/><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/></svg>',
  savings: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21l-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/></svg>',
};

async function render(desde, hasta) {
  const [summary, categories, movements] = await Promise.all([
    service.summary(desde, hasta), api('/categorias'), movementService.list({ desde, hasta }),
  ]);
  const categoryNames = new Map(categories.map((category) => [String(category.id), category.nombre]));
  root.replaceChildren();

  const kpis = el('section', 'report-kpis');
  const tasa = summary.tasaAhorro == null ? 'No disponible' : `${Number(summary.tasaAhorro).toFixed(1)}%`;
  kpis.append(
    kpi('Ingresos del periodo', formatCOP(summary.ingresosCop), 'Total registrado', ICONS.income, 'icon-green'),
    kpi('Gastos del periodo', formatCOP(summary.gastosCop), 'Total registrado', ICONS.expense, 'icon-red'),
    kpi('Balance neto', formatCOP(summary.balanceCop), 'Ingresos menos gastos', ICONS.balance, 'icon-blue'),
    kpi('Tasa de ahorro', tasa, 'Del ingreso del periodo', ICONS.savings, 'icon-amber'),
  );
  root.append(kpis);

  const grid = el('section', 'report-grid');

  const byCategory = panel('Gastos por categoría', 'Distribución del periodo consultado');
  const entries = Object.entries(summary.gastosPorCategoria || {});
  const maxAmount = Math.max(1, ...entries.map(([, amount]) => Number(amount)));
  if (!entries.length) {
    const empty = el('div', 'cat-empty');
    empty.innerHTML = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3v18h18"/><path d="M7 14l4-4 3 3 5-6"/></svg><strong>Sin gastos en este periodo</strong><span>Registra gastos para ver su distribución por categoría.</span>';
    byCategory.append(empty);
  } else {
    const list = el('ul', 'cat-list');
    entries.forEach(([id, amount]) => {
      const item = el('li', 'cat-item');
      const top = el('div', 'cat-item-top');
      top.append(el('span', 'cat-name', categoryNames.get(id) || `Categoría ${id}`), el('strong', 'cat-amount', formatCOP(amount)));
      const track = el('div', 'cat-track');
      const fill = el('span', 'cat-fill');
      fill.style.width = `${Math.max(3, Number(amount) * 100 / maxAmount)}%`;
      track.append(fill);
      item.append(top, track);
      list.append(item);
    });
    byCategory.append(list);
  }
  grid.append(byCategory);

  const trend = panel('Tendencia de seis meses', 'Comparativo mensual de ingresos y gastos');
  const legend = el('div', 'trend-legend');
  legend.innerHTML = '<span class="legend-item"><i class="dot dot-income"></i>Ingresos</span><span class="legend-item"><i class="dot dot-expense"></i>Gastos</span>';
  trend.append(legend);

  const monthData = Array.from({ length: 6 }, (_, index) => {
    const date = new Date(today.getFullYear(), today.getMonth() - 5 + index, 1);
    const key = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
    const rows = movements.filter((row) => row.fecha.startsWith(key));
    return {
      key,
      label: new Intl.DateTimeFormat('es-CO', { month: 'short' }).format(date),
      ingresos: rows.filter((row) => row.tipo === 'INGRESO').reduce((sum, row) => sum + Number(row.montoCop), 0),
      gastos: rows.filter((row) => row.tipo === 'GASTO').reduce((sum, row) => sum + Number(row.montoCop), 0),
    };
  });
  const maximum = Math.max(1, ...monthData.flatMap((month) => [month.ingresos, month.gastos]));
  const chart = el('div', 'trend-chart');
  monthData.forEach((month) => {
    const col = el('div', 'trend-col');
    const bars = el('div', 'trend-bars');
    for (const [kind, amount] of [['income', month.ingresos], ['expense', month.gastos]]) {
      const bar = el('span', `trend-bar bar-${kind}`);
      bar.title = `${month.label} ${kind === 'income' ? 'Ingresos' : 'Gastos'}: ${formatCOP(amount)}`;
      bar.style.height = `${Math.max(2, amount * 100 / maximum)}%`;
      bars.append(bar);
    }
    col.append(bars, el('span', 'trend-label', month.label));
    chart.append(col);
  });
  trend.append(chart);
  grid.append(trend);
  root.append(grid);
}

controls.addEventListener('submit', async (event) => { event.preventDefault(); try { await render(controls.elements.desde.value, controls.elements.hasta.value); controls.querySelector('[data-report-message]').textContent = ''; } catch (error) { controls.querySelector('[data-report-message]').textContent = error.message; } });
controls.querySelector('[data-snapshot]').addEventListener('click', async () => { try { await service.create(controls.elements.desde.value, controls.elements.hasta.value); controls.querySelector('[data-report-message]').textContent = 'Reporte guardado.'; } catch (error) { controls.querySelector('[data-report-message]').textContent = error.message; } });
controls.querySelector('[data-export]').addEventListener('click', async () => { try { const blob = await service.export(controls.elements.desde.value, controls.elements.hasta.value); const link = document.createElement('a'); link.href = URL.createObjectURL(blob); link.download = 'finansmart-reporte.csv'; link.click(); URL.revokeObjectURL(link.href); } catch (error) { controls.querySelector('[data-report-message]').textContent = error.message; } });
document.querySelector('[data-logout]')?.addEventListener('click', async () => { await auth.logout(); location.href = '../auth/login.html'; });

const navToggle = document.querySelector('[data-nav-toggle]');
const sidebar = document.querySelector('.rep-sidebar');
const backdrop = document.querySelector('[data-nav-backdrop]');

function setNav(open) {
  sidebar?.classList.toggle('open', open);
  backdrop?.toggleAttribute('hidden', !open);
  navToggle?.setAttribute('aria-expanded', String(open));
}

navToggle?.addEventListener('click', () => setNav(!sidebar.classList.contains('open')));
backdrop?.addEventListener('click', () => setNav(false));
sidebar?.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => setNav(false)));

render(monthStart, monthEnd).catch((error) => { root.textContent = error.message; });
