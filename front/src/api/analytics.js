import { fetchWithAuth } from './client';

const buildAnalyticsUrl = (path, period, periodValue) => {
    const params = new URLSearchParams({ period, period_value: periodValue });
    return `${path}?${params.toString()}`;
};

export const getProfitAndProfitability = async (period, periodValue) => {
    const url = buildAnalyticsUrl('/api/analytics/profit', period, periodValue);
    const response = await fetchWithAuth(url, { method: 'GET' });
    if (!response.ok) {
        throw new Error('Ошибка при получении данных о прибыли');
    }
    return response.json();
};

export const getIncomeExpenseChart = async (period, periodValue) => {
    const url = buildAnalyticsUrl('/api/analytics/income-expense', period, periodValue);
    const response = await fetchWithAuth(url, { method: 'GET' });
    if (!response.ok) {
        throw new Error('Ошибка при получении данных для графика доходов и расходов');
    }
    return response.json();
};

export const getExpenseCategoriesChart = async (period, periodValue) => {
    const url = buildAnalyticsUrl('/api/analytics/expense-categories', period, periodValue);
    const response = await fetchWithAuth(url, { method: 'GET' });
    if (!response.ok) {
        throw new Error('Ошибка при получении данных по категориям расходов');
    }
    return response.json();
};

export const getProfitByMonths = async (period, periodValue) => {
    const url = buildAnalyticsUrl('/api/analytics/profit-by-months', period, periodValue);
    const response = await fetchWithAuth(url, { method: 'GET' });
    if (!response.ok) {
        throw new Error('Ошибка при получении данных о прибыли по месяцам');
    }
    return response.json();
};

export const getExpensesByCategories = async (period, periodValue) => {
    const url = buildAnalyticsUrl('/api/analytics/expenses-by-categories', period, periodValue);
    const response = await fetchWithAuth(url, { method: 'GET' });
    if (!response.ok) {
        throw new Error('Ошибка при получении данных о расходах по категориям');
    }
    return response.json();
};
