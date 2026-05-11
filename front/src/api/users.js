import { fetchWithAuth } from './client';

export const getUsers = async () => {
    const response = await fetchWithAuth('/api/users', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении пользователей');
    }

    return response.json();
};

export const updateUserRole = async (userId, role) => {
    const response = await fetchWithAuth(`/api/users/${userId}/role`, {
        method: 'PUT',
        body: JSON.stringify({ role }),
    });

    if (!response.ok) {
        throw new Error('Ошибка при обновлении роли пользователя');
    }

    return response.json();
};
