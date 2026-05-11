import { useState, useEffect, useMemo } from 'react';
import { Table, Card, Input, message, Button, Space } from 'antd';
import { useNavigate } from 'react-router-dom';
import AdminHeader from '../components/Header/AdminHeader';
import { getRegions, getActivityTypes, getUnifiedTaxRates, updateUnifiedTaxRate } from '../api/taxes';
import LoadingSpinner from '../components/LoadingSpinner';

function EditUnifiedTaxPage() {
    const navigate = useNavigate();
    const [regions, setRegions] = useState([]);
    const [activityTypes, setActivityTypes] = useState([]);
    const [taxRates, setTaxRates] = useState({});
    const [editedTaxRates, setEditedTaxRates] = useState({});
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);

    // Загрузка данных
    const loadData = async () => {
        setLoading(true);
        try {
            const [regionsData, activityTypesData, ratesData] = await Promise.all([
                getRegions(),
                getActivityTypes(),
                getUnifiedTaxRates()
            ]);

            // Обработка регионов
            const processedRegions = Array.isArray(regionsData)
                ? regionsData.map(item => typeof item === 'string' ? item : (item.name || item.value || item))
                : Object.keys(regionsData);

            // Обработка видов деятельности
            const processedActivityTypes = Array.isArray(activityTypesData)
                ? activityTypesData.map(item => typeof item === 'string' ? item : (item.name || item.value || item))
                : Object.keys(activityTypesData);

            setRegions(processedRegions);
            setActivityTypes(processedActivityTypes);

            // Обработка ставок налога
            let processedRates = {};
            
            if (Array.isArray(ratesData)) {
                // Формат: [{ region: "Минск", activity_type: "Торговля", rate: 50.0 }, ...]
                ratesData.forEach(item => {
                    const region = item.region || item.region_name;
                    const activityType = item.activity_type || item.activity_type_name;
                    const rate = item.rate || item.value || 0;
                    if (region && activityType) {
                        if (!processedRates[region]) {
                            processedRates[region] = {};
                        }
                        processedRates[region][activityType] = rate;
                    }
                });
            } else if (typeof ratesData === 'object' && ratesData !== null) {
                // Формат: { "Минск": { "Торговля": 50.0, "Услуги": 30.0 }, ... }
                processedRates = ratesData;
            }

            setTaxRates(processedRates);
            setEditedTaxRates(processedRates);
        } catch (error) {
            message.error(error.message || 'Ошибка при загрузке данных');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadData();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    // Обработка изменения значения в ячейке (локально, без сохранения на сервер)
    const handleRateChange = (region, activityType, value) => {
        setEditedTaxRates(prev => ({
            ...prev,
            [region]: {
                ...prev[region],
                [activityType]: value || 0,
            },
        }));
    };

    const hasUnsavedChanges = useMemo(() => {
        return JSON.stringify(editedTaxRates) !== JSON.stringify(taxRates);
    }, [editedTaxRates, taxRates]);

    const handleSave = async () => {
        if (!hasUnsavedChanges) {
            message.info('Нет изменений для сохранения');
            return;
        }

        setSaving(true);
        try {
            const updates = [];

            regions.forEach(region => {
                activityTypes.forEach(activityType => {
                    const originalRate = taxRates[region]?.[activityType] ?? 0;
                    const editedRate = editedTaxRates[region]?.[activityType] ?? 0;

                    if (originalRate !== editedRate) {
                        updates.push(updateUnifiedTaxRate(region, activityType, editedRate));
                    }
                });
            });

            await Promise.all(updates);
            setTaxRates(editedTaxRates);
            message.success('Изменения успешно сохранены');
        } catch (error) {
            message.error(error.message || 'Ошибка при сохранении изменений');
        } finally {
            setSaving(false);
        }
    };

    // Формирование колонок таблицы
    const columns = useMemo(() => {
        const baseColumns = [
            {
                title: 'Вид деятельности',
                dataIndex: 'activityType',
                key: 'activityType',
                fixed: 'left',
                width: 200,
                render: (text) => <strong>{text}</strong>,
            },
        ];

        const regionColumns = regions.map(region => ({
            title: region,
            key: region,
            dataIndex: region,
            width: 150,
            align: 'center',
            render: (_, record) => {
                const currentRate = editedTaxRates[region]?.[record.activityType] ?? 0;

                return (
                    <Input
                        value={currentRate === undefined || currentRate === null ? '' : String(currentRate)}
                        style={{ width: '100%' }}
                        disabled={saving}
                        onChange={(e) => {
                            const v = e.target.value;
                            const num = v === '' ? 0 : parseFloat(v.replace(',', '.'));
                            handleRateChange(region, record.activityType, Number.isNaN(num) ? 0 : num);
                        }}
                        addonAfter="р"
                        placeholder="0.00"
                        inputMode="decimal"
                        autoComplete="off"
                    />
                );
            },
        }));

        return [...baseColumns, ...regionColumns];
    }, [regions, editedTaxRates, saving]);

    // Формирование данных для таблицы
    const tableData = useMemo(() => {
        return activityTypes.map(activityType => ({
            key: activityType,
            activityType,
        }));
    }, [activityTypes]);

    return (
        <div style={{ minHeight: '100vh', backgroundColor: '#f0f2f5' }}>
            <AdminHeader />
            <div style={{ 
                padding: '24px', 
                maxWidth: '100%', 
                margin: '0 auto',
                overflowX: 'auto'
            }}>
                <Card
                    title="Редактирование данных о Едином налоге"
                    extra={
                        <Space>
                            <Button onClick={() => navigate('/admin')}>
                                Назад
                            </Button>
                            <Button
                                type="primary"
                                onClick={handleSave}
                                loading={saving}
                                disabled={!hasUnsavedChanges}
                            >
                                Сохранить
                            </Button>
                        </Space>
                    }
                    style={{
                        boxShadow: '0 2px 8px rgba(0,0,0,0.1)'
                    }}
                >
                    {loading ? (
                        <LoadingSpinner message="Загрузка данных..." />
                    ) : regions.length === 0 || activityTypes.length === 0 ? (
                        <p>Нет данных о регионах или видах деятельности</p>
                    ) : (
                        <div style={{ overflowX: 'auto' }}>
                            <Table
                                columns={columns}
                                dataSource={tableData}
                                pagination={false}
                                scroll={{ x: 'max-content' }}
                                bordered
                                size="middle"
                                style={{
                                    minWidth: 400 + regions.length * 150,
                                }}
                            />
                        </div>
                    )}
                </Card>
            </div>
        </div>
    );
}

export default EditUnifiedTaxPage;
