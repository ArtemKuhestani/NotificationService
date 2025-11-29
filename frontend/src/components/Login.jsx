import { useState } from 'react';
import { authAPI } from '../api';

function Login({ onLogin, onShowRegister }) {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setLoading(true);

        try {
            const response = await authAPI.login(username, password);

            if (response.data.token) {
                onLogin(response.data.token);
            } else {
                setError('Ошибка: токен не получен');
            }
        } catch (err) {
            const errorMessage = err.response?.data?.message 
                || err.response?.data?.error 
                || 'Ошибка входа. Проверьте логин и пароль.';
            setError(errorMessage);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-container">
            <div className="login-card">
                <h1>📧 Notification Service</h1>
                <p>Административная панель</p>

                {error && <div className="alert alert-error">{error}</div>}

                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label>Имя пользователя</label>
                        <input
                            type="text"
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                            required
                            disabled={loading}
                            placeholder="admin"
                            autoComplete="username"
                        />
                    </div>

                    <div className="form-group">
                        <label>Пароль</label>
                        <input
                            type="password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                            disabled={loading}
                            placeholder="••••••••"
                            autoComplete="current-password"
                        />
                    </div>

                    <button type="submit" className="btn btn-primary" disabled={loading}>
                        {loading ? 'Вход...' : 'Войти'}
                    </button>
                </form>

                <p style={{ marginTop: '20px', fontSize: '12px', textAlign: 'center', color: '#64748b' }}>
                    По умолчанию: admin / admin123
                </p>

                {onShowRegister && (
                    <div className="login-footer">
                        <p>
                            Нет аккаунта?{' '}
                            <a
                                href="#"
                                onClick={(e) => {
                                    e.preventDefault();
                                    onShowRegister();
                                }}
                            >
                                Зарегистрироваться
                            </a>
                        </p>
                    </div>
                )}
            </div>
        </div>
    );
}

export default Login;
