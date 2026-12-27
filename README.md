# 🏏 Krikbuzz Live – Real-Time Cricket Match Centre

Krikbuzz Live is a full-stack cricket match centre that provides real-time match updates, live scoreboards, ball-by-ball commentary, fan predictions, leaderboards, and AI-powered match insights.

The application uses a React frontend and Spring Boot backend, with a cloud-hosted TiDB database. It supports separate Fan and Admin roles.

## 🚀 Live Demo

- **Frontend:** https://krikbuzz-live-deploy-black.vercel.app/
- **Backend:** https://krikbuzz-live-backend-z9uy.onrender.com
- **Health Check:** https://krikbuzz-live-backend-z9uy.onrender.com/api/health

## ✨ Features

### 👤 Authentication & Authorization
- User registration and login.
- JWT-based authentication.
- Password encryption using BCrypt.
- Role-based access control (Fan and Admin).
- Protected admin operations.

### 🏏 Live Cricket Scoreboard
- Live match scores and status.
- Ball-by-ball updates.
- Runs, wickets, overs, and run rate.
- Match innings information.
- Real-time updates using WebSockets.

### 🔄 Real-Time Updates
- WebSocket-based live ball delivery.
- Sequence-based ball tracking.
- Reconnection support.
- Replay of missed deliveries using sequence numbers.

### 🎯 Fan Predictions
- Predict runs scored in an over.
- Prediction buckets: 0–5, 6–10, and 11+.
- Predictions lock when the target over starts.
- Automatic prediction scoring.
- Leaderboard with fan rankings and points.

### 💬 Fan Chat
- Match-based chat.
- Message moderation.
- Rate limiting to control excessive messages.

### 🤖 AI Match Assistant
- Match commentary.
- Ask Match functionality.
- Answers based on available match and ball data.
- Unsupported questions are handled without inventing match statistics.

### 🛠️ Admin Dashboard
- Admin-only match simulation.
- Match management and monitoring.
- Controlled access to administrative operations.

## 🧰 Technology Stack

| Component | Technology |
|---|---|
| Frontend | React.js |
| Build Tool | Vite |
| Backend | Java 17, Spring Boot |
| Database | TiDB Cloud (MySQL compatible) |
| ORM | Spring Data JPA / Hibernate |
| Authentication | Spring Security, JWT |
| Password Security | BCrypt |
| Real-Time Communication | WebSocket |
| Build Tool | Maven |
| Frontend Hosting | Vercel |
| Backend Hosting | Render |
| Version Control | Git & GitHub |

## 🏗️ Project Architecture

```text
Krikbuzz Live
│
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   └── ...
│   ├── package.json
│   └── vite.config.js
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── backend/
│   │       └── resources/
│   │           └── application.properties
│   ├── pom.xml
│   └── Dockerfile
│
└── README.md
```

## ⚙️ Local Installation & Setup

### Prerequisites

Make sure you have installed:

- Java 17 or later
- Node.js and npm
- Maven
- MySQL or TiDB Cloud database
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/KshitijKhande/krikbuzz-live.git

cd krikbuzz-live
```

### 2. Backend Setup

Navigate to the backend directory:

```bash
cd backend
```

Configure the following environment variables:

```properties
DB_HOST=localhost
DB_PORT=3306
DB_NAME=krikbuzz_live
DB_USERNAME=root
DB_PASSWORD=your_database_password
DB_SSL_MODE=DISABLED
```

For a cloud database, use the database host, port, username, password, and SSL mode provided by your database provider.

Start the backend:

```bash
mvn spring-boot:run
```

Backend runs on:

```text
http://localhost:8080
```

### 3. Frontend Setup

Open another terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

Frontend runs on:

```text
http://localhost:5173
```

## 🔌 API Endpoints

Base URL:

```text
/api
```

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/signup` | Register a user |
| POST | `/auth/login` | Authenticate a user |
| GET | `/auth/me` | Get authenticated user details |

### Matches

| Method | Endpoint | Description |
|---|---|---|
| GET | `/matches` | Get all matches |
| GET | `/matches/{id}/balls?since={seq}` | Get ball updates |
| POST | `/matches/{id}/simulate` | Simulate match (Admin only) |

### Predictions & Leaderboard

| Method | Endpoint | Description |
|---|---|---|
| POST | `/matches/{id}/predictions` | Submit a prediction |
| GET | `/matches/{id}/leaderboard` | Get leaderboard |

### Chat & AI Assistant

| Method | Endpoint | Description |
|---|---|---|
| POST | `/matches/{id}/chat` | Send a chat message |
| GET | `/matches/{id}/chat` | Get chat messages |
| POST | `/matches/{id}/ask` | Ask a match-related question |
| GET | `/matches/{id}/commentary` | Get match commentary |

### Health Check

```http
GET /api/health
```

Example response:

```json
{
  "status": "ok"
}
```

### WebSocket

```text
ws://localhost:8080/ws?matchId=1&since=0
```

Production:

```text
wss://krikbuzz-live-backend-z9uy.onrender.com/ws?matchId=1&since=0
```

The `since` parameter allows clients to receive missed ball events after reconnecting.

## 🔐 Security

- JWT authentication for protected API endpoints.
- BCrypt password hashing.
- Role-based authorization for administrative operations.
- Chat message moderation and rate limiting.
- Database credentials managed through deployment environment variables.

Never commit database passwords, JWT secrets, or other private credentials to GitHub.

## ☁️ Deployment

| Service | Platform |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| Database | TiDB Cloud |
| Repository | GitHub |

The frontend communicates with the deployed backend through HTTPS APIs and secure WebSocket connections.

## 🔮 Future Improvements

- Redis Pub/Sub for scalable real-time broadcasting.
- Distributed rate limiting.
- Integration with a real LLM for advanced cricket analysis.
- Persistent ball-by-ball commentary.
- Push notifications for wickets and important match events.
- Progressive Web App (PWA) support.
- Voice-based Ask Match functionality.
- Improved scalability for large numbers of concurrent users.

## 👨‍💻 Author

**Kshitij Khande**

Computer Engineering Graduate | Full-Stack Developer

GitHub: https://github.com/KshitijKhande

---

⭐ If you find this project interesting, consider giving the repository a star!