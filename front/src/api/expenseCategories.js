import { fetchWithAuth } from './client';

export const getExpenseCategories = async () => {
    const response = await fetchWithAuth('/api/expense-categories', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении категорий расходов');
    }

    return response.json();
};

export const createExpenseCategory = async (payload) => {
    const response = await fetchWithAuth('/api/expense-categories', {
        method: 'POST',
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при создании категории');
    }

    return response.json();
};

export const updateExpenseCategory = async (id, payload) => {
    const response = await fetchWithAuth(`/api/expense-categories/${id}`, {
        method: 'PUT',
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при обновлении категории');
    }

    return response.json();
};

export const deleteExpenseCategory = async (id) => {
    const response = await fetchWithAuth(`/api/expense-categories/${id}`, {
        method: 'DELETE',
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при удалении категории');
    }

    return response.json();
};
