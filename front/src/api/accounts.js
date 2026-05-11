import { fetchWithAuth } from './client';

export const getAccounts = async () => {
    const response = await fetchWithAuth('/api/accounts', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении счетов');
    }

    return response.json();
};

export const createAccount = async (accountData) => {
    const response = await fetchWithAuth('/api/accounts', {
        method: 'POST',
        body: JSON.stringify(accountData),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при создании счета');
    }

    return response.json();
};

export const updateAccount = async (id, accountData) => {
    const response = await fetchWithAuth(`/api/accounts/${id}`, {
        method: 'PUT',
        body: JSON.stringify(accountData),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при обновлении счета');
    }

    return response.json();
};

export const deleteAccount = async (id) => {
    const response = await fetchWithAuth(`/api/accounts/${id}`, {
        method: 'DELETE',
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при удалении счета');
    }

    return response.json();
};
