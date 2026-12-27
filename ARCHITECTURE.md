# 🏏 Krikbuzz Live – System Architecture

## 1. Overview

Krikbuzz Live is a full-stack, real-time cricket match centre designed to deliver live match updates, ball-by-ball scoring, fan predictions, leaderboards, match chat, and data-grounded AI-style match assistance.

The application follows a client-server architecture with a React frontend, Spring Boot REST API, WebSocket-based real-time communication, and a cloud-hosted relational database.

### Architecture Goals

- Provide real-time cricket score updates.
- Maintain accurate and persistent ball-by-ball records.
- Support reliable reconnection and missed-event replay.
- Enforce secure authentication and role-based authorization.
- Enable interactive fan predictions and leaderboards.
- Provide match-related chat and grounded match insights.
- Support independent frontend, backend, and database deployment.

---

## 2. High-Level System Architecture

```mermaid
flowchart TB
    FAN[Fan User]
    ADMIN[Admin User]

    subgraph FRONTEND["Frontend - React + Vite"]
        UI[User Interface]
        AUTH[Authentication]
        SCORE[Live Scoreboard]
        PRED[Predictions and Leaderboard]
        CHAT[Chat and Ask Match]
        DASH[Admin Dashboard]
    end

    subgraph BACKEND["Backend - Spring Boot"]
        API[REST API Controllers]
        SEC[Spring Security and JWT]
        MATCH[Match Service]
        BALL[Ball Delivery Service]
        PRED_SVC[Prediction Service]
        CHAT_SVC[Chat Service]
        AI[AI Match Service]
        WS[WebSocket Handler]
        LIVE[Live Feed Service]
    end

    DB[(TiDB Cloud - MySQL)]
    
    FAN --> UI
    ADMIN --> UI

    UI --> AUTH
    UI --> SCORE
    UI --> PRED
    UI --> CHAT
    UI --> DASH

    AUTH --> API
    SCORE --> API
    PRED --> API
    CHAT --> API
    DASH --> API

    API --> SEC
    SEC --> MATCH
    SEC --> BALL
    SEC --> PRED_SVC
    SEC --> CHAT_SVC
    SEC --> AI

    BALL --> LIVE
    LIVE --> WS
    MATCH --> DB
    BALL --> DB
    PRED_SVC --> DB
    CHAT_SVC --> DB
    AI --> DB

    WS --> SCORE
```

---

## 3. Technology Stack

| Layer | Technology | Responsibility |
|---|---|---|
| Frontend | React.js | User interface |
| Build Tool | Vite | Frontend development and build |
| Backend | Java 17 | Application logic |
| Framework | Spring Boot | REST APIs and backend services |
| Security | Spring Security | Authentication and authorization |
| Token Management | JWT | Stateless authentication |
| Password Hashing | BCrypt | Secure password storage |
| Database | TiDB Cloud | Persistent relational data |
| ORM | Spring Data JPA / Hibernate | Database operations |
| Real-Time | WebSocket | Live ball delivery |
| Build | Maven | Backend dependency management |
| Hosting | Vercel | Frontend deployment |
| Hosting | Render | Backend deployment |
| Version Control | Git and GitHub | Source control |

---

## 4. Frontend Architecture

The frontend is developed using React and Vite.

It communicates with the backend through REST APIs and WebSocket connections.

### Main frontend modules

| Module | Responsibility |
|---|---|
| Authentication | Signup and login |
| Match Centre | Match listing and selection |
| Live Scoreboard | Runs, wickets, overs and run rate |
| Ball Updates | Live delivery updates |
| Predictions | Submit over predictions |
| Leaderboard | Display prediction rankings |
| Chat | Match-based fan communication |
| Ask Match | Ask questions about match data |
| Admin Dashboard | Administrative match operations |

### Frontend communication

Two communication mechanisms are used:

**REST API**

Used for:
- User authentication.
- Fetching matches.
- Retrieving historical ball data.
- Submitting predictions.
- Fetching leaderboards.
- Chat operations.
- Asking match-related questions.

**WebSocket**

