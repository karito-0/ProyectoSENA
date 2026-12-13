import AuthService from '../../core/services/AuthService.js';
import { api } from '../../core/utils/apiClient.js';

const auth = new AuthService();
const user = auth.currentUser();
const root = document.querySelector('[data-admin]');
if (!user) location.href = '../auth/login.html';
else if (String(user.rol || '').toLowerCase() !== 'administrador') location.href = '../usuario/dashboard.html';
else initialize();

const ICONS = {
  users: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>',
  chart: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3v18h18"/><rect x="7" y="12" width="3" height="6" rx="1"/><rect x="12" y="8" width="3" height="10" rx="1"/><rect x="17" y="5" width="3" height="13" rx="1"/></svg>',
  tag: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20.6 13.4L12 22 2 12V2h10l8.6 8.6a2 2 0 0 1 0 2.8z"/><circle cx="7" cy="7" r="1.4"/></svg>',
  book: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 10L12 5 2 10l10 5 10-5z"/><path d="M6 12v5c0 1.7 2.7 3 6 3s6-1.3 6-3v-5"/></svg>',
  bulb: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 18h6"/><path d="M10 22h4"/><path d="M12 2a7 7 0 0 0-4 12.7c.6.5 1 1.4 1 2.3h6c0-.9.4-1.8 1-2.3A7 7 0 0 0 12 2z"/></svg>',
  target: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><circle cx="12" cy="12" r="6"/><circle cx="12" cy="12" r="2"/></svg>',
  cash: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2v20"/><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/></svg>',
};

const STAT_META = {
  usuarios: { label: 'Usuarios', icon: ICONS.users, tone: 'icon-blue' },
  movimientos: { label: 'Movimientos', icon: ICONS.cash, tone: 'icon-green' },
  metas: { label: 'Metas', icon: ICONS.target, tone: 'icon-amber' },
  cursos: { label: 'Cursos', icon: ICONS.book, tone: 'icon-blue' },
  consejos: { label: 'Consejos', icon: ICONS.bulb, tone: 'icon-green' },
};

function node(tag, value, className) { const element = document.createElement(tag); element.textContent = value; if (className) element.className = className; return element; }
function el(tag, className, text) { const element = document.createElement(tag); if (className) element.className = className; if (text != null) element.textContent = text; return element; }

function section(title, id) {
  const box = el('section', 'card admin-section');
  box.id = id;
  const head = el('div', 'admin-section-head');
  head.append(el('h2', '', title));
  box.append(head);
  root.append(box);
  return box;
}

function badge(text, tone) { return el('span', `badge ${tone}`, text); }
function badgeRow(...badges) { const row = el('div', 'badge-row'); badges.forEach((badgeEl) => row.append(badgeEl)); return row; }

function input(label, name, type = 'text', required = true) {
  const wrapper = el('label', 'form-group');
  wrapper.append(el('span', '', label));
  const field = document.createElement(type === 'select' ? 'select' : 'input');
  field.name = name;
  field.required = required;
  field.className = type === 'select' ? 'select' : 'input';
  if (type !== 'select') field.type = type;
  wrapper.append(field);
  return wrapper;
}

function form(fields, submitLabel) {
  const element = document.createElement('form');
  element.className = 'feature-form';
  fields.forEach((field) => element.append(field));
  const submit = el('button', 'btn btn-primary', submitLabel);
  submit.type = 'submit';
  element.append(submit);
  return element;
}

function actionButton(text, className, onClick) {
  const button = el('button', className, text);
  button.type = 'button';
  button.addEventListener('click', onClick);
  return button;
}

function rowItem(infoNode, ...actions) {
  const item = el('li', 'admin-row');
  const left = el('div', 'admin-row-info');
  left.append(infoNode);
  const right = el('div', 'admin-row-actions');
  actions.forEach((action) => right.append(action));
  item.append(left, right);
  return item;
}

