# 🔔 Real-Time Notification System

An **event-driven, production-grade real-time notification system** built using  
**Java, Spring Boot, Apache Kafka, PostgreSQL, Redis, and WebSockets**.

This project focuses on **system design correctness, reliability, and scalability**, intentionally prioritizing backend depth and architectural clarity over UI polish.

---

## Overview

This system enables users to receive notifications in **real time** across **multiple concurrent devices or browser tabs**.

Key characteristics:
- Event-driven delivery using Kafka
- Durable persistence using PostgreSQL
- Low-latency push via WebSockets
- Stateless APIs secured with JWT
- Fully containerized and deployable with a single command

---

## Why This Project

Many demo notification systems are:
- In-memory
- Synchronous
- Non-durable
- Difficult to reason about at scale

This project demonstrates a **realistic production-style architecture** that clearly separates concerns:
- APIs publish events
- Kafka handles durability and decoupling
- Consumers deliver notifications asynchronously
- WebSockets provide real-time fan-out

---

## System Behavior

- Notifications are persisted in PostgreSQL
- Each notification is published as a Kafka event
- Consumers process events asynchronously
- Active WebSocket connections receive notifications instantly
- A single user may have multiple active connections
- Delivery semantics are **at-least-once**

No UI is required to demonstrate correctness; the system is fully testable via the terminal.

---

## High-Level Architecture

```
Client (Browser / Terminal)
        |
        | REST (JWT)
        v
Spring Boot API
        |
        | publish event
        v
Kafka (notification-events)
        |
        | consume
        v
Notification Delivery Service
        |
        | fan-out
        v
WebSocket Connections (per user, multi-device)
```

---

## Technology Stack

| Layer       | Technology       | Rationale                             |
| ----------- | ---------------- | ------------------------------------- |
| Language    | Java 21          | Stable, performant, industry standard |
| Framework   | Spring Boot      | Strong ecosystem, rapid development   |
| Messaging   | Apache Kafka     | Durable, decoupled event processing   |
| Database    | PostgreSQL       | ACID guarantees, JSON support         |
| State Store | Redis            | Fast, shared connection state         |
| Real-time   | WebSockets       | Low-latency push delivery             |
| Auth        | JWT              | Stateless, scalable security          |
| API         | REST (JSON)      | Simple, explicit contracts            |
| Deployment  | Docker + Compose | Reproducible, VM-friendly             |
---

## Authentication Model

- Stateless JWT-based authentication
- JWT required for:
  - All REST APIs
  - WebSocket handshake
- WebSocket authentication is performed during the handshake
- Each WebSocket session is explicitly associated with a user ID
- No session state is stored in memory

---

## Redis Usage

Redis is used as a **connection registry**, not as a cache.

### Purpose
- Tracks active WebSocket sessions per user
- Enables multi-device delivery
- Keeps Kafka consumers stateless

### Redis is NOT used for
- Notification persistence
- Message queuing
- Long-term storage

All notifications are stored in PostgreSQL.

---

## Delivery Guarantees

- At-least-once delivery
- Kafka offsets are committed after delivery attempt
- Duplicate notifications are possible and handled via idempotent IDs
- Ordering is preserved per user

---

## Design Choices

- Modular monolith (no microservices)
- Single Kafka broker (demo scope)
- No DLQ or retry topic (extensible)
- No frontend UI (shell-based demo)
- No Kubernetes (Docker Compose only)

All decisions are intentional and documented.

---

## Running the System

### Prerequisites

Install:
- Docker
- Docker Compose
- Node.js (for `wscat`)

Install WebSocket client:

```bash
npm install -g wscat
```

---

### Start the System (Terminal 1)

```bash
docker compose up -d --build
```

This starts:
- Spring Boot application
- Kafka + Zookeeper
- PostgreSQL
- Redis

---

### Generate JWT Token (Terminal 1)

```bash
curl -X POST "http://localhost:8080/auth/token?userId=1"
```

Export the token:

```bash
export TOKEN=eyJhbGciOi...
```

---

### Open WebSocket Connections (Terminal 2)

```bash
wscat -c ws://localhost:8080/ws/notifications \
  -H "Authorization: Bearer $TOKEN"
```

### (Optional) Open another terminal to simulate multi-device delivery (Terminal 3)

```bash
wscat -c ws://localhost:8080/ws/notifications \
  -H "Authorization: Bearer $TOKEN"
```


---

### Start Demo Notification Job (Terminal 1)

```bash
curl -X POST http://localhost:8080/api/demo/start \
  -H "Authorization: Bearer $TOKEN"
```

Notifications will be delivered every ~10 seconds.

---

### Stop Demo Job (Terminal 1)

```bash
curl -X POST http://localhost:8080/api/demo/stop \
  -H "Authorization: Bearer $TOKEN"
```

---

### Check Demo Status (Terminal 1)

```bash
curl http://localhost:8080/api/demo/status \
  -H "Authorization: Bearer $TOKEN"
```

---

## REST API Reference

### Notification APIs

| Method | Endpoint                          | Description        |
| ------ | --------------------------------- | ------------------ |
| GET    | `/api/notifications`              | List notifications |
| GET    | `/api/notifications/unread-count` | Unread count       |
| POST   | `/api/notifications/{id}/read`    | Mark as read       |

### Demo APIs

| Method | Endpoint           | Description        |
| ------ | ------------------ | ------------------ |
| POST   | `/api/demo/start`  | Start demo job     |
| GET    | `/api/demo/status` | Job running status |
| POST   | `/api/demo/stop`   | Stop demo job      |

---

## Deployment

The system can be deployed on:
- AWS EC2
- Oracle Cloud Free Tier
- Any Docker-capable VM

Only port **8080** is exposed publicly.  
Kafka, Redis, and PostgreSQL remain internal.

---

## Author

Shivam Singh  
Software Engineer — Backend / Distributed Systems
