import { useState, useEffect } from 'react'
import { notificationsAPI, healthAPI } from '../api'

function Dashboard() {
    const [stats, setStats] = useState({
        total: 0,
        sent: 0,
        failed: 0,
        pending: 0
    })
    const [loading, setLoading] = useState(true)
    const [serverStatus, setServerStatus] = useState(null)

    useEffect(() => {
        fetchData()
    }, [])

    const fetchData = async () => {
        setLoading(true)
        await Promise.all([fetchStats(), fetchHealth()])
        setLoading(false)
    }

    const fetchStats = async () => {
        try {
            const response = await notificationsAPI.getAll()
            const notifications = response.data
            setStats({
                total: notifications.length,
                sent: notifications.filter(n => n.status === 'SENT').length,
                failed: notifications.filter(n => n.status === 'FAILED').length,
                pending: notifications.filter(n => n.status === 'PENDING').length
            })
        } catch (err) {
            console.error('Error fetching stats:', err)
        }
    }

    const fetchHealth = async () => {
        try {
            const response = await healthAPI.check()
            setServerStatus(response.data)
        } catch (err) {
            setServerStatus({ status: 'DOWN', error: err.message })
        }
    }

    if (loading) {
        return <div className="loading">Загрузка...</div>
    }

    return (
        <div>
            <h1>📊 Дашборд</h1>
            <p style={{ color: '#64748b', marginBottom: '30px' }}>
                Обзор статистики уведомлений
            </p>

            <div className="stats-grid">
                <div className="stat-card">
                    <h3>Всего уведомлений</h3>
                    <div className="value" style={{ color: '#2563eb' }}>{stats.total}</div>
                </div>

                <div className="stat-card">
                    <h3>Отправлено</h3>
                    <div className="value" style={{ color: '#10b981' }}>{stats.sent}</div>
                </div>

                <div className="stat-card">
                    <h3>Ошибки</h3>
                    <div className="value" style={{ color: '#ef4444' }}>{stats.failed}</div>
                </div>

                <div className="stat-card">
                    <h3>В очереди</h3>
                    <div className="value" style={{ color: '#f59e0b' }}>{stats.pending}</div>
                </div>
            </div>

            <div className="card">
                <h2>Быстрые действия</h2>
                <div style={{ display: 'flex', gap: '10px', marginTop: '16px' }}>
                    <button className="btn btn-success">
                        ✉️ Отправить тестовое письмо
                    </button>
                    <button className="btn btn-secondary" onClick={fetchData}>
                        🔄 Обновить статистику
                    </button>
                </div>
            </div>

            <div className="card">
                <h2>Информация о системе</h2>
                <table>
                    <tbody>
                        <tr>
                            <td><strong>Версия:</strong></td>
                            <td>{serverStatus?.version || '1.0.0'}</td>
                        </tr>
                        <tr>
                            <td><strong>Статус сервера:</strong></td>
                            <td>
                                <span className={`badge ${serverStatus?.status === 'UP' ? 'badge-success' : 'badge-danger'}`}>
                                    {serverStatus?.status || 'Unknown'}
                                </span>
                            </td>
                        </tr>
                        <tr>
                            <td><strong>База данных:</strong></td>
                            <td>
                                <span className={`badge ${serverStatus?.database === 'UP' ? 'badge-success' : 'badge-danger'}`}>
                                    {serverStatus?.database || 'Unknown'}
                                </span>
                            </td>
                        </tr>
                        <tr>
                            <td><strong>API:</strong></td>
                            <td><a href="/swagger-ui.html" target="_blank">Swagger UI</a></td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>
    )
}

export default Dashboard
