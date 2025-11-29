import { useState } from 'react'

function Configuration() {
    const [config, setConfig] = useState({
        emailHost: 'smtp.gmail.com',
        emailPort: '587',
        emailUsername: '',
        emailPassword: '',
        telegramToken: '',
        whatsappApiKey: '',
        smsApiKey: ''
    })
    const [saved, setSaved] = useState(false)

    const handleChange = (e) => {
        setConfig({
            ...config,
            [e.target.name]: e.target.value
        })
    }

    const handleSubmit = (e) => {
        e.preventDefault()
        // TODO: Save configuration to backend
        console.log('Saving configuration:', config)
        setSaved(true)
        setTimeout(() => setSaved(false), 3000)
    }

    return (
        <div>
            <h1>⚙️ Конфигурация</h1>
            <p style={{ color: '#64748b', marginBottom: '20px' }}>
                Настройка каналов уведомлений
            </p>

            {saved && (
                <div className="alert alert-success">
                    ✅ Настройки успешно сохранены!
                </div>
            )}

            <form onSubmit={handleSubmit}>
                <div className="card">
                    <h2>📧 Email (SMTP)</h2>

                    <div className="form-group">
                        <label>SMTP Host</label>
                        <input
                            type="text"
                            name="emailHost"
                            value={config.emailHost}
                            onChange={handleChange}
                            placeholder="smtp.gmail.com"
                        />
                    </div>

                    <div className="form-group">
                        <label>SMTP Port</label>
                        <input
                            type="number"
                            name="emailPort"
                            value={config.emailPort}
                            onChange={handleChange}
                            placeholder="587"
                        />
                    </div>

                    <div className="form-group">
                        <label>Email Username</label>
                        <input
                            type="email"
                            name="emailUsername"
                            value={config.emailUsername}
                            onChange={handleChange}
                            placeholder="your-email@gmail.com"
                        />
                    </div>

                    <div className="form-group">
                        <label>Email Password / App Password</label>
                        <input
                            type="password"
                            name="emailPassword"
                            value={config.emailPassword}
                            onChange={handleChange}
                            placeholder="••••••••••••••••"
                        />
                        <small style={{ color: '#64748b', display: 'block', marginTop: '4px' }}>
                            Для Gmail используйте App Password
                        </small>
                    </div>
                </div>

                <div className="card">
                    <h2>📱 Telegram</h2>

                    <div className="form-group">
                        <label>Bot Token</label>
                        <input
                            type="text"
                            name="telegramToken"
                            value={config.telegramToken}
                            onChange={handleChange}
                            placeholder="1234567890:ABCdefGHIjklMNOpqrsTUVwxyz"
                        />
                        <small style={{ color: '#64748b', display: 'block', marginTop: '4px' }}>
                            Получите токен от @BotFather в Telegram
                        </small>
                    </div>
                </div>

                <div className="card">
                    <h2>💬 WhatsApp</h2>

                    <div className="form-group">
                        <label>API Key</label>
                        <input
                            type="text"
                            name="whatsappApiKey"
                            value={config.whatsappApiKey}
                            onChange={handleChange}
                            placeholder="your-whatsapp-api-key"
                        />
                    </div>
                </div>

                <div className="card">
                    <h2>📲 SMS</h2>

                    <div className="form-group">
                        <label>API Key</label>
                        <input
                            type="text"
                            name="smsApiKey"
                            value={config.smsApiKey}
                            onChange={handleChange}
                            placeholder="your-sms-api-key"
                        />
                        <small style={{ color: '#64748b', display: 'block', marginTop: '4px' }}>
                            Twilio, Nexmo, или другой провайдер
                        </small>
                    </div>
                </div>

                <button type="submit" className="btn btn-primary" style={{ width: 'auto' }}>
                    💾 Сохранить настройки
                </button>
            </form>
        </div>
    )
}

export default Configuration
