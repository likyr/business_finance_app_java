import { useState, useEffect } from 'react';
import { Button, Form, Card, message } from 'antd';
import { useNavigate } from 'react-router-dom';
import UserHeader from '../components/Header/UserHeader';
import { useAuth } from '../context/AuthContext';
import { updateCompanyInfo } from '../api/taxes';
import { useCompanyOptions } from '../hooks/useCompanyOptions';
import { useCompanyInfo } from '../hooks/useCompanyInfo';
import LoadingSpinner from '../components/LoadingSpinner';
import CompanyFormFields from '../components/CompanyFormFields';
import BackButton from '../components/BackButton';

function EditCompanyPage() {
    const navigate = useNavigate();
    const { user } = useAuth();
    const [form] = Form.useForm();
    const [saving, setSaving] = useState(false);

    // Загрузка опций (системы налогообложения, регионы, виды деятельности)
    const { taxSystems, regions, activityTypes, loading: optionsLoading } = useCompanyOptions();
    
    // Загрузка информации о компании
    const { companyInfo, loading: companyLoading } = useCompanyInfo(!!user);

    // Установка значений формы при загрузке данных компании
    useEffect(() => {
        if (companyInfo && !companyLoading) {
            form.setFieldsValue({
                tax_system: companyInfo.tax_system || undefined,
                company_name: companyInfo.company_name || '',
                unp: companyInfo.unp || '',
                region: companyInfo.region || undefined,
                activity_type: companyInfo.activity_type || undefined,
            });
        }
    }, [companyInfo, companyLoading, form]);

    const selectedTaxSystem = Form.useWatch('tax_system', form);
    const isUnifiedTaxSystem = (selectedTaxSystem || '').toLowerCase().includes('единая');

    useEffect(() => {
        if (!isUnifiedTaxSystem) {
            form.setFieldValue('activity_type', undefined);
        }
    }, [isUnifiedTaxSystem, form]);

    const isLoading = optionsLoading || companyLoading;

    // Обработка сохранения формы
    const handleSubmit = async (values) => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }

        setSaving(true);
        try {
            const payload = isUnifiedTaxSystem
                ? values
                : { ...values, activity_type: undefined };
            await updateCompanyInfo(payload);
            message.success('Данные компании успешно обновлены');
            navigate('/user/taxes');
        } catch (error) {
            message.error(error.message || 'Ошибка при сохранении данных компании');
        } finally {
            setSaving(false);
        }
    };

    return (
        <div style={{ minHeight: '100vh', backgroundColor: '#f0f2f5' }}>
            <UserHeader />
            <div style={{ 
                padding: '24px', 
                maxWidth: '800px', 
                margin: '0 auto'
            }}>
                <BackButton to="/user/taxes" label="Назад к налогам" />
                
                <Card
                    title="Изменение данных о компании"
                    style={{
                        boxShadow: '0 2px 8px rgba(0,0,0,0.1)'
                    }}
                >
                    {isLoading ? (
                        <LoadingSpinner message="Загрузка данных..." />
                    ) : (
                        <Form
                            form={form}
                            layout="vertical"
                            onFinish={handleSubmit}
                        >
                            <CompanyFormFields
                                taxSystems={taxSystems}
                                regions={regions}
                                activityTypes={activityTypes}
                            />

                            <Form.Item>
                                <Button
                                    type="primary"
                                    htmlType="submit"
                                    loading={saving}
                                    style={{ marginRight: '8px' }}
                                >
                                    Сохранить
                                </Button>
                                <Button onClick={() => navigate('/user/taxes')}>
                                    Отмена
                                </Button>
                            </Form.Item>
                        </Form>
                    )}
                </Card>
            </div>
        </div>
    );
}

export default EditCompanyPage;

