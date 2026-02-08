# 🔔 Real-Time Notification System  
### Event-Driven • Production-Grade 

“I built a real-time notification system using Kafka for event-driven delivery and WebSockets for low-latency fan-out. Notifications are persisted, delivered at-least-once, support multiple concurrent client connections per user, and the entire system is containerized and deployable with a single command.

- System design correctness
- Event-driven architecture
- Delivery guarantees
- Trade-off awareness
- Real-world deployment practices

UI polish is intentionally deprioritized in favor of **backend depth and explainability**.

---

## 📌 Why This Project Exists

Most demo notification systems found online are:
- In-memory
- Synchronous
- Non-durable
- Hard to reason about at scale
- Impossible to explain convincingly in interviews

This project demonstrates how **real notification systems** are built in production environments using:

- **Kafka** for durable event delivery
- **WebSockets** for low-latency push
- **PostgreSQL** for persistence
- **Redis** for connection state
- **JWT** for stateless security
- **Docker** for reproducible deployment

---

## 🧠 What the System Does

- Users receive notifications in **real time**
- Notifications are:
  - Persisted in PostgreSQL
  - Published as Kafka events
  - Consumed asynchronously
  - Delivered over WebSockets
- A user can be connected from **multiple devices or browser tabs**
- Delivery is **at-least-once**
- Entire system runs with **one Docker Compose command**
- Demoable entirely via **terminal (no UI required)**

---


---

## 🛠 Technology Stack (with Rationale)

| Layer | Technology | Why |
|-----|------------|-----|
| Language | Java 17 | Mature, performant, industry-standard |
| Framework | Spring Boot | Rapid development, strong ecosystem |
| Messaging | Apache Kafka | Durable, scalable, decoupled event delivery |
| Database | PostgreSQL | ACID guarantees, JSON support |
| Cache / State | Redis | Fast, shared, ephemeral connection state |
| Real-time | WebSockets | True push, low latency |
| Auth | JWT | Stateless, scalable authentication |
| API | REST (JSON) | Simple, explicit contracts |
| Deployment | Docker + Compose | Reproducible, VM-friendly |

--


---

## 🔐 Authentication Model

- Stateless **JWT authentication**
- JWT is required for:
  - All REST APIs
  - WebSocket handshake
- WebSocket authentication is performed **during handshake**
- Each WebSocket session is explicitly associated with a user ID
- No session state is stored in memory

---

## 🧠 Redis Usage (Why It Exists)

Redis is used as a **connection registry**, not as a cache.

### What Redis Stores
- Mapping of `userId → active WebSocket sessions`
- Enables delivery to:
  - Multiple devices
  - Multiple browser tabs

### Why Redis Is Needed
- WebSockets are **stateful**
- Kafka consumers are **stateless**
- Redis provides a fast, shared state store between them

### What Redis Is NOT Used For
- ❌ Not used for notification storage
- ❌ Not used for message queuing
- ❌ Not used for persistence

All notifications are persisted in **PostgreSQL**.

---

## 📦 Delivery Guarantees

- **At-least-once delivery**
- Kafka offsets are committed **after delivery attempt**
- Duplicate notifications are possible and handled via:
  - Idempotent notification IDs
- Ordering is guaranteed **per user** (single-partition strategy)

---

## 🚧 Intentional Design Choices

- Modular monolith (not microservices)
- Single Kafka broker (demo scope)
- No DLQ / retry topic (can be added)
- No frontend UI (shell-based demo instead)
- No Kubernetes (Docker Compose only)

All choices are **intentional and explainable**.

---

## 🧪 Live Demo (Shell-Based)

The system is intentionally demoed via **terminal commands** to keep focus on backend correctness.

---

## 🔧 Prerequisites

Install locally:

- Docker
- Docker Compose
- Node.js (for `wscat`)

Install WebSocket client:
```bash
npm install -g wscat


▶️ How to Run the System

Terminal 1 — Start the System
docker compose up -d --build


🔑 Generate JWT Token

curl -X POST "http://localhost:8080/auth/token?userId=1"

Terminal 2
curl -X POST "http://localhost:8080/auth/token?userId=1"


Export the token:
TOKEN=eyJhbGciOi...

🔌 Open WebSocket Connection
Terminal 2
wscat -c ws://localhost:8080/ws/notifications \
  -H "Authorization: Bearer $TOKEN"

Terminal 3
wscat -c ws://localhost:8080/ws/notifications \
  -H "Authorization: Bearer $TOKEN"

The connection should:

Stay open
Not disconnect
Wait for messages


🚀 Start Demo Notification Job
Terminal 4
curl -X POST http://localhost:8080/api/demo/start \
  -H "Authorization: Bearer $TOKEN"

You will receive notifications every ~10 seconds via WebSocket.

🛑 Stop Demo Job
Terminal 4
curl -X POST http://localhost:8080/api/demo/stop \
  -H "Authorization: Bearer $TOKEN"

📊 Check Demo Status
Terminal 4
curl http://localhost:8080/api/demo/status \
  -H "Authorization: Bearer $TOKEN"

📡 REST API Reference

Notification APIs

| Method | Endpoint                          | Description        |
| ------ | --------------------------------- | ------------------ |
| GET    | `/api/notifications`              | List notifications |
| GET    | `/api/notifications/unread-count` | Unread count       |
| POST   | `/api/notifications/{id}/read`    | Mark as read       |


Demo Control APIs

| Method | Endpoint           | Description        |
| ------ | ------------------ | ------------------ |
| POST   | `/api/demo/start`  | Start demo job     |
| GET    | `/api/demo/status` | Job running status |
| POST   | `/api/demo/stop`   | Stop demo job      |

🚀 Deployment

The system can be deployed on:

AWS EC2
Oracle Cloud Free Tier
Any Docker-capable VM

Only port 8080 is exposed publicly.
Kafka, Redis, and PostgreSQL remain private inside the Docker network.

