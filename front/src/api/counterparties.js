import { fetchWithAuth } from './client';

export const getCounterparties = async () => {
    const response = await fetchWithAuth('/api/counterparties', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении контрагентов');
    }

    return response.json();
};

export const createCounterparty = async (payload) => {
    const response = await fetchWithAuth('/api/counterparties', {
        method: 'POST',
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при создании контрагента');
    }

    return response.json();
};

export const updateCounterparty = async (id, payload) => {
    const response = await fetchWithAuth(`/api/counterparties/${id}`, {
        method: 'PUT',
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при обновлении контрагента');
    }

    return response.json();
};

export const deleteCounterparty = async (id) => {
    const response = await fetchWithAuth(`/api/counterparties/${id}`, {
        method: 'DELETE',
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при удалении контрагента');
    }

    return response.json();
};
