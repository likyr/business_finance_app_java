import { useEffect, useRef } from 'react';
import { Modal, Form, Input, DatePicker, Select, message } from 'antd';
import dayjs from 'dayjs';
import { convertUsingBynPerUnit } from '../../utils/currency';

const { TextArea } = Input;

const CURRENCIES = ['BYN', 'RUB', 'USD'];

function parseDecimal(value) {
    if (value === null || value === undefined || value === '') return NaN;
    const n = typeof value === 'number' ? value : parseFloat(String(value).replace(',', '.'));
    return n;
}

function ExpenseForm({
    visible,
    onCancel,
    onSubmit,
    initialData = null,
    categories = [],
    counterparties = [],
    accounts = [],
    ensureRatesForDate,
}) {
    const [form] = Form.useForm();
    const accountId = Form.useWatch('account_id', form);
    const prevAccountRef = useRef(null);

    useEffect(() => {
        if (!visible) {
            prevAccountRef.current = null;
            return;
        }
        if (initialData) {
            // Убираем id и user_id из данных формы, т.к. они не должны попадать в тело запроса
            const { id: _id, user_id: _user_id, ...formData } = initialData;
            form.setFieldsValue({
                ...formData,
                category_id: formData.category_id ?? null,
                counterparty_id: formData.counterparty_id ?? null,
                account_id: formData.account_id ?? null,
                currency: formData.currency || 'BYN',
                amount: formData.amount != null ? String(formData.amount) : '',
                date: formData.date ? dayjs(formData.date) : null,
            });
            prevAccountRef.current = formData.account_id ?? null;
        } else {
            form.resetFields();
            prevAccountRef.current = null;
        }
    }, [visible, initialData, form]);

    useEffect(() => {
        if (!visible || !ensureRatesForDate) {
            return;
        }
        const cur = form.getFieldValue('account_id') ?? accountId ?? null;
        const prev = prevAccountRef.current;
        if (cur === prev) {
            return;
        }
        prevAccountRef.current = cur;
        if (!cur) {
            return;
        }

        const acc = accounts.find((a) => a.id === cur);
        if (!acc) {
            return;
        }

        const dateVal = form.getFieldValue('date');
        const dateStr = dateVal ? dateVal.format('YYYY-MM-DD') : dayjs().format('YYYY-MM-DD');

        let cancelled = false;
        (async () => {
            const map = await ensureRatesForDate(dateStr);
            if (cancelled) {
                return;
            }
            if (!map) {
                message.warning('Не удалось загрузить курсы НБРБ для выбранной даты');
                form.setFieldsValue({ currency: acc.currency });
                return;
            }
            const curCurrency = form.getFieldValue('currency') || 'BYN';
            const amt = parseDecimal(form.getFieldValue('amount'));
            if (Number.isNaN(amt) || amt <= 0) {
                form.setFieldsValue({ currency: acc.currency });
                return;
            }
            if (curCurrency === acc.currency) {
                form.setFieldsValue({ currency: acc.currency });
                return;
            }
            const converted = convertUsingBynPerUnit(amt, curCurrency, acc.currency, map);
            if (Number.isNaN(converted)) {
                message.warning('Не удалось пересчитать сумму по курсу НБРБ');
                form.setFieldsValue({ currency: acc.currency });
                return;
            }
            form.setFieldsValue({
                currency: acc.currency,
                amount: converted.toFixed(2),
            });
        })();

        return () => {
            cancelled = true;
        };
    }, [visible, accountId, accounts, form, ensureRatesForDate]);

    const handleSubmit = async () => {
        try {
            const values = await form.validateFields();
            const amount = parseDecimal(values.amount);
            const formattedValues = {
                ...values,
                amount,
                currency: values.currency || 'BYN',
                account_id: values.account_id ?? null,
                date: values.date ? values.date.format('YYYY-MM-DD') : null,
            };
            await onSubmit(formattedValues);
            form.resetFields();
        } catch (error) {
            if (error.errorFields) {
                message.error('Пожалуйста, заполните все обязательные поля');
            } else {
                message.error(error.message || 'Ошибка при сохранении расхода');
            }
        }
    };

    return (
        <Modal
            title={initialData ? 'Редактировать расход' : 'Добавить расход'}
            open={visible}
            onOk={handleSubmit}
            onCancel={onCancel}
            okText="Сохранить"
            cancelText="Отмена"
            width={600}
        >
            <Form
                form={form}
                layout="vertical"
                initialValues={{
                    date: dayjs(),
                    currency: 'BYN',
                }}
            >
                <Form.Item
                    name="date"
                    label="Дата"
                    rules={[{ required: true, message: 'Пожалуйста, выберите дату' }]}
                >
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                </Form.Item>

                <Form.Item
                    name="name"
                    label="Название"
                    rules={[{ required: true, message: 'Пожалуйста, введите название' }]}
                >
                    <Input placeholder="Название расхода" />
                </Form.Item>

                <Form.Item
                    name="currency"
                    label="Валюта суммы"
                    rules={[{ required: true, message: 'Выберите валюту' }]}
                >
                    <Select options={CURRENCIES.map((c) => ({ value: c, label: c }))} />
                </Form.Item>

                <Form.Item
                    name="amount"
                    label="Сумма"
                    rules={[
                        { required: true, message: 'Пожалуйста, введите сумму' },
                        () => ({
                            validator(_, value) {
                                const n = parseDecimal(value);
                                if (Number.isNaN(n) || n <= 0) {
                                    return Promise.reject(new Error('Сумма должна быть больше 0'));
                                }
                                return Promise.resolve();
                            },
                        }),
                    ]}
                >
                    <Input inputMode="decimal" placeholder="Сумма" autoComplete="off" />
                </Form.Item>

                <Form.Item
                    name="category_id"
                    label="Категория"
                    rules={[{ required: true, message: 'Пожалуйста, выберите категорию' }]}
                >
                    <Select placeholder="Выберите категорию расхода">
                        {categories.map(category => (
                            <Select.Option key={category.id} value={category.id}>
                                {category.name}
                            </Select.Option>
                        ))}
                    </Select>
                </Form.Item>

                <Form.Item
                    name="description"
                    label="Описание"
                >
                    <TextArea rows={4} placeholder="Описание (необязательно)" />
                </Form.Item>

                <Form.Item
                    name="counterparty_id"
                    label="Контрагент"
                >
                    <Select placeholder="Выберите контрагента (необязательно)" allowClear>
                        {counterparties.map((counterparty) => (
                            <Select.Option key={counterparty.id} value={counterparty.id}>
                                {counterparty.name}
                            </Select.Option>
                        ))}
                    </Select>
                </Form.Item>

                <Form.Item
                    name="account_id"
                    label="Счет"
                >
                    <Select placeholder="Выберите счет (необязательно)" allowClear>
                        {accounts.map((account) => (
                            <Select.Option key={account.id} value={account.id}>
                                {account.name} ({account.currency})
                            </Select.Option>
                        ))}
                    </Select>
                </Form.Item>
            </Form>
        </Modal>
    );
}

export default ExpenseForm;
