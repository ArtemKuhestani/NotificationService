import { Link, useLocation } from 'react-router-dom'

function Layout({ children, onLogout }) {
    const location = useLocation()

    return (
        <div className="app">
            <div className="sidebar">
                <h1>📧 NS Admin</h1>
                <nav>
                    <Link to="/" className={location.pathname === '/' ? 'active' : ''}>
                        📊 Дашборд
                    </Link>
                    <Link to="/notifications" className={location.pathname === '/notifications' ? 'active' : ''}>
                        📜 Журнал уведомлений
                    </Link>
                    <Link to="/config" className={location.pathname === '/config' ? 'active' : ''}>
                        ⚙️ Конфигурация
                    </Link>
                </nav>
                <button className="logout-btn" onClick={onLogout}>
                    🚪 Выход
                </button>
            </div>
            <div className="main-content">
                {children}
            </div>
        </div>
    )
}

export default Layout
