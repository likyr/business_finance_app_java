import { useEffect } from 'react';
import { Modal, Form, Input, Select, message } from 'antd';

const { useWatch } = Form;

const ACCOUNT_TYPES = [
    { value: 'CASH', label: 'Наличные' },
    { value: 'BANK_ACCOUNT', label: 'Расчетный счет' },
];

const CURRENCIES = ['BYN', 'RUB', 'USD'];

function parseDecimal(value) {
    if (value === null || value === undefined || value === '') return NaN;
    return typeof value === 'number' ? value : parseFloat(String(value).replace(',', '.'));
}

function AccountForm({ visible, onCancel, onSubmit, initialData = null }) {
    const [form] = Form.useForm();
    const currency = useWatch('currency', form);

    useEffect(() => {
        if (!visible) {
            return;
        }
        if (initialData) {
            const { id: _id, user_id: _userId, ...formData } = initialData;
            form.setFieldsValue({
                ...formData,
                balance: formData.balance != null ? String(formData.balance) : '0',
            });
            return;
        }
        form.resetFields();
    }, [visible, initialData, form]);

    const handleSubmit = async () => {
        try {
            const values = await form.validateFields();
            const balance = parseDecimal(values.balance);
            const formattedValues = {
                ...values,
                balance: Number.isNaN(balance) ? 0 : balance,
            };
            await onSubmit(formattedValues);
            form.resetFields();
        } catch (error) {
            if (error.errorFields) {
                message.error('Пожалуйста, заполните обязательные поля');
            } else {
                message.error(error.message || 'Ошибка при сохранении счета');
            }
        }
    };

    return (
        <Modal
            title={initialData ? 'Редактировать счет' : 'Добавить счет'}
            open={visible}
            onOk={handleSubmit}
            onCancel={onCancel}
            okText="Сохранить"
            cancelText="Отмена"
            width={560}
        >
            <Form
                form={form}
                layout="vertical"
                initialValues={{
                    account_type: 'BANK_ACCOUNT',
                    currency: 'BYN',
                    balance: '0',
                }}
            >
                <Form.Item
                    name="name"
                    label="Название счета"
                    rules={[{ required: true, message: 'Введите название счета' }]}
                >
                    <Input placeholder="Например, Основной в Беларусбанке" />
                </Form.Item>

                <Form.Item
                    name="account_type"
                    label="Тип счета"
                    rules={[{ required: true, message: 'Выберите тип счета' }]}
                >
                    <Select options={ACCOUNT_TYPES} />
                </Form.Item>

                <Form.Item
                    name="currency"
                    label="Валюта"
                    rules={[{ required: true, message: 'Выберите валюту' }]}
                >
                    <Select options={CURRENCIES.map((currency) => ({ value: currency, label: currency }))} />
                </Form.Item>

                <Form.Item
                    name="balance"
                    label={currency ? `Текущий баланс (${currency})` : 'Текущий баланс'}
                    rules={[
                        { required: true, message: 'Введите баланс счета' },
                        () => ({
                            validator(_, value) {
                                const n = parseDecimal(value);
                                if (Number.isNaN(n)) {
                                    return Promise.reject(new Error('Введите корректное число'));
                                }
                                return Promise.resolve();
                            },
                        }),
                    ]}
                >
                    <Input inputMode="decimal" style={{ width: '100%' }} autoComplete="off" />
                </Form.Item>
            </Form>
        </Modal>
    );
}

export default AccountForm;
