export const API_URL = import.meta.env.VITE_API_URL || '';

const ACCESS_KEY = 'financeapp_access';
const REFRESH_KEY = 'financeapp_refresh';

let refreshPromise = null;

export function getAccessToken() {
    return sessionStorage.getItem(ACCESS_KEY);
}

export function getRefreshToken() {
    return sessionStorage.getItem(REFRESH_KEY);
}

export function setTokens(accessToken, refreshToken) {
    if (accessToken) sessionStorage.setItem(ACCESS_KEY, accessToken);
    if (refreshToken) sessionStorage.setItem(REFRESH_KEY, refreshToken);
}

export function clearTokens() {
    sessionStorage.removeItem(ACCESS_KEY);
    sessionStorage.removeItem(REFRESH_KEY);
}

export async function refreshSessionFromApi() {
    const refresh = getRefreshToken();
    if (!refresh) {
        clearTokens();
        throw new Error('Нет refresh token');
    }
    const res = await fetch(`${API_URL}/api/auth/refresh`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ refreshToken: refresh }),
    });
    let data = {};
    try {
        const text = await res.text();
        data = text ? JSON.parse(text) : {};
    } catch {
        data = {};
    }
    if (!res.ok) {
        clearTokens();
        throw new Error(data.detail || data.message || 'Сессия истекла');
    }
    setTokens(data.accessToken, data.refreshToken);
    return data.accessToken;
}

function redirectToLogin() {
    if (typeof window !== 'undefined' && window.location.pathname !== '/') {
        window.location.assign('/');
    }
}

/**
 * @param {string} url - path starting with / or full URL
 * @param {RequestInit} options
 * @param {boolean} isRetry - internal, do not set
 */
export async function fetchWithAuth(url, options = {}, isRetry = false) {
    const fullUrl = url.startsWith('http') ? url : `${API_URL}${url}`;
    const headers = new Headers(options.headers || {});
    const access = getAccessToken();
    if (access) {
        headers.set('Authorization', `Bearer ${access}`);
    }
    if (
        options.body &&
        typeof options.body === 'string' &&
        !headers.has('Content-Type')
    ) {
        headers.set('Content-Type', 'application/json');
    }

    const res = await fetch(fullUrl, { ...options, headers });

    if (res.status === 401 && !isRetry && getRefreshToken()) {
        try {
            if (!refreshPromise) {
                refreshPromise = refreshSessionFromApi().finally(() => {
                    refreshPromise = null;
                });
            }
            await refreshPromise;
            const headers2 = new Headers(options.headers || {});
            const access2 = getAccessToken();
            if (access2) {
                headers2.set('Authorization', `Bearer ${access2}`);
            }
            if (
                options.body &&
                typeof options.body === 'string' &&
                !headers2.has('Content-Type')
            ) {
                headers2.set('Content-Type', 'application/json');
            }
            return fetch(fullUrl, { ...options, headers: headers2 });
        } catch {
            redirectToLogin();
            throw new Error('Сессия истекла');
        }
    }

    if (res.status === 401 && !getRefreshToken()) {
        clearTokens();
        redirectToLogin();
    }

    return res;
}
