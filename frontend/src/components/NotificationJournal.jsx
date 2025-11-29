import { useState, useEffect } from 'react'
import { notificationsAPI } from '../api'

function NotificationJournal() {
    const [notifications, setNotifications] = useState([])
    const [loading, setLoading] = useState(true)
    const [filter, setFilter] = useState('all')
    const [error, setError] = useState(null)

    useEffect(() => {
        fetchNotifications()
    }, [])

    const fetchNotifications = async () => {
        setLoading(true)
        setError(null)
        try {
            const response = await notificationsAPI.getAll()
            setNotifications(response.data)
        } catch (err) {
            console.error('Error fetching notifications:', err)
            setError('Не удалось загрузить уведомления')
        } finally {
            setLoading(false)
        }
    }

    const getStatusBadge = (status) => {
        const badges = {
            'SENT': 'badge-success',
            'FAILED': 'badge-danger',
            'PENDING': 'badge-warning',
            'SENDING': 'badge-info'
        }
        return badges[status] || 'badge-info'
    }

    const getChannelIcon = (channel) => {
        const icons = {
            'EMAIL': '✉️',
            'SMS': '📱',
            'TELEGRAM': '💬',
            'WHATSAPP': '📲'
        }
        return icons[channel] || '📨'
    }

    const filteredNotifications = notifications.filter(n => {
        if (filter === 'all') return true
        return n.status === filter
    })

    if (loading) {
        return <div className="loading">Загрузка...</div>
    }

    return (
        <div>
            <h1>📜 Журнал уведомлений</h1>
            <p style={{ color: '#64748b', marginBottom: '20px' }}>
                Просмотр всех отправленных уведомлений
            </p>

            {error && <div className="alert alert-error">{error}</div>}

            <div className="card">
                <div style={{ display: 'flex', gap: '10px', marginBottom: '20px', flexWrap: 'wrap' }}>
                    <select
                        className="form-group"
                        value={filter}
                        onChange={(e) => setFilter(e.target.value)}
                        style={{ width: '200px', marginBottom: 0 }}
                    >
                        <option value="all">Все статусы</option>
                        <option value="SENT">✅ Отправлено</option>
                        <option value="FAILED">❌ Ошибка</option>
                        <option value="PENDING">⏳ В очереди</option>
                        <option value="SENDING">🔄 Отправляется</option>
                    </select>

                    <button className="btn btn-secondary" onClick={fetchNotifications}>
                        🔄 Обновить
                    </button>
                </div>

                <div className="table-container">
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Канал</th>
                                <th>Получатель</th>
                                <th>Сообщение</th>
                                <th>Статус</th>
                                <th>Попытки</th>
                                <th>Дата создания</th>
                            </tr>
                        </thead>
                        <tbody>
                            {filteredNotifications.length === 0 ? (
                                <tr>
                                    <td colSpan="7" style={{ textAlign: 'center', padding: '40px' }}>
                                        {filter === 'all' ? 'Уведомлений пока нет' : `Нет уведомлений со статусом "${filter}"`}
                                    </td>
                                </tr>
                            ) : (
                                filteredNotifications.map(notification => (
                                    <tr key={notification.notificationId}>
                                        <td>#{notification.notificationId}</td>
                                        <td>{getChannelIcon(notification.channelType)} {notification.channelType}</td>
                                        <td style={{ maxWidth: '180px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                                            {notification.recipient}
                                        </td>
                                        <td style={{ maxWidth: '200px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                                            {notification.subject || notification.messageBody || 'N/A'}
                                        </td>
                                        <td>
                                            <span className={`badge ${getStatusBadge(notification.status)}`}>
                                                {notification.status}
                                            </span>
                                        </td>
                                        <td>{notification.retryCount}</td>
                                        <td>{new Date(notification.createdAt).toLocaleString('ru-RU')}</td>
                                    </tr>
                                ))
                            )}
                        </tbody>
                    </table>
                </div>

                <div style={{ marginTop: '20px', color: '#64748b', fontSize: '14px' }}>
                    Показано {filteredNotifications.length} из {notifications.length} уведомлений
                </div>
            </div>
        </div>
    )
}

export default NotificationJournal
