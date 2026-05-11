import { useState, useEffect, useRef, useCallback } from 'react';
import { Table, Button, Space, message, Popconfirm, DatePicker, Card, Select } from 'antd';
import { EditOutlined, DeleteOutlined, PlusOutlined, DownloadOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import isSameOrAfter from 'dayjs/plugin/isSameOrAfter';
import isSameOrBefore from 'dayjs/plugin/isSameOrBefore';
import { useNavigate } from 'react-router-dom';
import UserHeader from '../components/Header/UserHeader';
import ExpenseForm from '../components/ExpenseForm';
import IncomeForm from '../components/IncomeForm';
import AccountForm from '../components/AccountForm';
import { useAuth } from '../context/AuthContext';
import { 
    getExpenses, createExpense, updateExpense, deleteExpense,
    getIncome, createIncome, updateIncome, deleteIncome,
    exportExpenses, exportIncome
} from '../api/expenses';
import { getExpenseCategories } from '../api/expenseCategories';
import { getCounterparties } from '../api/counterparties';
import { getAccounts, createAccount, updateAccount, deleteAccount } from '../api/accounts';
import { getCurrencyRates } from '../api/currency';
import { convertUsingBynPerUnit, ratesResponseToMap } from '../utils/currency';

const { RangePicker } = DatePicker;
const DISPLAY_CURRENCIES = ['BYN', 'RUB', 'USD'];
dayjs.extend(isSameOrAfter);
dayjs.extend(isSameOrBefore);

function UserPage() {
    const navigate = useNavigate();
    const { user } = useAuth();
    const [expenses, setExpenses] = useState([]);
    const [income, setIncome] = useState([]);
    const [categories, setCategories] = useState([]);
    const [counterparties, setCounterparties] = useState([]);
    const [accounts, setAccounts] = useState([]);
    const [loading, setLoading] = useState(false);
    const [expenseFormVisible, setExpenseFormVisible] = useState(false);
    const [incomeFormVisible, setIncomeFormVisible] = useState(false);
    const [editingExpense, setEditingExpense] = useState(null);
    const [editingIncome, setEditingIncome] = useState(null);
    const [accountFormVisible, setAccountFormVisible] = useState(false);
    const [editingAccount, setEditingAccount] = useState(null);
    const [expenseDisplayCurrency, setExpenseDisplayCurrency] = useState('BYN');
    const [incomeDisplayCurrency, setIncomeDisplayCurrency] = useState('BYN');
    const [ratesByDate, setRatesByDate] = useState({});
    const ratesRef = useRef({});

    const loadExpenses = async () => {
        if (!user?.id) return;
        setLoading(true);
        try {
            const data = await getExpenses();
            setExpenses(data || []);
        } catch (error) {
            message.error(error.message || 'Ошибка при загрузке расходов');
        } finally {
            setLoading(false);
        }
    };

    const loadIncome = async () => {
        if (!user?.id) return;
        setLoading(true);
        try {
            const data = await getIncome();
            setIncome(data || []);
        } catch (error) {
            message.error(error.message || 'Ошибка при загрузке доходов');
        } finally {
            setLoading(false);
        }
    };

    const loadCategories = async () => {
        if (!user?.id) return;
        try {
            const data = await getExpenseCategories();
            setCategories(data || []);
        } catch (error) {
            message.error(error.message || 'Ошибка при загрузке категорий');
        }
    };

    const loadCounterparties = async () => {
        if (!user?.id) return;
        try {
            const data = await getCounterparties();
            setCounterparties(data || []);
        } catch (error) {
            message.error(error.message || 'Ошибка при загрузке контрагентов');
        }
    };

    const loadAccounts = async () => {
        if (!user?.id) return;
        try {
            const data = await getAccounts();
            setAccounts(data || []);
        } catch (error) {
            message.error(error.message || 'Ошибка при загрузке счетов');
        }
    };

    useEffect(() => {
        if (user?.id) {
            loadExpenses();
            loadIncome();
            loadCategories();
            loadCounterparties();
            loadAccounts();
        }
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [user?.id]);

    const ensureRatesForDate = useCallback(async (dateStr) => {
        if (!dateStr) {
            return null;
        }
        if (ratesRef.current[dateStr]) {
            return ratesRef.current[dateStr];
        }
        try {
            const data = await getCurrencyRates(dateStr);
            const map = ratesResponseToMap(data);
            ratesRef.current[dateStr] = map;
            setRatesByDate({ ...ratesRef.current });
            return map;
        } catch {
            return null;
        }
    }, []);

    useEffect(() => {
        if (!user?.id) {
            return;
        }
        const dates = [
            ...new Set([...expenses.map((e) => e.date), ...income.map((i) => i.date)]),
        ].filter(Boolean);
        let cancelled = false;
        (async () => {
            for (const d of dates) {
                if (ratesRef.current[d]) {
                    continue;
                }
                try {
                    const data = await getCurrencyRates(d);
                    ratesRef.current[d] = ratesResponseToMap(data);
                } catch (err) {
                    message.warning(err.message || 'Не удалось загрузить курсы НБРБ');
                }
            }
            if (!cancelled) {
                setRatesByDate({ ...ratesRef.current });
            }
        })();
        return () => {
            cancelled = true;
        };
    }, [user?.id, expenses, income]);

    const handleExpenseSubmit = async (values) => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            if (editingExpense) {
                await updateExpense(editingExpense.id, values);
                message.success('Расход успешно обновлен');
            } else {
                await createExpense(values);
                message.success('Расход успешно добавлен');
            }
            setExpenseFormVisible(false);
            setEditingExpense(null);
            loadExpenses();
            loadAccounts();
        } catch (error) {
            message.error(error.message || 'Ошибка при сохранении расхода');
            throw error;
        }
    };

    const handleIncomeSubmit = async (values) => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            if (editingIncome) {
                await updateIncome(editingIncome.id, values);
                message.success('Доход успешно обновлен');
            } else {
                await createIncome(values);
                message.success('Доход успешно добавлен');
            }
            setIncomeFormVisible(false);
            setEditingIncome(null);
            loadIncome();
            loadAccounts();
        } catch (error) {
            message.error(error.message || 'Ошибка при сохранении дохода');
            throw error;
        }
    };

    const handleExpenseDelete = async (id) => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            await deleteExpense(id);
            message.success('Расход успешно удален');
            loadExpenses();
            loadAccounts();
        } catch (error) {
            message.error(error.message || 'Ошибка при удалении расхода');
        }
    };

    const handleIncomeDelete = async (id) => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            await deleteIncome(id);
            message.success('Доход успешно удален');
            loadIncome();
            loadAccounts();
        } catch (error) {
            message.error(error.message || 'Ошибка при удалении дохода');
        }
    };

    const handleAccountSubmit = async (values) => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            if (editingAccount) {
                await updateAccount(editingAccount.id, values);
                message.success('Счет успешно обновлен');
            } else {
                await createAccount(values);
                message.success('Счет успешно добавлен');
            }
            setEditingAccount(null);
            setAccountFormVisible(false);
            loadAccounts();
        } catch (error) {
            message.error(error.message || 'Ошибка при сохранении счета');
            throw error;
        }
    };

    const handleAccountDelete = async (id) => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            await deleteAccount(id);
            message.success('Счет успешно удален');
            loadAccounts();
            loadExpenses();
            loadIncome();
        } catch (error) {
            message.error(error.message || 'Ошибка при удалении счета');
        }
    };

    const downloadFile = (blob, fileName) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('download', fileName);
        document.body.appendChild(link);
        link.click();
        link.remove();
        window.URL.revokeObjectURL(url);
    };

    const handleExportExpenses = async () => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            const blob = await exportExpenses();
            downloadFile(blob, 'expenses.xlsx');
            message.success('Экспорт расходов выполнен');
        } catch (error) {
            message.error(error.message || 'Ошибка при экспорте расходов');
        }
    };

    const handleExportIncome = async () => {
        if (!user?.id) {
            message.error('Пользователь не авторизован');
            return;
        }
        try {
            const blob = await exportIncome();
            downloadFile(blob, 'income.xlsx');
            message.success('Экспорт доходов выполнен');
        } catch (error) {
            message.error(error.message || 'Ошибка при экспорте доходов');
        }
    };

    const expenseColumns = [
        {
            title: 'Дата',
            dataIndex: 'date',
            key: 'date',
            width: 120,
            sorter: (a, b) => dayjs(a.date).unix() - dayjs(b.date).unix(),
            filterDropdown: ({ setSelectedKeys, confirm, clearFilters }) => (
                <div style={{ padding: 8 }}>
                    <Space direction="vertical" style={{ width: '100%' }}>
                        <RangePicker
                            onChange={(dates) => {
                                if (dates && dates[0] && dates[1]) {
                                    setSelectedKeys([`${dates[0].format('YYYY-MM-DD')}|${dates[1].format('YYYY-MM-DD')}`]);
                                } else {
                                    setSelectedKeys([]);
                                }
                            }}
                            format="YYYY-MM-DD"
                        />
                        <Space style={{ marginTop: 8 }}>
                            <Button
                                onClick={() => {
                                    confirm();
                                }}
                                size="small"
                                type="primary"
                            >
                                Применить
                            </Button>
                            <Button
                                onClick={() => {
                                    setSelectedKeys([]);
                                    clearFilters();
                                    confirm();
                                }}
                                size="small"
                            >
                                Сбросить
                            </Button>
                        </Space>
                    </Space>
                </div>
            ),
            onFilter: (value, record) => {
                if (!value || typeof value !== 'string' || !value.includes('|')) return true;
                const [start, end] = value.split('|');
                const recordDate = dayjs(record.date);
                const startDate = dayjs(start);
                const endDate = dayjs(end);
                return recordDate.isSameOrAfter(startDate, 'day') && recordDate.isSameOrBefore(endDate, 'day');
            },
        },
        {
            title: 'Название',
            dataIndex: 'name',
            key: 'name',
        },
        {
            title: 'Сумма',
            dataIndex: 'amount',
            key: 'amount',
            width: 130,
            render: (_, record) =>
                `${parseFloat(record.amount || 0).toFixed(2)} ${record.currency || 'BYN'}`,
            sorter: (a, b) => parseFloat(a.amount) - parseFloat(b.amount),
        },
        {
            title: `Эквивалент (${expenseDisplayCurrency})`,
            key: 'equiv',
            width: 150,
            render: (_, record) => {
                const m = ratesByDate[record.date];
                const from = record.currency || 'BYN';
                if (!m) {
                    return '—';
                }
                const v = convertUsingBynPerUnit(record.amount, from, expenseDisplayCurrency, m);
                return Number.isNaN(v) ? '—' : `${v.toFixed(2)} ${expenseDisplayCurrency}`;
            },
        },
        {
            title: 'Категория',
            dataIndex: 'category',
            key: 'category',
            width: 150,
            filters: categories.map((category) => ({
                text: category.name,
                value: category.name,
            })),
            onFilter: (value, record) => record.category === value,
            sorter: (a, b) => (a.category || '').localeCompare(b.category || ''),
        },
        {
            title: 'Описание',
            dataIndex: 'description',
            key: 'description',
            ellipsis: true,
        },
        {
            title: 'Контрагент',
            dataIndex: 'counterparty',
            key: 'counterparty',
            width: 200,
            filters: [
                ...counterparties.map((counterparty) => ({
                    text: counterparty.name,
                    value: counterparty.name,
                })),
                { text: 'Без контрагента', value: '__NO_COUNTERPARTY__' },
            ],
            onFilter: (value, record) =>
                value === '__NO_COUNTERPARTY__'
                    ? !record.counterparty
                    : record.counterparty === value,
            sorter: (a, b) => (a.counterparty || '').localeCompare(b.counterparty || ''),
        },
        {
            title: 'Действия',
            key: 'actions',
            width: 100,
            render: (_, record) => (
                <Space size="small">
                    <Button
                        type="primary"
                        icon={<EditOutlined />}
                        size="small"
                        onClick={() => {
                            setEditingExpense(record);
                            setExpenseFormVisible(true);
                        }}
                    />
                    <Popconfirm
                        title="Вы уверены, что хотите удалить этот расход?"
                        onConfirm={() => handleExpenseDelete(record.id)}
                        okText="Да"
                        cancelText="Нет"
                    >
                        <Button
                            danger
                            icon={<DeleteOutlined />}
                            size="small"
                        />
                    </Popconfirm>
                </Space>
            ),
        },
    ];

    const incomeColumns = [
        {
            title: 'Дата',
            dataIndex: 'date',
            key: 'date',
            width: 120,
            sorter: (a, b) => dayjs(a.date).unix() - dayjs(b.date).unix(),
            filterDropdown: ({ setSelectedKeys, confirm, clearFilters }) => (
                <div style={{ padding: 8 }}>
                    <Space direction="vertical" style={{ width: '100%' }}>
                        <RangePicker
                            onChange={(dates) => {
                                if (dates && dates[0] && dates[1]) {
                                    setSelectedKeys([`${dates[0].format('YYYY-MM-DD')}|${dates[1].format('YYYY-MM-DD')}`]);
                                } else {
                                    setSelectedKeys([]);
                                }
                            }}
                            format="YYYY-MM-DD"
                        />
                        <Space style={{ marginTop: 8 }}>
                            <Button
                                onClick={() => {
                                    confirm();
                                }}
                                size="small"
                                type="primary"
                            >
                                Применить
                            </Button>
                            <Button
                                onClick={() => {
                                    setSelectedKeys([]);
                                    clearFilters();
                                    confirm();
                                }}
                                size="small"
                            >
                                Сбросить
                            </Button>
                        </Space>
                    </Space>
                </div>
            ),
            onFilter: (value, record) => {
                if (!value || typeof value !== 'string' || !value.includes('|')) return true;
                const [start, end] = value.split('|');
                const recordDate = dayjs(record.date);
                const startDate = dayjs(start);
                const endDate = dayjs(end);
                return recordDate.isSameOrAfter(startDate, 'day') && recordDate.isSameOrBefore(endDate, 'day');
            },
        },
        {
            title: 'Название',
            dataIndex: 'name',
            key: 'name',
        },
        {
            title: 'Сумма',
            dataIndex: 'amount',
            key: 'amount',
            width: 130,
            render: (_, record) =>
                `${parseFloat(record.amount || 0).toFixed(2)} ${record.currency || 'BYN'}`,
            sorter: (a, b) => parseFloat(a.amount) - parseFloat(b.amount),
        },
        {
            title: `Эквивалент (${incomeDisplayCurrency})`,
            key: 'equiv',
            width: 150,
            render: (_, record) => {
                const m = ratesByDate[record.date];
                const from = record.currency || 'BYN';
                if (!m) {
                    return '—';
                }
                const v = convertUsingBynPerUnit(record.amount, from, incomeDisplayCurrency, m);
                return Number.isNaN(v) ? '—' : `${v.toFixed(2)} ${incomeDisplayCurrency}`;
            },
        },
        {
            title: 'Источник',
            dataIndex: 'source',
            key: 'source',
            width: 200,
        },
        {
            title: 'Описание',
            dataIndex: 'description',
            key: 'description',
            ellipsis: true,
        },
        {
            title: 'Контрагент',
            dataIndex: 'counterparty',
            key: 'counterparty',
            width: 200,
            filters: [
                ...counterparties.map((counterparty) => ({
                    text: counterparty.name,
                    value: counterparty.name,
                })),
                { text: 'Без контрагента', value: '__NO_COUNTERPARTY__' },
            ],
            onFilter: (value, record) =>
                value === '__NO_COUNTERPARTY__'
                    ? !record.counterparty
                    : record.counterparty === value,
            sorter: (a, b) => (a.counterparty || '').localeCompare(b.counterparty || ''),
        },
        {
            title: 'Счет',
            dataIndex: 'account',
            key: 'account',
            width: 220,
            filters: [
                ...accounts.map((account) => ({
                    text: account.name,
                    value: account.name,
                })),
                { text: 'Без счета', value: '__NO_ACCOUNT__' },
            ],
            onFilter: (value, record) =>
                value === '__NO_ACCOUNT__'
                    ? !record.account
                    : record.account === value,
            sorter: (a, b) => (a.account || '').localeCompare(b.account || ''),
        },
        {
            title: 'Действия',
            key: 'actions',
            width: 100,
            render: (_, record) => (
                <Space size="small">
                    <Button
                        type="primary"
                        icon={<EditOutlined />}
                        size="small"
                        onClick={() => {
                            setEditingIncome(record);
                            setIncomeFormVisible(true);
                        }}
                    />
                    <Popconfirm
                        title="Вы уверены, что хотите удалить этот доход?"
                        onConfirm={() => handleIncomeDelete(record.id)}
                        okText="Да"
                        cancelText="Нет"
                    >
                        <Button
                            danger
                            icon={<DeleteOutlined />}
                            size="small"
                        />
                    </Popconfirm>
                </Space>
            ),
        },
    ];

    const expenseColumnsWithAccount = [
        ...expenseColumns.slice(0, 6),
        {
            title: 'Счет',
            dataIndex: 'account',
            key: 'account',
            width: 220,
            filters: [
                ...accounts.map((account) => ({
                    text: account.name,
                    value: account.name,
                })),
                { text: 'Без счета', value: '__NO_ACCOUNT__' },
            ],
            onFilter: (value, record) =>
                value === '__NO_ACCOUNT__'
                    ? !record.account
                    : record.account === value,
            sorter: (a, b) => (a.account || '').localeCompare(b.account || ''),
        },
        ...expenseColumns.slice(6),
    ];

    return (
        <div style={{ minHeight: '100vh', backgroundColor: '#f0f2f5' }}>
            <UserHeader />
            <div style={{ padding: '24px', maxWidth: '1400px', margin: '0 auto' }}>
                <div style={{ marginBottom: '24px' }}>
                    <h2>Счета</h2>
                    <div style={{ marginBottom: '16px' }}>
                        <Button
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={() => {
                                setEditingAccount(null);
                                setAccountFormVisible(true);
                            }}
                        >
                            Добавить счет
                        </Button>
                    </div>
                    <div
                        style={{
                            display: 'flex',
                            gap: '16px',
                            flexWrap: 'nowrap',
                            overflowX: 'auto',
                            paddingBottom: '8px',
                            WebkitOverflowScrolling: 'touch',
                        }}
                    >
                        {accounts.map((account) => (
                            <Card
                                key={account.id}
                                title={account.name}
                                style={{ flex: '0 0 auto', width: 240, minWidth: 240 }}
                                actions={[
                                    <EditOutlined
                                        key="edit"
                                        onClick={() => {
                                            setEditingAccount(account);
                                            setAccountFormVisible(true);
                                        }}
                                    />,
                                    <Popconfirm
                                        key="delete"
                                        title="Удалить этот счет?"
                                        onConfirm={() => handleAccountDelete(account.id)}
                                        okText="Да"
                                        cancelText="Нет"
                                    >
                                        <DeleteOutlined />
                                    </Popconfirm>,
                                ]}
                            >
                                <p style={{ marginBottom: 8 }}>Тип: {account.account_type === 'CASH' ? 'Наличные' : 'Расчетный счет'}</p>
                                <p style={{ marginBottom: 0 }}>
                                    Баланс: {parseFloat(account.balance || 0).toFixed(2)} {account.currency}
                                </p>
                            </Card>
                        ))}
                        {accounts.length === 0 && (
                            <Card style={{ flex: '0 0 auto', width: 240, minWidth: 240 }}>Счета пока не добавлены.</Card>
                        )}
                    </div>
                </div>

                <div style={{ marginBottom: '24px' }}>
                    <h2>Расходы</h2>
                    <Space style={{ marginBottom: '16px' }} wrap>
                        <Button
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={() => {
                                if (categories.length === 0) {
                                    message.warning('Сначала добавьте хотя бы одну категорию на странице управления категориями');
                                    navigate('/user/settings');
                                    return;
                                }
                                setEditingExpense(null);
                                setExpenseFormVisible(true);
                            }}
                        >
                            Записать расход
                        </Button>
                        <Button icon={<DownloadOutlined />} onClick={handleExportExpenses}>
                            Экспорт в Excel
                        </Button>
                        <span style={{ marginLeft: 8 }}>Эквивалент (НБРБ на дату):</span>
                        <Select
                            value={expenseDisplayCurrency}
                            onChange={setExpenseDisplayCurrency}
                            style={{ width: 100 }}
                            options={DISPLAY_CURRENCIES.map((c) => ({ value: c, label: c }))}
                        />
                    </Space>
                    <Table
                        columns={expenseColumnsWithAccount}
                        dataSource={expenses}
                        loading={loading}
                        rowKey="id"
                        pagination={{ pageSize: 7 }}
                    />
                </div>

                <div style={{ marginTop: '32px' }}>
                    <h2>Доходы</h2>
                    <Space style={{ marginBottom: '16px' }} wrap>
                        <Button
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={() => {
                                setEditingIncome(null);
                                setIncomeFormVisible(true);
                            }}
                        >
                            Записать доход
                        </Button>
                        <Button icon={<DownloadOutlined />} onClick={handleExportIncome}>
                            Экспорт в Excel
                        </Button>
                        <span style={{ marginLeft: 8 }}>Эквивалент (НБРБ на дату):</span>
                        <Select
                            value={incomeDisplayCurrency}
                            onChange={setIncomeDisplayCurrency}
                            style={{ width: 100 }}
                            options={DISPLAY_CURRENCIES.map((c) => ({ value: c, label: c }))}
                        />
                    </Space>
                    <Table
                        columns={incomeColumns}
                        dataSource={income}
                        loading={loading}
                        rowKey="id"
                        pagination={{ pageSize: 7 }}
                    />
                </div>
            </div>

            <ExpenseForm
                visible={expenseFormVisible}
                onCancel={() => {
                    setExpenseFormVisible(false);
                    setEditingExpense(null);
                }}
                onSubmit={handleExpenseSubmit}
                initialData={editingExpense}
                categories={categories}
                counterparties={counterparties}
                accounts={accounts}
                ensureRatesForDate={ensureRatesForDate}
            />

            <IncomeForm
                visible={incomeFormVisible}
                onCancel={() => {
                    setIncomeFormVisible(false);
                    setEditingIncome(null);
                }}
                onSubmit={handleIncomeSubmit}
                initialData={editingIncome}
                counterparties={counterparties}
                accounts={accounts}
                ensureRatesForDate={ensureRatesForDate}
            />

            <AccountForm
                visible={accountFormVisible}
                onCancel={() => {
                    setAccountFormVisible(false);
                    setEditingAccount(null);
                }}
                onSubmit={handleAccountSubmit}
                initialData={editingAccount}
            />
        </div>
    );
}

export default UserPage;
