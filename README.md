# 📧 Notification Service

Централизованный сервис управления уведомлениями с поддержкой множественных каналов доставки.

## 🚀 Быстрый старт

### Требования
- Docker Desktop

### Запуск

```bash
# Запуск всех сервисов
start.bat

# Остановка
stop.bat

# Полная пересборка (сброс данных)
rebuild.bat

# Просмотр логов
logs.bat
```

### URL-адреса

| Сервис | URL |
|--------|-----|
| Frontend (Админ-панель) | http://localhost:3000 |
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Health Check | http://localhost:8080/api/v1/health |

### Учётные данные

```
Логин: admin
Пароль: admin123
```

## 📋 Возможности

- ✉️ **Email** — отправка через SMTP
- 📱 **SMS** — интеграция с SMS-провайдерами  
- 💬 **Telegram** — бот-уведомления
- 📲 **WhatsApp** — бизнес-сообщения

### Функционал админ-панели

- 📊 Дашборд со статистикой
- 📜 Журнал уведомлений с фильтрацией
- ⚙️ Настройка каналов доставки
- 🔐 JWT-аутентификация

## 🛠 Структура проекта

```
notification/
├── src/main/java/com/ns/    # Java Backend (Spring Boot)
│   ├── config/              # Конфигурация
│   ├── controller/          # REST контроллеры
│   ├── dto/                 # Data Transfer Objects
│   ├── entity/              # Сущности БД
│   ├── repository/          # Репозитории
│   ├── security/            # JWT безопасность
│   └── service/             # Бизнес-логика
├── frontend/src/            # React Frontend (Vite)
│   ├── components/          # React компоненты
│   └── api.js               # API клиент
├── docker-compose.yml       # Docker конфигурация
├── Dockerfile               # Backend Dockerfile
├── start.bat                # Запуск
├── stop.bat                 # Остановка
├── rebuild.bat              # Пересборка
└── logs.bat                 # Логи
```

## 📡 API Endpoints

### Аутентификация

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Ответ:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "admin",
  "email": "admin@notification-service.com"
}
```

### Отправка уведомления

```http
POST /api/v1/send
Authorization: Bearer <token>
Content-Type: application/json

{
  "channelType": "EMAIL",
  "recipient": "user@example.com",
  "subject": "Тема письма",
  "messageBody": "Текст сообщения"
}
```

### Получение статуса

```http
GET /api/v1/status/{id}
Authorization: Bearer <token>
```

### Получение всех уведомлений

```http
GET /api/v1/notifications
Authorization: Bearer <token>
```

## 🐳 Docker команды

```bash
# Просмотр контейнеров
docker-compose ps

# Логи конкретного сервиса
docker-compose logs -f notification-service

# Перезапуск
docker-compose restart

# Очистка всего
docker-compose down -v
```

## ⚙️ Конфигурация

Переменные окружения в `.env`:

```env
# Email (для реальной отправки)
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

# Telegram
TELEGRAM_BOT_TOKEN=your-bot-token
```

## 📝 Лицензия

MIT License
