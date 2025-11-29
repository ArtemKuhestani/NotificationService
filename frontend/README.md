# Notification Service - Frontend Admin Panel

React-based admin panel for Notification Service.

## Features

- 🔐 User authentication with JWT
- 📊 Dashboard with statistics
- 📜 Notification journal with filtering
- ⚙️ Channel configuration management
- 📱 Responsive design

## Quick Start

### Prerequisites

- Node.js 18+ and npm

### Installation

```bash
cd frontend
npm install
```

### Development

```bash
npm run dev
```

Application will run on http://localhost:3000

### Production Build

```bash
npm run build
```

Build output will be in `dist/` folder.

## Default Credentials

- Username: `admin`
- Password: `admin123`

## Stack

- React 18
- Vite
- React Router
- Axios
- Modern CSS

## API Integration

The frontend proxies API requests to the backend at `http://localhost:8080`.

Configure in `vite.config.js` if needed.