Used for:
- Receiving live ball events.
- Updating the scoreboard.
- Reconnecting to an ongoing match.
- Receiving missed ball events.

### Frontend data flow

```mermaid
flowchart TD
    A[React Application]
    B[User Action]
    C[REST API Request]
    D[Backend Response]
    E[Update React State]
    F[WebSocket Connection]
    G[Receive Ball Event]
    H[Update Live Scoreboard]

    A --> B
    B --> C
    C --> D
    D --> E
    A --> F
    F --> G
    G --> H
```

---

## 5. Backend Architecture

The backend follows a layered architecture.

### Backend layers

**1. Controller Layer**

Receives HTTP requests and exposes REST endpoints.

Responsibilities:
- Authentication requests.
- Match operations.
- Prediction requests.
- Chat requests.
- Leaderboard requests.
- Match simulation.

**2. Security Layer**

Handles:
- JWT validation.
- User authentication.
- Role-based access control.
- Admin-only endpoint protection.

**3. Service Layer**

Contains the core application logic.

| Service | Responsibility |
|---|---|
| MatchService | Match information and scoreboard calculation |
| BallDeliveryService | Ball generation, storage and delivery |
| PredictionService | Prediction validation and scoring |
| ChatService | Message handling, moderation and rate limiting |
| AiMatchService | Match commentary and grounded question answering |
| LiveFeedService | WebSocket event broadcasting and replay |

**4. Repository Layer**

Uses Spring Data JPA to interact with the database.

Responsibilities:
- User records.
- Match records.
- Ball records.
- Prediction records.
- Chat messages.

**5. Entity Layer**

Defines the database models and their relationships.

---

## 6. Database Architecture

The application uses TiDB Cloud, which is MySQL-compatible.

### Main database entities

| Entity | Purpose |
|---|---|
| users | User accounts and roles |
| matches | Cricket match information |
| balls | Ball-by-ball match records |
| predictions | Fan predictions and scoring |
| chat_messages | Match chat messages |
| order_items | Not applicable to this project |

### Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ PREDICTIONS : submits
    MATCHES ||--o{ BALLS : contains
    MATCHES ||--o{ PREDICTIONS : receives
    MATCHES ||--o{ CHAT_MESSAGES : contains
    USERS ||--o{ CHAT_MESSAGES : sends

    USERS {
        bigint id PK
        string email UK
        string password
        string name
        string role
    }

    MATCHES {
        bigint id PK
        string teamA
        string teamB
        string status
        int totalOvers
    }

    BALLS {
        bigint id PK
        bigint match_id FK
        int seq
        int innings
        int over_number
        int ball_number
        int runs
        int extra_runs
        boolean wicket
    }

    PREDICTIONS {
        bigint id PK
        bigint match_id FK
        bigint user_id FK
        int innings
        int over_number
        string bucket
        int points
    }

    CHAT_MESSAGES {
        bigint id PK
        bigint match_id FK
        bigint user_id FK
        string message
    }
```

### Important database constraints

- User email must be unique.
- Ball sequence must be unique within a match.
- A user can submit only one prediction per match, innings and over.
- Foreign keys associate predictions and chat messages with users and matches.

---

## 7. Live Cricket Scoring Architecture

The live scoring system stores every delivery as a separate database record.

### Ball delivery flow

```mermaid
sequenceDiagram
    participant A as Admin
    participant API as Spring Boot API
    participant BS as Ball Delivery Service
    participant DB as TiDB Database
    participant LF as Live Feed Service
    participant WS as WebSocket
    participant F as Fan Frontend

    A->>API: Simulate Match
    API->>BS: Generate Ball
    BS->>DB: Save Ball with Sequence
    DB-->>BS: Persisted Ball
    BS->>LF: Publish Ball Event
    LF->>WS: Broadcast Event
    WS-->>F: Live Ball Update
    F->>F: Update Scoreboard
```

### Scoreboard calculation

The scoreboard is calculated from stored ball records.

Important metrics:

- Total runs.
- Wickets.
- Legal balls.
- Overs.
- Run rate.
- Delivery count.

The legal-ball calculation is important because wides and no-balls do not count as legal deliveries.

Overs are represented using:

```text
Overs = Legal Balls / 6
```

The remaining legal balls represent the decimal portion of the displayed over.

Run rate:

```text
Run Rate = (Total Runs × 6) / Legal Balls
```

---

## 8. WebSocket Architecture and Reconnection

The application uses WebSockets to deliver live ball events to connected clients.

### Event structure

```json
{
  "type": "ball",
  "seq": 25
}
```

The sequence number helps maintain event ordering and identify missed deliveries.

### Reconnection mechanism

Each client maintains its latest processed sequence number.

When reconnecting, it sends:

```text
/ws?matchId=1&since=24
```

The backend retrieves stored deliveries with sequence numbers greater than 24 and replays them in order.

### Reconnection flow

```mermaid
flowchart TD
    A[Client Disconnects]
    B[Client Reconnects]
    C[Send Last Processed Sequence]
    D[Backend Queries Database]
    E[Retrieve Missing Balls]
    F[Replay in Sequence Order]
    G[Resume Live Updates]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
    F --> G
```

This design reduces the chance of losing match updates during temporary network interruptions.

---

## 9. Prediction System Architecture

Fans can predict the number of runs scored during an upcoming over.

### Prediction buckets

| Bucket | Runs |
|---|---|
| 0–5 | Low scoring |
| 6–10 | Medium scoring |
| 11+ | High scoring |

### Prediction rules

1. A fan submits a prediction before the target over begins.
2. Predictions are locked when the target over starts.
3. Only one prediction is permitted per user per over.
4. The system evaluates predictions after the over completes.

### Scoring system

| Prediction Result | Points |
|---|---:|
| Exact bucket | 10 |
| Adjacent bucket | 3 |
| Incorrect bucket | 0 |

The leaderboard uses the accumulated prediction points to rank fans.

---

## 10. Chat and Match Assistant Architecture

### Match Chat

The chat service provides match-based communication.

Implemented controls:
- User authentication.
- Message moderation.
- Rate limiting.
- Match-specific message retrieval.

The current rate limit is five messages per user within ten seconds.

### Ask Match

The match assistant uses available match and ball data to answer cricket-related questions.

Examples:
- What is the current score?
- How many wickets have fallen?
- What is the current run rate?
- How many runs were scored in an innings?

The current implementation uses rule-based processing and stored match information rather than an external LLM.

This helps keep answers grounded in available match data.

---

## 11. Authentication and Security Architecture

The application uses JWT-based authentication.

### Authentication flow

```mermaid
sequenceDiagram
    participant U as User
    participant F as React Frontend
    participant A as Auth Controller
    participant S as Security Service
    participant DB as Database

    U->>F: Enter Credentials
    F->>A: Signup or Login
    A->>DB: Validate or Create User
    DB-->>A: User Record
    A->>S: Authenticate User
    S-->>A: Generate JWT
    A-->>F: JWT and User Details
    F->>F: Store Authentication State
```

### Security features

- Passwords are hashed using BCrypt.
- JWT tokens are used for authenticated API requests.
- Spring Security protects private endpoints.
- Admin operations require the ADMIN role.
- Database credentials are supplied through environment variables.

---

## 12. Deployment Architecture

The application is deployed using separate cloud services.

```mermaid
flowchart TB
    USER[Browser / User]
    VERCEL[Vercel - React Frontend]
    RENDER[Render - Spring Boot Backend]
    TIDB[TiDB Cloud - MySQL Database]

    USER -->|HTTPS| VERCEL
    VERCEL -->|REST API - HTTPS| RENDER
    VERCEL <-->|Secure WebSocket - WSS| RENDER
    RENDER -->|MySQL over TLS| TIDB
```

### Deployment services

| Component | Hosting |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| Database | TiDB Cloud |
| Source Code | GitHub |

### Production URLs

Frontend:

https://krikbuzz-live-deploy-black.vercel.app/

Backend:

https://krikbuzz-live-backend-z9uy.onrender.com

Health endpoint:

https://krikbuzz-live-backend-z9uy.onrender.com/api/