import { ROUTES } from './app.js';
const path = location.pathname;
if (path.endsWith('/') || path.endsWith('/index.html')) location.replace(ROUTES.login);
