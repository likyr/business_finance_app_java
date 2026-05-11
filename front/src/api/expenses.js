import { fetchWithAuth } from './client';

export const getExpenses = async () => {
    const response = await fetchWithAuth('/api/expenses', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении расходов');
    }

    return response.json();
};

export const exportExpenses = async () => {
    const response = await fetchWithAuth('/api/expenses/export', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при экспорте расходов');
    }

    return response.blob();
};

export const createExpense = async (expenseData) => {
    const response = await fetchWithAuth('/api/expenses', {
        method: 'POST',
        body: JSON.stringify(expenseData),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при создании расхода');
    }

    return response.json();
};

export const updateExpense = async (id, expenseData) => {
    const response = await fetchWithAuth(`/api/expenses/${id}`, {
        method: 'PUT',
        body: JSON.stringify(expenseData),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при обновлении расхода');
    }

    return response.json();
};

export const deleteExpense = async (id) => {
    const response = await fetchWithAuth(`/api/expenses/${id}`, {
        method: 'DELETE',
    });

    if (!response.ok) {
        throw new Error('Ошибка при удалении расхода');
    }

    return response.ok;
};

export const getIncome = async () => {
    const response = await fetchWithAuth('/api/income', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении доходов');
    }

    return response.json();
};

export const exportIncome = async () => {
    const response = await fetchWithAuth('/api/income/export', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при экспорте доходов');
    }

    return response.blob();
};

export const createIncome = async (incomeData) => {
    const response = await fetchWithAuth('/api/income', {
        method: 'POST',
        body: JSON.stringify(incomeData),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при создании дохода');
    }

    return response.json();
};

export const updateIncome = async (id, incomeData) => {
    const response = await fetchWithAuth(`/api/income/${id}`, {
        method: 'PUT',
        body: JSON.stringify(incomeData),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при обновлении дохода');
    }

    return response.json();
};

export const deleteIncome = async (id) => {
    const response = await fetchWithAuth(`/api/income/${id}`, {
        method: 'DELETE',
    });

    if (!response.ok) {
        throw new Error('Ошибка при удалении дохода');
    }

    return response.ok;
};
