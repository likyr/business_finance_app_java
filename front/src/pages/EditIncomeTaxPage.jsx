import { useState, useEffect } from 'react';
import { Button, Form, Card, message, Input } from 'antd';
import { useNavigate } from 'react-router-dom';
import AdminHeader from '../components/Header/AdminHeader';
import { getIncomeTaxTypes, updateIncomeTaxTypes } from '../api/taxes';
import LoadingSpinner from '../components/LoadingSpinner';

function EditIncomeTaxPage() {
    const navigate = useNavigate();
    const [form] = Form.useForm();
    const [taxTypes, setTaxTypes] = useState([]);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);

    // Загрузка типов налогов
    const loadTaxTypes = async () => {
        setLoading(true);
        try {
            const data = await getIncomeTaxTypes();
            
            // Обработка разных форматов ответа от бэкенда
            let processedData = [];
            
            if (Array.isArray(data)) {
                // Если массив объектов
                processedData = data.map((item, index) => {
                    if (typeof item === 'object' && item !== null) {
                        return {
                            key: item.id || item.name || `tax_${index}`,
                            name: item.name || item.type || item.label || `Тип налога ${index + 1}`,
                            value: item.value || item.amount || item.rate || 0,
                        };
                    }
                    return null;
                }).filter(Boolean);
            } else if (typeof data === 'object' && data !== null) {
                // Если объект с ключами-названиями
                processedData = Object.entries(data).map(([name, value], index) => ({
                    key: `tax_${index}`,
                    name: name,
                    value: typeof value === 'number' ? value : parseFloat(value) || 0,
                }));
            }
            
            setTaxTypes(processedData);
            
            // Устанавливаем значения формы
            const formValues = {};
            processedData.forEach((item) => {
                formValues[item.key] = item.value;
            });
            form.setFieldsValue(formValues);
        } catch (error) {
            message.error(error.message || 'Ошибка при загрузке типов подоходного налога');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadTaxTypes();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    // Обработка сохранения формы
    const handleSubmit = async (values) => {
        setSaving(true);
        try {
            // Формируем данные для отправки на бэкенд
            const taxTypesData = taxTypes.map((taxType) => {
                const raw = values[taxType.key];
                const parsed = typeof raw === 'number' ? raw : parseFloat(String(raw).replace(',', '.'));
                return {
                    name: taxType.name,
                    value: Number.isNaN(parsed) ? taxType.value : parsed,
                };
            });
            
            await updateIncomeTaxTypes(taxTypesData);
            message.success('Данные подоходного налога успешно обновлены');
            navigate('/admin');
        } catch (error) {
            message.error(error.message || 'Ошибка при сохранении данных подоходного налога');
        } finally {
            setSaving(false);
        }
    };

    return (
        <div style={{ minHeight: '100vh', backgroundColor: '#f0f2f5' }}>
            <AdminHeader />
            <div style={{ 
                padding: '24px', 
                maxWidth: '800px', 
                margin: '0 auto'
            }}>
                <Card
                    title="Редактирование данных о Подоходном налоге"
                    style={{
                        boxShadow: '0 2px 8px rgba(0,0,0,0.1)'
                    }}
                >
                    {loading ? (
                        <LoadingSpinner message="Загрузка данных..." />
                    ) : taxTypes.length === 0 ? (
                        <p>Нет данных о типах подоходного налога</p>
                    ) : (
                        <Form
                            form={form}
                            layout="vertical"
                            onFinish={handleSubmit}
                        >
                            {taxTypes.map((taxType) => (
                                <Form.Item
                                    key={taxType.key}
                                    label={taxType.name}
                                    name={taxType.key}
                                    rules={[
                                        { required: true, message: 'Введите значение' },
                                        () => ({
                                            validator(_, value) {
                                                if (value === '' || value === undefined || value === null) {
                                                    return Promise.reject(new Error('Введите значение'));
                                                }
                                                const n = parseFloat(String(value).replace(',', '.'));
                                                if (Number.isNaN(n) || n < 0) {
                                                    return Promise.reject(new Error('Значение должно быть неотрицательным'));
                                                }
                                                if (n > 100) {
                                                    return Promise.reject(new Error('Значение не больше 100'));
                                                }
                                                return Promise.resolve();
                                            },
                                        }),
                                    ]}
                                >
                                    <Input
                                        style={{ width: '100%' }}
                                        placeholder="Введите значение"
                                        addonAfter="%"
                                        inputMode="decimal"
                                        autoComplete="off"
                                    />
                                </Form.Item>
                            ))}

                            <Form.Item>
                                <Button
                                    type="primary"
                                    htmlType="submit"
                                    loading={saving}
                                >
                                    Сохранить
                                </Button>
                            </Form.Item>
                        </Form>
                    )}
                </Card>
            </div>
        </div>
    );
}

export default EditIncomeTaxPage;




