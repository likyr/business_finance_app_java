import { Card, Space, Typography } from 'antd';
import { Link } from 'react-router-dom';
import UserHeader from '../components/Header/UserHeader';

const { Title, Text } = Typography;

function SettingsPage() {
    return (
        <div style={{ minHeight: '100vh', backgroundColor: '#f0f2f5' }}>
            <UserHeader />
            <div style={{ padding: '24px', maxWidth: '1000px', margin: '0 auto' }}>
                <Title level={2}>Настройки</Title>
                <Space direction="vertical" size="middle" style={{ width: '100%' }}>
                    <Card>
                        <Title level={4} style={{ marginTop: 0 }}>Управление категориями</Title>
                        <Text>Настройка категорий расходов пользователя.</Text>
                        <div style={{ marginTop: 12 }}>
                            <Link to="/user/categories">Перейти к категориям</Link>
                        </div>
                    </Card>
                    <Card>
                        <Title level={4} style={{ marginTop: 0 }}>Управление контрагентами</Title>
                        <Text>Создание и редактирование контрагентов для доходов и расходов.</Text>
                        <div style={{ marginTop: 12 }}>
                            <Link to="/user/counterparties">Перейти к контрагентам</Link>
                        </div>
                    </Card>
                </Space>
            </div>
        </div>
    );
}

export default SettingsPage;
