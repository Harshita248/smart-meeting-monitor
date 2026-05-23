# Smart Meeting Fatigue & Productivity Monitor

Production-grade SaaS platform that tracks meeting fatigue and productivity in real time.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | Angular 18, NgModule architecture, STOMP/SockJS |
| Backend | Spring Boot 3.3, Java 21, Spring WebSocket |
| Database | PostgreSQL 16 (H2 for local dev) |
| Cache | Redis 7 |
| Messaging | Apache Kafka 3.6 |
| API Docs | SpringDoc OpenAPI / Swagger UI |

---

## Project Structure

```
smart-meeting-monitor/
├── docker-compose.yml          # PostgreSQL · Redis · Kafka
├── frontend/                   # Angular 18 app
│   ├── proxy.conf.json         # Dev proxy → :8080
│   └── src/
│       ├── environments/       # environment.ts / environment.prod.ts
│       └── app/
│           ├── core/           # Singleton services, guards, interceptors
│           │   ├── guards/
│           │   ├── interceptors/
│           │   ├── models/
│           │   └── services/
│           ├── shared/         # Reusable presentational components
│           │   └── components/loading-spinner/
│           └── modules/
│               └── dashboard/  # Lazy-loaded feature module
└── backend/                    # Spring Boot 3 app
    └── src/main/java/com/smartmeeting/
        ├── config/             # CORS · Security · WebSocket
        ├── controller/         # REST endpoints + GlobalExceptionHandler
        ├── domain/dto/         # ApiResponse<T> · HealthResponse
        ├── domain/exception/
        ├── service/
        └── websocket/          # STOMP message handlers
```

---

## Quick Start — Phase 1 (No Docker needed)

### 1. Start the Backend

```powershell
cd backend
mvn spring-boot:run
# Runs on http://localhost:8080
# Profile: dev  (H2 in-memory, Kafka/Redis disabled)
```

**Verify:**
```powershell
curl http://localhost:8080/api/health
# → { "success": true, "data": { "status": "UP", ... } }
```

Swagger UI: http://localhost:8080/swagger-ui.html  
H2 Console: http://localhost:8080/h2-console  (JDBC URL: `jdbc:h2:mem:smartmeeting`)

---

### 2. Start the Frontend

```powershell
cd frontend
npm install       # first time only
npm start         # ng serve with API proxy
# → http://localhost:4200
```

The proxy forwards `/api/**` and `/ws/**` to `:8080`, so no CORS issues in dev.

---

## Run Infrastructure (Phase 2+)

```powershell
# From project root
docker compose up -d postgres redis kafka
```

Then restart the backend **without** dev profile:

```powershell
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Set environment variables for production secrets:

```powershell
$env:DB_URL      = "jdbc:postgresql://localhost:5432/smartmeeting"
$env:DB_USERNAME = "smartmeeting"
$env:DB_PASSWORD = "smartmeeting_dev"
$env:REDIS_HOST  = "localhost"
$env:JWT_SECRET  = "your-256-bit-secret-here"
```

---

## Run Tests

```powershell
# Backend unit + integration tests
cd backend
mvn test

# Frontend unit tests
cd frontend
npm test
```

---

## Build for Production

```powershell
# Backend fat JAR
cd backend
mvn package -DskipTests

# Frontend optimised bundle
cd frontend
npm run build -- --configuration production
```

---

## Git Commit (Phase 1)

```
feat: Phase 1 — project scaffolding and base setup

- Angular 18 NgModule app with core/shared/modules folder structure
- CoreModule: ApiService, WebSocketService (STOMP), AuthInterceptor, ErrorInterceptor, AuthGuard
- SharedModule: LoadingSpinnerComponent
- DashboardModule: lazy-loaded, polls /api/health, WebSocket state badge
- Environment files with proxy.conf.json routing /api/** and /ws/** to :8080

- Spring Boot 3.3 / Java 21 with clean layered architecture
- WebSocketConfig: STOMP over SockJS, in-memory broker
- SecurityConfig: stateless JWT skeleton, security headers, public /api/health
- CorsConfig: configurable allowed origins
- GET /api/health: returns status, JVM metrics, version, active profile
- ApiResponse<T> generic envelope for all responses
- GlobalExceptionHandler: validation, 404, 500 with no stack-trace leakage
- H2 in-memory DB for dev; PostgreSQL + Redis + Kafka auto-config excluded in dev profile
- application.yml + application-dev.yml

- docker-compose.yml: PostgreSQL 16, Redis 7, Kafka (Confluent 7.6)
- Multi-stage Dockerfile (Maven build → JRE runtime, non-root user)
- Root .gitignore
```

---

## Roadmap

| Phase | Feature |
|---|---|
| **1** ✅ | Project setup, health API, WebSocket scaffold |
| **2** | JWT auth, user/meeting domain, fatigue scoring engine |
| **3** | Kafka event streaming, Redis caching, real-time dashboard |
| **4** | PostgreSQL persistence, reporting, CI/CD pipeline |
