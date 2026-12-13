export const balance = (ingresos, gastos) => Number(ingresos || 0) - Number(gastos || 0);
export const budgetPercent = (gastado, presupuesto) => presupuesto > 0 ? (gastado / presupuesto) * 100 : 0;
export const goalPercent = (ahorrado, objetivo) => objetivo > 0 ? (ahorrado / objetivo) * 100 : 0;
export const savingsRate = (ahorro, ingresos) => ingresos > 0 ? (ahorro / ingresos) * 100 : 0;
export const monthlyContribution = (objetivo, ahorrado, mesesRestantes) => mesesRestantes > 0 ? Math.max(0, (objetivo - ahorrado) / mesesRestantes) : Math.max(0, objetivo - ahorrado);
export const budgetStatus = (percentage) => percentage >= 100 ? 'excedido' : percentage >= 80 ? 'alerta' : 'ok';
