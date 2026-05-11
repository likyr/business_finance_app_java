import {
    API_URL,
    clearTokens,
    fetchWithAuth,
    getAccessToken,
    getRefreshToken,
    refreshSessionFromApi,
    setTokens,
} from './client';

const parseBody = async (response) => {
    let data;
    try {
        const text = await response.text();
        data = text ? JSON.parse(text) : {};
    } catch {
        data = {};
    }
    return data;
};

const makeRequest = async (url, email, password, errorMsg) => {
    const response = await fetch(`${API_URL}${url}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password }),
    });

    const data = await parseBody(response);

    if (!response.ok) {
        throw new Error(data.detail || data.message || `${response.status} ${response.statusText}` || errorMsg);
    }

    if (data.accessToken && data.refreshToken) {
        setTokens(data.accessToken, data.refreshToken);
    }

    return data;
};

export const register = (email, password) =>
    makeRequest('/api/auth/register', email, password, 'Ошибка регистрации');

export const login = (email, password) =>
    makeRequest('/api/auth/login', email, password, 'Ошибка входа');

const formatErrorDetail = (detail) => {
    if (detail == null) return '';
    if (Array.isArray(detail)) {
        return detail
            .map((d) => (typeof d === 'object' && d?.msg ? d.msg : String(d)))
            .join('; ');
    }
    return String(detail);
};

export const loginWithGoogle = async (idToken) => {
    const response = await fetch(`${API_URL}/api/auth/google`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ idToken }),
    });
    const data = await parseBody(response);
    if (!response.ok) {
        throw new Error(
            formatErrorDetail(data.detail) ||
                `${response.status} ${response.statusText}` ||
                'Ошибка входа через Google'
        );
    }
    if (data.accessToken && data.refreshToken) {
        setTokens(data.accessToken, data.refreshToken);
    }
    return data;
};

export const logout = async () => {
    try {
        if (!getAccessToken() && getRefreshToken()) {
            try {
                await refreshSessionFromApi();
            } catch {
                /* ignore */
            }
        }
        if (getAccessToken()) {
            const res = await fetchWithAuth('/api/auth/logout', { method: 'POST' });
            if (!res.ok && res.status !== 204) {
                await parseBody(res);
            }
        }
    } catch {
        /* ignore */
    } finally {
        clearTokens();
    }
};
