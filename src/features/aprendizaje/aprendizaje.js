import { api } from '../../core/utils/apiClient.js';
import AuthService from '../../core/services/AuthService.js';

const auth = new AuthService();
if (!auth.currentUser()) location.href = '../auth/login.html';
const root = document.querySelector('[data-learning]');

const ICONS = {
  curso: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 10L12 5 2 10l10 5 10-5z"/><path d="M6 12v5c0 1.7 2.7 3 6 3s6-1.3 6-3v-5"/></svg>',
  consejo: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 18h6"/><path d="M10 22h4"/><path d="M12 2a7 7 0 0 0-4 12.7c.6.5 1 1.4 1 2.3h6c0-.9.4-1.8 1-2.3A7 7 0 0 0 12 2z"/></svg>',
  recomendacion: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2l2.4 4.9 5.4.8-3.9 3.8.9 5.4-4.8-2.5-4.8 2.5.9-5.4L4.2 7.7l5.4-.8z"/></svg>',
  clock: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/></svg>',
  tag: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20.6 13.4L12 22 2 12V2h10l8.6 8.6a2 2 0 0 1 0 2.8z"/><circle cx="7" cy="7" r="1.4"/></svg>',
  arrow: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14"/><path d="M13 6l6 6-6 6"/></svg>',
};

const BADGE = {
  curso: { label: 'Curso', tone: 'badge-course' },
  consejo: { label: 'Consejo', tone: 'badge-tip' },
  recomendacion: { label: 'Recomendación', tone: 'badge-rec' },
};

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text != null) node.textContent = text;
  return node;
}

function card(type, badgeText, title, description, metaHtml, href) {
  const badge = BADGE[type] || BADGE.recomendacion;
  const article = el('article', `learn-card learn-${type}`);
  article.dataset.type = type;

  const top = el('div', 'learn-card-top');
  const pill = el('span', `learn-badge ${badge.tone}`);
  pill.innerHTML = ICONS[type] + `<span>${badgeText || badge.label}</span>`;
  top.append(pill);
  if (metaHtml) {
    const meta = el('span', 'learn-meta');
    meta.innerHTML = metaHtml;
    top.append(meta);
  }
  article.append(top);

  article.append(el('h2', 'learn-title', title));
  article.append(el('p', 'learn-desc', description));

  if (href) {
    const footer = el('div', 'learn-card-foot');
    const link = el('a', 'learn-link', 'Abrir contenido');
    link.href = href;
    link.target = '_blank';
    link.rel = 'noopener noreferrer';
    link.insertAdjacentHTML('beforeend', ICONS.arrow);
    footer.append(link);
    article.append(footer);
  }
  return article;
}

async function render() {
  const [courses, tips, recommendations] = await Promise.all([
    api('/cursos/publicados'), api('/consejos/publicados'), api('/recomendaciones'),
  ]);
  root.replaceChildren();

  courses.forEach((course) => root.append(card(
    'curso',
    `Curso · ${course.nivel || 'General'}`,
    course.titulo,
    course.descripcion,
    `${ICONS.clock}<span>${course.duracionMinutos} min</span>`,
    course.uriContenido,
  )));

  tips.forEach((tip) => root.append(card(
    'consejo',
    `Consejo · ${tip.tema || 'General'}`,
    tip.titulo,
    tip.contenido,
    `${ICONS.tag}<span>${tip.tema || 'Consejo'}</span>`,
  )));

  recommendations.forEach((item) => root.append(card(
    'recomendacion',
    'Para ti',
    item.titulo,
    item.explicacion,
    `${ICONS.tag}<span>Personalizada</span>`,
  )));

  if (!root.children.length) {
    root.append(card('recomendacion', 'Próximamente', 'Contenido en camino', 'Todavía no hay cursos, consejos o recomendaciones publicados. Vuelve pronto.'));
  }

  applyFilter(document.querySelector('.filter-tab.active')?.dataset.filter || 'all');
}

function applyFilter(type) {
  root.querySelectorAll('.learn-card').forEach((cardEl) => {
    cardEl.hidden = type !== 'all' && cardEl.dataset.type !== type;
  });
}

document.querySelectorAll('.filter-tab').forEach((tab) => {
  tab.addEventListener('click', () => {
    document.querySelectorAll('.filter-tab').forEach((t) => {
      t.classList.toggle('active', t === tab);
      t.setAttribute('aria-selected', String(t === tab));
    });
    applyFilter(tab.dataset.filter);
  });
});

document.querySelector('[data-logout]')?.addEventListener('click', async () => {
  await auth.logout();
  location.href = '../auth/login.html';
});

const navToggle = document.querySelector('[data-nav-toggle]');
const sidebar = document.querySelector('.learn-sidebar');
const backdrop = document.querySelector('[data-nav-backdrop]');

function setNav(open) {
  sidebar?.classList.toggle('open', open);
  backdrop?.toggleAttribute('hidden', !open);
  navToggle?.setAttribute('aria-expanded', String(open));
}

navToggle?.addEventListener('click', () => setNav(!sidebar.classList.contains('open')));
backdrop?.addEventListener('click', () => setNav(false));
sidebar?.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => setNav(false)));

render().catch((error) => { root.textContent = error.message; });
