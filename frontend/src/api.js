import axios from 'axios';

// Создаём экземпляр axios с базовой конфигурацией
const api = axios.create({
    baseURL: '/api/v1',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json',
    },
});

// Интерцептор запросов — добавляет токен авторизации
api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => {
        console.error('Request error:', error);
        return Promise.reject(error);
    }
);

// Интерцептор ответов — обрабатывает ошибки
api.interceptors.response.use(
    (response) => response,
    (error) => {
        const { response } = error;
        
        if (response) {
            switch (response.status) {
                case 401:
                    // Неавторизован — очищаем токен и перенаправляем на логин
                    localStorage.removeItem('token');
                    // Не перезагружаем если уже на странице логина
                    if (!window.location.pathname.includes('/login')) {
                        window.location.reload();
                    }
                    break;
                case 403:
                    console.error('Доступ запрещён');
                    break;
                case 404:
                    console.error('Ресурс не найден');
                    break;
                case 500:
                    console.error('Ошибка сервера');
                    break;
                default:
                    console.error('Ошибка:', response.data?.message || response.statusText);
            }
        } else if (error.request) {
            // Запрос был сделан, но ответа нет
            console.error('Сервер не отвечает. Проверьте подключение.');
        } else {
            // Ошибка при настройке запроса
            console.error('Ошибка запроса:', error.message);
        }
        
        return Promise.reject(error);
    }
);

// API методы
export const authAPI = {
    login: (username, password) => 
        api.post('/auth/login', { username, password }),
    
    register: (data) => 
        api.post('/auth/register', data),
    
    healthCheck: () => 
        api.get('/auth/health'),
};

export const notificationsAPI = {
    getAll: () => 
        api.get('/notifications'),
    
    getByStatus: (status) => 
        api.get(`/notifications/status/${status}`),
    
    getStatus: (id) => 
        api.get(`/status/${id}`),
    
    send: (data) => 
        api.post('/send', data),
    
    retry: (id) => 
        api.post(`/retry/${id}`),
};

export const healthAPI = {
    check: () => 
        api.get('/health'),
};

export default api;
