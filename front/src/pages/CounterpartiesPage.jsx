import { useEffect, useState } from 'react';
import { Button, Form, Input, message, Modal, Popconfirm, Space, Switch, Table } from 'antd';
import { DeleteOutlined, EditOutlined, PlusOutlined } from '@ant-design/icons';
import UserHeader from '../components/Header/UserHeader';
import { useAuth } from '../context/AuthContext';
import {
    createCounterparty,
    deleteCounterparty,
    getCounterparties,
    updateCounterparty,
} from '../api/counterparties';

const { TextArea } = Input;

function CounterpartiesPage() {
    const { user } = useAuth();
    const [counterparties, setCounterparties] = useState([]);
    const [loading, setLoading] = useState(false);
    const [searchValue, setSearchValue] = useState('');
    const [modalVisible, setModalVisible] = useState(false);
    const [editingCounterparty, setEditingCounterparty] = useState(null);
    const [form] = Form.useForm();

    const loadCounterparties = async () => {
        if (!user?.id) return;
        setLoading(true);
        try {
            const data = await getCounterparties();
            setCounterparties(data || []);
        } catch (error) {
            message.error(error.message || 'Ошибка при загрузке контрагентов');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadCounterparties();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [user?.id]);

    const openCreateModal = () => {
        setEditingCounterparty(null);
        form.resetFields();
        form.setFieldsValue({ is_active: true });
        setModalVisible(true);
    };

    const openEditModal = (counterparty) => {
        setEditingCounterparty(counterparty);
        form.setFieldsValue(counterparty);
        setModalVisible(true);
    };

    const handleSubmit = async () => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            const values = await form.validateFields();
            if (editingCounterparty) {
                await updateCounterparty(editingCounterparty.id, values);
                message.success('Контрагент обновлен');
            } else {
                await createCounterparty(values);
                message.success('Контрагент создан');
            }
            setModalVisible(false);
            setEditingCounterparty(null);
            form.resetFields();
            loadCounterparties();
        } catch (error) {
            if (!error?.errorFields) {
                message.error(error.message || 'Ошибка при сохранении контрагента');
            }
        }
    };

    const handleDelete = async (counterpartyId) => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            await deleteCounterparty(counterpartyId);
            message.success('Контрагент удален');
            loadCounterparties();
        } catch (error) {
            message.error(error.message || 'Ошибка при удалении контрагента');
        }
    };

    const columns = [
        { title: 'Название', dataIndex: 'name', key: 'name', width: 220 },
        { title: 'УНП', dataIndex: 'unp', key: 'unp', width: 130 },
        { title: 'Форма', dataIndex: 'legal_form', key: 'legal_form', width: 120 },
        { title: 'Юр. адрес', dataIndex: 'legal_adress', key: 'legal_adress', width: 220, ellipsis: true },
        { title: 'Контактное лицо', dataIndex: 'contact_person', key: 'contact_person', width: 180 },
        { title: 'Телефон', dataIndex: 'phone', key: 'phone', width: 130 },
        { title: 'Email', dataIndex: 'email', key: 'email', width: 180 },
        { title: 'Заметки', dataIndex: 'notes', key: 'notes', width: 220, ellipsis: true },
        {
            title: 'Активен',
            dataIndex: 'is_active',
            key: 'is_active',
            width: 100,
            render: (value) => (value ? 'Да' : 'Нет'),
            filters: [
                { text: 'Активные', value: true },
                { text: 'Неактивные', value: false },
            ],
            onFilter: (value, record) => record.is_active === value,
        },
        {
            title: 'Действия',
            key: 'actions',
            fixed: 'right',
            width: 120,
            render: (_, record) => (
                <Space size="small">
                    <Button type="primary" icon={<EditOutlined />} size="small" onClick={() => openEditModal(record)} />
                    <Popconfirm
                        title="Удалить контрагента?"
                        onConfirm={() => handleDelete(record.id)}
                        okText="Да"
                        cancelText="Нет"
                    >
                        <Button danger icon={<DeleteOutlined />} size="small" />
                    </Popconfirm>
                </Space>
            ),
        },
    ];

    const normalizedSearchValue = searchValue.trim().toLowerCase();
    const filteredCounterparties = counterparties.filter((item) => {
        if (!normalizedSearchValue) {
            return true;
        }
        const searchableFields = [
            item.name,
            item.unp,
            item.legal_form,
            item.legal_adress,
            item.contact_person,
            item.phone,
            item.email,
            item.notes,
            item.is_active ? 'активен' : 'неактивен',
        ];
        return searchableFields
            .filter(Boolean)
            .some((field) => String(field).toLowerCase().includes(normalizedSearchValue));
    });

    return (
        <div style={{ minHeight: '100vh', backgroundColor: '#f0f2f5' }}>
            <UserHeader />
            <div style={{ padding: '24px', maxWidth: '1200px', margin: '0 auto' }}>
                <h2>Контрагенты</h2>
                <Space style={{ marginBottom: '16px' }}>
                    <Button type="primary" icon={<PlusOutlined />} onClick={openCreateModal}>
                        Добавить контрагента
                    </Button>
                    <Input.Search
                        allowClear
                        placeholder="Поиск по всем полям контрагента"
                        onChange={(event) => setSearchValue(event.target.value)}
                        style={{ width: 360 }}
                    />
                </Space>

                <Table
                    columns={columns}
                    dataSource={filteredCounterparties}
                    rowKey="id"
                    loading={loading}
                    pagination={{ pageSize: 10 }}
                    scroll={{ x: 1250 }}
                />
            </div>

            <Modal
                title={editingCounterparty ? 'Редактировать контрагента' : 'Создать контрагента'}
                open={modalVisible}
                onOk={handleSubmit}
                onCancel={() => {
                    setModalVisible(false);
                    setEditingCounterparty(null);
                    form.resetFields();
                }}
                okText="Сохранить"
                cancelText="Отмена"
                width={700}
            >
                <Form form={form} layout="vertical" initialValues={{ is_active: true }}>
                    <Form.Item
                        name="name"
                        label="Название"
                        rules={[{ required: true, message: 'Введите название контрагента' }, { max: 255, message: 'Максимум 255 символов' }]}
                    >
                        <Input placeholder="ООО Ромашка / Иванов И.И." />
                    </Form.Item>
                    <Form.Item
                        name="unp"
                        label="УНП"
                        rules={[
                            { required: true, message: 'Введите УНП' },
                            { pattern: /^\d{9}$/, message: 'УНП должен содержать 9 цифр' },
                        ]}
                    >
                        <Input placeholder="123456789" maxLength={9} />
                    </Form.Item>
                    <Form.Item name="legal_form" label="Форма">
                        <Input placeholder="ООО / ИП / ОАО / физлицо" maxLength={50} />
                    </Form.Item>
                    <Form.Item name="legal_adress" label="Юридический адрес">
                        <TextArea rows={2} />
                    </Form.Item>
                    <Form.Item name="contact_person" label="Контактное лицо">
                        <Input maxLength={255} />
                    </Form.Item>
                    <Form.Item name="phone" label="Телефон">
                        <Input maxLength={20} />
                    </Form.Item>
                    <Form.Item name="email" label="Email" rules={[{ type: 'email', message: 'Некорректный email' }]}>
                        <Input maxLength={255} />
                    </Form.Item>
                    <Form.Item name="notes" label="Заметки">
                        <TextArea rows={3} />
                    </Form.Item>
                    <Form.Item name="is_active" label="Активен" valuePropName="checked">
                        <Switch />
                    </Form.Item>
                </Form>
            </Modal>
        </div>
    );
}

export default CounterpartiesPage;
