import AuthService from '../../core/services/AuthService.js';
import LoginValidator from '../../core/validators/LoginValidator.js';
import RegistroValidator from '../../core/validators/RegistroValidator.js';

const auth = new AuthService();
const form = document.querySelector('[data-auth-form]');

document.querySelectorAll('[data-password-toggle]').forEach((button) => {
  button.addEventListener('click', () => {
    const input = button.parentElement.querySelector('input');
    const show = input.type === 'password';
    input.type = show ? 'text' : 'password';
    button.setAttribute('aria-pressed', String(show));
    button.setAttribute('aria-label', show ? 'Ocultar contraseña' : 'Mostrar contraseña');
    const eye = button.querySelector('.icon-eye');
    const eyeOff = button.querySelector('.icon-eye-off');
    eye?.classList.toggle('is-hidden', show);
    eye?.toggleAttribute('hidden', show);
    eyeOff?.classList.toggle('is-hidden', !show);
    eyeOff?.toggleAttribute('hidden', !show);
  });
});

form?.addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(form));
  const register = form.dataset.authForm === 'register';
  const result = (register ? RegistroValidator : LoginValidator).validate(data);
  const output = document.querySelector('[data-auth-error]');
  if (!result.valid) { output.textContent = Object.values(result.errors)[0]; return; }

  const submit = form.querySelector('button[type="submit"]');
  const originalText = submit?.textContent;
  if (submit) {
    submit.disabled = true;
    submit.textContent = register ? 'Creando cuenta…' : 'Ingresando…';
    submit.setAttribute('aria-busy', 'true');
  }
  try {
    if (register) {
      await auth.register(data);
      location.href = '../usuario/dashboard.html';
    } else {
      const user = await auth.login(data);
      location.href = String(user?.rol || '').toLowerCase() === 'administrador'
        ? '../administrador/admin.html'
        : '../usuario/dashboard.html';
    }
  } catch (error) {
    output.textContent = error.message;
    if (submit) {
      submit.disabled = false;
      submit.textContent = originalText;
      submit.removeAttribute('aria-busy');
    }
  }
});

const demoToggle = document.querySelector('[data-demo-toggle]');
const demoPanel = document.getElementById('demo-creds-panel');
demoToggle?.addEventListener('click', () => {
  const open = demoPanel.classList.toggle('is-open');
  demoToggle.setAttribute('aria-expanded', String(open));
});

document.querySelectorAll('[data-copy-email]').forEach((button) => {
  button.addEventListener('click', async () => {
    const text = `${button.dataset.copyEmail}\n${button.dataset.copyPass}`;
    try {
      await navigator.clipboard.writeText(text);
    } catch {
      const area = document.createElement('textarea');
      area.value = text;
      area.style.position = 'fixed';
      area.style.opacity = '0';
      document.body.appendChild(area);
      area.select();
      document.execCommand('copy');
      area.remove();
    }
    const original = button.textContent;
    button.textContent = 'Copiado ✓';
    button.classList.add('is-copied');
    setTimeout(() => {
      button.textContent = original;
      button.classList.remove('is-copied');
    }, 1600);
  });
});

document.querySelectorAll('[data-logout]').forEach((button) => button.addEventListener('click', async () => {
  await auth.logout();
  location.href = '../auth/login.html';
}));
