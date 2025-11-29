import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { useState } from 'react';
import Login from './components/Login';
import Register from './components/Register';
import Layout from './components/Layout';
import Dashboard from './components/Dashboard';
import NotificationJournal from './components/NotificationJournal';
import Configuration from './components/Configuration';

function App() {
    const [token, setToken] = useState(localStorage.getItem('token'));
    const [showRegister, setShowRegister] = useState(false);

    const handleLogin = (newToken) => {
        localStorage.setItem('token', newToken);
        setToken(newToken);
        setShowRegister(false);
    };

    const handleRegister = (newToken, switchToLogin) => {
        if (switchToLogin) {
            setShowRegister(false);
        } else if (newToken) {
            localStorage.setItem('token', newToken);
            setToken(newToken);
            setShowRegister(false);
        }
    };

    const handleLogout = () => {
        localStorage.removeItem('token');
        setToken(null);
    };

    if (!token) {
        return showRegister ? (
            <Register onRegisterSuccess={handleRegister} />
        ) : (
            <Login onLogin={handleLogin} onShowRegister={() => setShowRegister(true)} />
        );
    }

    return (
        <BrowserRouter>
            <Layout onLogout={handleLogout}>
                <Routes>
                    <Route path="/" element={<Dashboard />} />
                    <Route path="/notifications" element={<NotificationJournal />} />
                    <Route path="/config" element={<Configuration />} />
                    <Route path="*" element={<Navigate to="/" />} />
                </Routes>
            </Layout>
        </BrowserRouter>
    );
}

export default App;
