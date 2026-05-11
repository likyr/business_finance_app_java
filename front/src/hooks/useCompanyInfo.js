import { useState, useEffect } from 'react';
import { message } from 'antd';
import { getCompanyInfo } from '../api/taxes';

/**
 * @param {boolean} enabled - загружать ли данные (например !!user)
 */
export const useCompanyInfo = (enabled) => {
    const [companyInfo, setCompanyInfo] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const loadCompanyInfo = async () => {
            if (!enabled) {
                setLoading(false);
                return;
            }

            setLoading(true);
            try {
                const data = await getCompanyInfo();
                setCompanyInfo(data);
            } catch (error) {
                message.error(error.message || 'Ошибка при загрузке данных компании');
            } finally {
                setLoading(false);
            }
        };

        loadCompanyInfo();
    }, [enabled]);

    return {
        companyInfo,
        loading
    };
};
