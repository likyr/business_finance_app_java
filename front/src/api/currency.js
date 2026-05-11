const API_URL = import.meta.env.VITE_API_URL || '';

const getHeaders = () => ({
    'Content-Type': 'application/json',
});

/**
 * Курсы НБРБ: bynPerUnit — сколько BYN стоит 1 единица валюты.
 * @param {string} [date] YYYY-MM-DD
 */
export const getCurrencyRates = async (date) => {
    const q = date ? `?date=${encodeURIComponent(date)}` : '';
    const response = await fetch(`${API_URL}/api/currency/rates${q}`, {
        method: 'GET',
        headers: getHeaders(),
    });
    if (!response.ok) {
        throw new Error('Не удалось загрузить курсы валют');
    }
    return response.json();
};
