# PennyPilot — Smart Expense & Budget Tracker

A full-stack, microservices-based personal finance tracker with real-time budget alerts, spending analytics, and automated reports.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     React Frontend (Vite)                   │
│                   Port 3000 (dev) / 80 (prod)               │
└─────────────┬───────────────────────────────────────────────┘
              │ HTTP
┌─────────────▼───────────────────────────────────────────────┐
│              Spring Cloud Gateway (API Gateway)             │
│                        Port 8080                            │
└──────┬──────────┬──────────┬──────────┬─────────────────────┘
       │          │          │          │
  ┌────▼────┐┌───▼────┐┌───▼────┐┌───▼──────┐
  │  Auth   ││ Trans- ││ Budget ││ Analytics│
  │ Service ││ action ││Service ││ Service  │
  │  :8081  ││ :8082  ││ :8083  ││  :8084   │
  │  gRPC   ││ gRPC   ││ gRPC   ││  gRPC    │
  │  :9091  ││ :9092  ││ :9093  ││  :9094   │
  └────┬────┘└───┬────┘└───┬────┘└────┬─────┘
       │         │         │          │
       │    ┌────▼─────────▼──────────▼──────┐
       │    │         Apache Kafka            │
       │    │    transaction.created          │
       │    │    transaction.deleted          │
       │    │    budget.alert                 │
       │    └────────────┬───────────────────┘
       │                 │
       │    ┌────────────▼───────────────────┐
       │    │    Notification Service :8085   │
       │    └────────────────────────────────┘
       │
  ┌────▼──────────────────────────────────┐
  │           PostgreSQL + Redis          │
  └───────────────────────────────────────┘
```

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Kotlin + Spring Boot 3.2 (JDK 17) |
| **Frontend** | React 18 + TypeScript + Vite + Tailwind CSS |
| **API Gateway** | Spring Cloud Gateway |
| **Inter-service** | gRPC (protobuf) |
| **Messaging** | Apache Kafka |
| **Caching** | Redis 7 |
| **Database** | PostgreSQL 16 |
| **Orchestration** | Apache Airflow |
| **CI/CD** | GitHub Actions |
| **Deployment** | Kubernetes (GKE) + ArgoCD |

## Services

| Service | Port (HTTP) | Port (gRPC) | Responsibility |
|---------|------------|-------------|----------------|
| auth-service | 8081 | 9091 | User registration, login, JWT tokens |
| transaction-service | 8082 | 9092 | CRUD for expenses/income, spending summary |
| budget-service | 8083 | 9093 | Budget limits, threshold checking |
| analytics-service | 8084 | 9094 | Spending trends, category breakdown |
| notification-service | 8085 | — | Budget alerts, weekly summaries |
| api-gateway | 8080 | — | Request routing, CORS |

## Event Flow (Kafka)

```
Transaction Created → transaction.created topic
  ├── budget-service: Update budget spent amount, check thresholds
  │     └── budget.alert topic (if threshold exceeded)
  │           └── notification-service: Send alert to user
  └── analytics-service: Update Redis aggregations
```

## Quick Start

### Prerequisites
- Docker & Docker Compose
- Node.js 20+ (for frontend dev)
- JDK 17 (for backend dev)

### Run Everything
```bash
docker compose up -d
```

### Frontend Only (dev mode)
```bash
cd frontend
npm install
npm run dev
# Open http://localhost:3000
```

### Run a Single Service
```bash
cd services/auth-service
./gradlew bootRun
```

## Project Structure

```
pennypilot/
├── proto/                          # gRPC protobuf definitions
│   ├── auth.proto
│   ├── transaction.proto
│   ├── budget.proto
│   ├── analytics.proto
│   └── notification.proto
├── services/
│   ├── auth-service/               # Kotlin/Spring Boot
│   ├── transaction-service/
│   ├── budget-service/
│   ├── analytics-service/
│   ├── notification-service/
│   └── api-gateway/
├── frontend/                       # React + Vite + Tailwind
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── hooks/
│   │   ├── services/
│   │   └── types/
│   └── package.json
├── infra/
│   ├── k8s/                        # Kubernetes manifests (Kustomize)
│   │   ├── base/
│   │   └── overlays/{dev,prod}/
│   ├── argocd/                     # ArgoCD application configs
│   └── docker/                     # Docker init scripts
├── airflow/dags/                   # Scheduled data pipelines
├── .github/workflows/              # GitHub Actions CI/CD
├── docker-compose.yml              # Local development
└── settings.gradle.kts
```

## API Endpoints

### Auth (`/api/v1/auth`)
| Method | Path | Description |
|--------|------|-------------|
| POST | /register | Create account |
| POST | /login | Get JWT tokens |
| POST | /refresh | Refresh access token |
| GET | /me | Get current user |
| PATCH | /me | Update profile |

### Transactions (`/api/v1/transactions`)
| Method | Path | Description |
|--------|------|-------------|
| POST | / | Create transaction |
| GET | / | List transactions (paginated, filterable) |
| GET | /:id | Get single transaction |
| PATCH | /:id | Update transaction |
| DELETE | /:id | Soft delete transaction |
| GET | /summary | Get spending summary |

### Budgets (`/api/v1/budgets`)
| Method | Path | Description |
|--------|------|-------------|
| POST | / | Create budget |
| GET | / | List budgets |
| GET | /:id | Get budget |
| PATCH | /:id | Update budget |
| DELETE | /:id | Delete budget |

### Analytics (`/api/v1/analytics`)
| Method | Path | Description |
|--------|------|-------------|
| GET | /trend | Spending trend over time |
| GET | /categories | Category breakdown |
| GET | /monthly | Month-over-month comparison |

## Airflow DAGs

| DAG | Schedule | Description |
|-----|----------|-------------|
| daily_transaction_digest | 9 PM daily | Send daily spending recap |
| weekly_spending_summary | 8 AM Mondays | Weekly spending report |
| monthly_budget_reset | Midnight, 1st | Create new budget periods |
| stale_data_cleanup | 3 AM Sundays | Purge old cache data |

## Design System

| Token | Value |
|-------|-------|
| Primary | `#2563EB` (Blue 600) |
| Secondary | `#3B82F6` (Blue 500) |
| Accent/CTA | `#F97316` (Orange 500) |
| Background | `#020617` (Slate 950) |
| Text | `#F1F5F9` (Slate 100) |
| Font Heading | Calistoga |
| Font Body | Inter |
| Font Mono | JetBrains Mono |

## Free Tier Strategy

All infrastructure uses free/open-source options:
- **GCP Free Tier**: 1 GKE Autopilot cluster (free tier eligible)
- **GitHub Actions**: 2000 min/month free for public repos
- **GHCR**: Free container registry for public repos
- **PostgreSQL / Redis / Kafka**: Self-hosted in K8s
- **Airflow**: Self-hosted in K8s
- **ArgoCD**: Self-hosted in K8s

## License

MIT