function kpiCard(key, value) {
  const meta = STAT_META[key] || { label: key, icon: ICONS.chart, tone: 'icon-blue' };
  const card = el('article', 'kpi-card');
  const head = el('div', 'kpi-head');
  head.append(el('span', 'kpi-label', meta.label));
  const iconBox = el('span', `kpi-icon ${meta.tone}`);
  iconBox.innerHTML = meta.icon;
  head.append(iconBox);
  card.append(head, el('strong', 'kpi-value', String(value)), el('small', '', 'Total registrado'));
  return card;
}

function initialize() {
  const userSection = section('Usuarios', 'usuarios');
  const usersList = el('ul', 'admin-list');
  userSection.append(usersList);

  const statsSection = section('Estadísticas globales', 'estadisticas');
  const statsGrid = el('div', 'admin-stats-grid');
  statsSection.append(statsGrid);

  const categorySection = section('Categorías', 'categorias');
  const categoryType = input('Tipo', 'tipoMovimiento', 'select');
  categoryType.querySelector('select').append(new Option('Gasto', 'GASTO'), new Option('Ingreso', 'INGRESO'));
  const categoryForm = form([
    input('Nombre', 'nombre'),
    categoryType,
    input('Color', 'color', 'color'),
    input('Descripción', 'descripcion', 'text', false),
  ], 'Crear categoría');
  const categoryList = el('ul', 'admin-list');
  categorySection.append(categoryForm, categoryList);

  const courseSection = section('Cursos', 'cursos');
  const courseForm = form([
    input('Título', 'titulo'),
    input('Descripción', 'descripcion'),
    input('Nivel', 'nivel'),
    input('Duración en minutos', 'duracionMinutos', 'number'),
    input('URL del contenido', 'uriContenido', 'url'),
  ], 'Crear curso');
  const courseList = el('ul', 'admin-list');
  courseSection.append(courseForm, courseList);

  const tipSection = section('Consejos', 'consejos');
  const tipForm = form([
    input('Título', 'titulo'),
    input('Contenido', 'contenido'),
    input('Tema', 'tema'),
    input('Vigente desde', 'vigenciaDesde', 'date'),
    input('Vigente hasta', 'vigenciaHasta', 'date', false),
  ], 'Crear consejo');
  const tipList = el('ul', 'admin-list');
  tipSection.append(tipForm, tipList);

  const auditSection = section('Auditoría', 'auditoria');
  const auditList = el('ul', 'admin-list admin-list-plain');
  auditSection.append(auditList);

  categoryForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const value = Object.fromEntries(new FormData(categoryForm));
    value.activa = true;
    try { await api('/categorias', { method: 'POST', body: value }); categoryForm.reset(); await refresh(); }
    catch (error) { alert(error.message); }
  });
  courseForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const value = Object.fromEntries(new FormData(courseForm));
    value.duracionMinutos = Number(value.duracionMinutos);
    value.estadoPublicacion = 'PUBLICADO';
    try { await api('/cursos', { method: 'POST', body: value }); courseForm.reset(); await refresh(); }
    catch (error) { alert(error.message); }
  });
  tipForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const value = Object.fromEntries(new FormData(tipForm));
    value.vigenciaHasta ||= null;
    value.estadoPublicacion = 'PUBLICADO';
    try { await api('/consejos', { method: 'POST', body: value }); tipForm.reset(); await refresh(); }
    catch (error) { alert(error.message); }
  });

  async function refresh() {
    const [users, categories, courses, tips, stats, audit, roles] = await Promise.all([
      api('/admin/users'), api('/categorias/admin'), api('/cursos'), api('/consejos'), api('/admin/estadisticas'), api('/admin/auditoria'), api('/admin/roles'),
    ]);

    usersList.replaceChildren();
    users.forEach((account) => {
      const info = el('div', 'admin-row-text');
      info.append(el('strong', '', account.nombreCompleto), el('span', 'admin-row-sub', `${account.correo} · ${account.estadoCuenta}`));
      const active = String(account.estadoCuenta).toUpperCase() === 'ACTIVA';
      info.append(badgeRow(badge(active ? 'ACTIVA' : 'INACTIVA', active ? 'badge-success' : 'badge-neutral')));
      usersList.append(rowItem(info,
        actionButton('Cambiar rol', 'btn btn-secondary btn-sm', async () => {
          const available = roles.filter((role) => role.activo);
          const selected = prompt(`ID de rol: ${available.map((role) => `${role.id}=${role.nombre}`).join(', ')}`);
          if (selected) { await api(`/admin/users/${account.id}/role`, { method: 'PATCH', query: { roleId: Number(selected) } }); await refresh(); }
        }),
        actionButton(active ? 'Desactivar' : 'Activar', `btn btn-sm ${active ? 'btn-ghost' : 'btn-success'}`, async () => {
          await api(`/admin/users/${account.id}/active`, { method: 'PATCH', query: { value: !active } }); await refresh();
        }),
      ));
    });

    statsGrid.replaceChildren();
    Object.entries(stats).forEach(([key, value]) => statsGrid.append(kpiCard(key, value)));

    categoryList.replaceChildren();
    categories.forEach((category) => {
      const info = el('div', 'admin-row-text');
      const title = el('div', 'admin-row-title');
      const swatch = el('span', 'color-swatch');
      swatch.style.backgroundColor = category.color || '#CBD5E1';
      title.append(swatch, el('strong', '', category.nombre));
      info.append(title);
      info.append(el('span', 'admin-row-sub', `${category.tipoMovimiento} · ${category.descripcion || 'Sin descripción'}`));
      const tipo = String(category.tipoMovimiento).toUpperCase();
      info.append(badgeRow(
        badge(tipo === 'INGRESO' ? 'INGRESO' : 'GASTO', tipo === 'INGRESO' ? 'badge-info' : 'badge-warning'),
        badge(category.activa ? 'ACTIVA' : 'INACTIVA', category.activa ? 'badge-success' : 'badge-neutral'),
      ));
      categoryList.append(rowItem(info,
        actionButton('Editar', 'btn btn-secondary btn-sm', async () => {
          const nombre = prompt('Nombre', category.nombre);
          if (nombre) { await api(`/categorias/${category.id}`, { method: 'PUT', body: { ...category, nombre } }); await refresh(); }
        }),
        actionButton(category.activa ? 'Desactivar' : 'Activar', `btn btn-sm ${category.activa ? 'btn-ghost' : 'btn-success'}`, async () => {
          await api(`/categorias/${category.id}`, { method: 'PUT', body: { ...category, activa: !category.activa } }); await refresh();
        }),
      ));
    });

    courseList.replaceChildren();
    courses.forEach((course) => {
      const info = el('div', 'admin-row-text');
      info.append(el('strong', '', course.titulo), el('span', 'admin-row-sub', `${course.nivel} · ${course.duracionMinutos} min · ${course.estadoPublicacion}`));
      const published = String(course.estadoPublicacion).toUpperCase() === 'PUBLICADO';
      info.append(badgeRow(badge(published ? 'PUBLICADO' : 'BORRADOR', published ? 'badge-success' : 'badge-neutral')));
      courseList.append(rowItem(info,
        actionButton('Editar', 'btn btn-secondary btn-sm', async () => {
          const titulo = prompt('Título', course.titulo);
          if (titulo) { await api(`/cursos/${course.id}`, { method: 'PUT', body: { ...course, titulo } }); await refresh(); }
        }),
        actionButton('Eliminar', 'btn btn-danger btn-sm', async () => {
          if (confirm(`¿Eliminar el curso ${course.titulo}?`)) { await api(`/cursos/${course.id}`, { method: 'DELETE' }); await refresh(); }
        }),
      ));
    });

    tipList.replaceChildren();
    tips.forEach((tip) => {
      const info = el('div', 'admin-row-text');
      info.append(el('strong', '', tip.titulo), el('span', 'admin-row-sub', `${tip.tema} · ${tip.estadoPublicacion}`));
      const published = String(tip.estadoPublicacion).toUpperCase() === 'PUBLICADO';
      info.append(badgeRow(badge(published ? 'PUBLICADO' : 'BORRADOR', published ? 'badge-success' : 'badge-neutral')));
      tipList.append(rowItem(info,
        actionButton('Editar', 'btn btn-secondary btn-sm', async () => {
          const titulo = prompt('Título', tip.titulo);
          if (titulo) { await api(`/consejos/${tip.id}`, { method: 'PUT', body: { ...tip, titulo } }); await refresh(); }
        }),
        actionButton('Eliminar', 'btn btn-danger btn-sm', async () => {
          if (confirm(`¿Eliminar el consejo ${tip.titulo}?`)) { await api(`/consejos/${tip.id}`, { method: 'DELETE' }); await refresh(); }
        }),
      ));
    });

    auditList.replaceChildren();
    audit.slice(0, 30).forEach((event) => {
      auditList.append(el('li', 'admin-audit-row', `${event.instante} · ${event.accion} · ${event.tipoRecurso} · ${event.resultado}`));
    });
  }

  refresh().catch((error) => root.prepend(node('p', error.message, 'notice')));

  const SECTIONS = {
    usuarios: userSection,
    estadisticas: statsSection,
    categorias: categorySection,
    cursos: courseSection,
    consejos: tipSection,
    auditoria: auditSection,
  };
  const TITLES = {
    usuarios: ['Usuarios', 'Gestiona las cuentas registradas, sus roles y estados de acceso.'],
    estadisticas: ['Estadísticas', 'Métricas globales del sistema en tiempo real.'],
    categorias: ['Categorías', 'Crea y administra las categorías de ingresos y gastos.'],
    cursos: ['Cursos', 'Publica y edita el contenido formativo para los usuarios.'],
    consejos: ['Consejos', 'Gestiona los consejos financieros vigentes.'],
    auditoria: ['Auditoría', 'Registro de acciones administrativas del sistema.'],
  };
  const headerTitle = document.querySelector('.page-header h1');
  const headerSub = document.querySelector('.page-subtitle');
  const navLinks = [...document.querySelectorAll('.admin-sidebar nav a[href^="#"]')];

  function activate(id) {
    const key = SECTIONS[id] ? id : 'usuarios';
    Object.values(SECTIONS).forEach((sectionEl) => sectionEl.classList.add('hidden'));
    SECTIONS[key].classList.remove('hidden');
    navLinks.forEach((link) => link.classList.toggle('active', link.getAttribute('href') === `#${key}`));
    headerTitle.textContent = TITLES[key][0];
    headerSub.textContent = TITLES[key][1];
  }

  navLinks.forEach((link) => link.addEventListener('click', (event) => {
    event.preventDefault();
    const id = link.getAttribute('href').slice(1);
    activate(id);
    history.replaceState(null, '', `#${id}`);
  }));
  window.addEventListener('hashchange', () => activate(location.hash.slice(1)));
  activate(location.hash.slice(1) || 'usuarios');
}

document.querySelector('[data-logout]')?.addEventListener('click', async () => {
  await auth.logout();
  location.href = '../auth/login.html';
});

const navToggle = document.querySelector('[data-nav-toggle]');
const sidebar = document.querySelector('.admin-sidebar');
const backdrop = document.querySelector('[data-nav-backdrop]');

function setNav(open) {
  sidebar?.classList.toggle('open', open);
  backdrop?.toggleAttribute('hidden', !open);
  navToggle?.setAttribute('aria-expanded', String(open));
}

navToggle?.addEventListener('click', () => setNav(!sidebar.classList.contains('open')));
backdrop?.addEventListener('click', () => setNav(false));
sidebar?.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => setNav(false)));
