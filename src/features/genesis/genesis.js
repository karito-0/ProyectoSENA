const DOCS_BASE = '../../../docs/';

const DOCUMENTS = [
  { file: 'Problematica.md', label: 'Problemática' },
  { file: 'Requisitos.md', label: 'Requisitos' },
  { file: 'RequisitosFuncionales.md', label: 'Requisitos funcionales' },
  { file: 'RequisitosNoFuncionales.md', label: 'Requisitos no funcionales' },
  { file: 'ReglasDeNegocio.md', label: 'Reglas de negocio' },
  { file: 'CasosDeUso.md', label: 'Casos de uso' },
  { file: 'UML.md', label: 'UML' },
  { file: 'DER.md', label: 'DER' },
  { file: 'Normalizacion.md', label: 'Normalización' },
  { file: 'DiccionarioDatos.md', label: 'Diccionario de datos' },
  { file: 'Conclusiones.md', label: 'Conclusiones' },
  { file: 'Inst-App.md', label: 'Interacción de la aplicación' },
  { file: 'Referencias.md', label: 'Referencias' },
];

const indexNav = document.getElementById('doc-index');
const viewer = document.getElementById('doc-viewer');
const loading = document.getElementById('doc-loading');

let mermaidPromise = null;

function getMermaid() {
  if (!mermaidPromise) {
    mermaidPromise = import('https://cdn.jsdelivr.net/npm/mermaid@11.4.1/dist/mermaid.esm.min.mjs')
      .then((module) => {
        const mermaid = module.default;
        mermaid.initialize({ startOnLoad: false, theme: 'neutral', securityLevel: 'strict' });
        return mermaid;
      });
  }
  return mermaidPromise;
}

function showLoading() {
  loading.hidden = false;
}

function hideLoading() {
  loading.hidden = true;
}

function renderError(file, reason) {
  viewer.innerHTML = '';
  const box = document.createElement('div');
  box.className = 'genesis-doc__error';
  box.innerHTML = `
    <h2>No se pudo cargar el documento</h2>
    <p>Ruta intentada:</p>
    <code>${DOCS_BASE}${file}</code>
    <p class="genesis-doc__error-detail">${reason}</p>
  `;
  viewer.appendChild(box);
}

async function renderMermaidDiagrams() {
  const nodes = viewer.querySelectorAll('code.language-mermaid');
  if (!nodes.length) return;
  try {
    const mermaid = await getMermaid();
    await mermaid.run({ nodes });
  } catch (error) {
    nodes.forEach((node) => {
      const pre = node.closest('pre');
      if (pre) pre.classList.add('mermaid-error');
    });
    console.error('No se pudieron renderizar los diagramas Mermaid:', error);
  }
}

async function loadDocument(doc) {
  showLoading();
  document.querySelectorAll('#doc-index a').forEach((a) => {
    a.classList.toggle('active', a.dataset.file === doc.file);
  });

  const url = DOCS_BASE + doc.file;
  try {
    const response = await fetch(url);
    if (!response.ok) {
      throw new Error(`HTTP ${response.status} ${response.statusText}`);
    }
    const markdown = await response.text();
    viewer.innerHTML = marked.parse(markdown, { gfm: true, breaks: false });
    hideLoading();
    viewer.scrollTop = 0;
    window.scrollTo({ top: 0, behavior: 'smooth' });
    await renderMermaidDiagrams();
  } catch (error) {
    hideLoading();
    renderError(doc.file, error.message || 'Error de red o archivo no encontrado.');
  }
}

DOCUMENTS.forEach((doc, index) => {
  const link = document.createElement('a');
  link.href = '#';
  link.dataset.file = doc.file;
  link.textContent = `${index + 1}. ${doc.label}`;
  link.addEventListener('click', (event) => {
    event.preventDefault();
    loadDocument(doc);
  });
  indexNav.appendChild(link);
});

if (DOCUMENTS.length) {
  loadDocument(DOCUMENTS[0]);
}
