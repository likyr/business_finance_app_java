import { useEffect, useState } from 'react';
import { Button, Form, Input, message, Modal, Popconfirm, Space, Table } from 'antd';
import { DeleteOutlined, EditOutlined, PlusOutlined } from '@ant-design/icons';
import UserHeader from '../components/Header/UserHeader';
import { useAuth } from '../context/AuthContext';
import {
    createExpenseCategory,
    deleteExpenseCategory,
    getExpenseCategories,
    updateExpenseCategory,
} from '../api/expenseCategories';

function ExpenseCategoriesPage() {
    const { user } = useAuth();
    const [categories, setCategories] = useState([]);
    const [loading, setLoading] = useState(false);
    const [modalVisible, setModalVisible] = useState(false);
    const [editingCategory, setEditingCategory] = useState(null);
    const [form] = Form.useForm();

    const loadCategories = async () => {
        if (!user?.id) return;
        setLoading(true);
        try {
            const data = await getExpenseCategories();
            setCategories(data || []);
        } catch (error) {
            message.error(error.message || 'Ошибка при загрузке категорий');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadCategories();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [user?.id]);

    const openCreateModal = () => {
        setEditingCategory(null);
        form.resetFields();
        setModalVisible(true);
    };

    const openEditModal = (category) => {
        setEditingCategory(category);
        form.setFieldsValue({ name: category.name });
        setModalVisible(true);
    };

    const handleSubmit = async () => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            const values = await form.validateFields();
            if (editingCategory) {
                await updateExpenseCategory(editingCategory.id, values);
                message.success('Категория обновлена');
            } else {
                await createExpenseCategory(values);
                message.success('Категория создана');
            }
            setModalVisible(false);
            setEditingCategory(null);
            form.resetFields();
            loadCategories();
        } catch (error) {
            if (!error?.errorFields) {
                message.error(error.message || 'Ошибка при сохранении категории');
            }
        }
    };

    const handleDelete = async (categoryId) => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            await deleteExpenseCategory(categoryId);
            message.success('Категория удалена');
            loadCategories();
        } catch (error) {
            message.error(error.message || 'Ошибка при удалении категории');
        }
    };

    const columns = [
        {
            title: 'Название категории',
            dataIndex: 'name',
            key: 'name',
            sorter: (a, b) => (a.name || '').localeCompare(b.name || ''),
        },
        {
            title: 'Действия',
            key: 'actions',
            width: 120,
            render: (_, record) => (
                <Space size="small">
                    <Button
                        type="primary"
                        icon={<EditOutlined />}
                        size="small"
                        onClick={() => openEditModal(record)}
                    />
                    <Popconfirm
                        title="Удалить категорию?"
                        description="Категорию нельзя удалить, если она используется в расходах."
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

    return (
        <div style={{ minHeight: '100vh', backgroundColor: '#f0f2f5' }}>
            <UserHeader />
            <div style={{ padding: '24px', maxWidth: '1000px', margin: '0 auto' }}>
                <h2>Категории расходов</h2>
                <Button
                    type="primary"
                    icon={<PlusOutlined />}
                    onClick={openCreateModal}
                    style={{ marginBottom: '16px' }}
                >
                    Добавить категорию
                </Button>

                <Table
                    columns={columns}
                    dataSource={categories}
                    rowKey="id"
                    loading={loading}
                    pagination={{ pageSize: 10 }}
                />
            </div>

            <Modal
                title={editingCategory ? 'Редактировать категорию' : 'Создать категорию'}
                open={modalVisible}
                onOk={handleSubmit}
                onCancel={() => {
                    setModalVisible(false);
                    setEditingCategory(null);
                    form.resetFields();
                }}
                okText="Сохранить"
                cancelText="Отмена"
            >
                <Form form={form} layout="vertical">
                    <Form.Item
                        name="name"
                        label="Название"
                        rules={[
                            { required: true, message: 'Введите название категории' },
                            { max: 255, message: 'Максимум 255 символов' },
                        ]}
                    >
                        <Input placeholder="Например: Транспорт" />
                    </Form.Item>
                </Form>
            </Modal>
        </div>
    );
}

export default ExpenseCategoriesPage;
