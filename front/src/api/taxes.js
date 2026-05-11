import { fetchWithAuth } from './client';

export const getCompanyInfo = async () => {
    const response = await fetchWithAuth('/api/company', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении информации об организации');
    }

    return response.json();
};

export const getTaxes = async (periodType, period) => {
    const params = new URLSearchParams();
    if (periodType) params.append('period_type', periodType);
    if (period) params.append('period', period);

    const url = `/api/taxes?${params.toString()}`;
    const response = await fetchWithAuth(url, {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении налоговой нагрузки');
    }

    return response.json();
};

export const createTaxReport = async (_periodType, period) => {
    const response = await fetchWithAuth('/api/taxes/report', {
        method: 'POST',
        body: JSON.stringify({ period }),
    });

    if (!response.ok) {
        const contentType = response.headers.get('content-type');
        if (contentType && contentType.includes('application/json')) {
            const error = await response.json().catch(() => ({}));
            throw new Error(error.detail || error.message || 'Ошибка при создании отчета');
        }
        throw new Error('Ошибка при создании отчета');
    }

    const blob = await response.blob();

    let filename = 'tax_report.pdf';
    const contentDisposition = response.headers.get('content-disposition');
    if (contentDisposition) {
        const filenameMatch = contentDisposition.match(/filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/);
        if (filenameMatch && filenameMatch[1]) {
            filename = filenameMatch[1].replace(/['"]/g, '');
        }
    }

    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    document.body.appendChild(link);
    link.click();

    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);

    return { success: true, filename };
};

export const getTaxSystems = async () => {
    const response = await fetchWithAuth('/api/company/options/tax-systems', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении списка систем налогообложения');
    }

    return response.json();
};

export const getRegions = async () => {
    const response = await fetchWithAuth('/api/company/options/regions', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении списка регионов');
    }

    return response.json();
};

export const getActivityTypes = async () => {
    const response = await fetchWithAuth('/api/company/options/activity-types', {
        method: 'GET',
    });

    if (!response.ok) {
        throw new Error('Ошибка при получении списка видов деятельности');
    }

    return response.json();
};

export const updateCompanyInfo = async (companyData) => {
    const response = await fetchWithAuth('/api/company', {
        method: 'PUT',
        body: JSON.stringify(companyData),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при обновлении информации об организации');
    }

    return response.json();
};

export const getIncomeTaxTypes = async () => {
    const response = await fetchWithAuth('/api/taxes/income-tax-types', {
        method: 'GET',
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при получении типов подоходного налога');
    }

    return response.json();
};

export const updateIncomeTaxTypes = async (taxTypes) => {
    const response = await fetchWithAuth('/api/taxes/income-tax-types', {
        method: 'PUT',
        body: JSON.stringify(taxTypes),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при обновлении типов подоходного налога');
    }

    return response.json();
};

export const getUnifiedTaxRates = async () => {
    const response = await fetchWithAuth('/api/taxes/unified-tax-rates', {
        method: 'GET',
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при получении ставок единого налога');
    }

    return response.json();
};

export const updateUnifiedTaxRate = async (region, activityType, rate) => {
    const response = await fetchWithAuth('/api/taxes/unified-tax-rates', {
        method: 'PUT',
        body: JSON.stringify({
            region,
            activity_type: activityType,
            rate,
        }),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.detail || error.message || 'Ошибка при обновлении ставки единого налога');
    }

    return response.json();
};
