# RentFlow — Smart Rental Property Management Platform

> A full-stack SaaS startup for property managers to handle properties, leases, payments, and maintenance — all in one place.

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-brightgreen?style=flat-square)
![React](https://img.shields.io/badge/React-18-blue?style=flat-square)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?style=flat-square)
![Microservices](https://img.shields.io/badge/Architecture-Microservices-purple?style=flat-square)
![Multi-Tenant](https://img.shields.io/badge/Multi--Tenant-Shared_Schema-teal?style=flat-square)

---

## What is RentFlow?

RentFlow is a production-ready **SaaS rental management platform** for property owners, managers, and landlords. It handles the full lifecycle of rental operations:

- **Property management** — register and track multiple properties
- **Lease management** — create, activate, and expire lease agreements
- **Payment tracking** — record rent collection, detect overdue payments, generate dues
- **Maintenance requests** — log, track, and resolve property issues
- **Multi-organization support** — each company gets their own isolated data space (multi-tenant)

---

## Architecture Overview

```
┌──────────────────────────────────────────────────────────┐
│                    React.js SPA (Frontend)                │
│        React Router · Redux · Recharts · Tailwind         │
└─────────────────────────┬────────────────────────────────┘
                          │ REST API (JWT Auth)
┌─────────────────────────▼────────────────────────────────┐
│               Spring Boot Backend                         │
│  Auth · Properties · Leases · Payments · Maintenance      │
│  Multi-Tenant Isolation · RBAC · JWT Security             │
└─────────────────────────┬────────────────────────────────┘
                          │ JPA / Hibernate
┌─────────────────────────▼────────────────────────────────┐
│               PostgreSQL Database                         │
│    Shared Schema · tenant_code isolation · Indexed        │
└──────────────────────────────────────────────────────────┘
```

### Multi-Tenant Design
- **Single database, shared schema** approach
- Each organization has a unique `tenantCode` (e.g. `TC-A1B2C3D4`)
- All queries are automatically scoped by `tenantCode` — no data leakage between orgs
- Users are tied to their `tenantCode` via JWT token claims

### RBAC Roles
| Role | Permissions |
|------|-------------|
| `SUPER_ADMIN` | Full platform access |
| `ADMIN` | Full org access, user management |
| `MANAGER` | Create/edit properties, leases, payments |
| `OWNER` | View reports |
| `TENANT_USER` | Submit maintenance, view own lease |

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2 |
| Security | Spring Security, JWT (jjwt) |
| ORM | Hibernate (JPA) |
| Database | PostgreSQL 15 |
| Frontend | React 18, React Router v6 |
| State | React Hooks, Context API |
| Charts | Recharts |
| Styling | Tailwind CSS, custom CSS |
| Build | Vite |
| API | RESTful, JSON |

---

## Features

### Dashboard
- Live stats: total properties, active leases, open maintenance, overdue payments
- Revenue bar chart (monthly collected vs pending)
- Unit occupancy donut chart
- Expiring leases alert panel
- Overdue payments alert panel

### Properties
- Add / Edit / Delete properties with full details
- Track total units vs available units
- Property types: Apartment, House, Villa, Commercial, Studio
- Status tracking: Active, Inactive, Under Maintenance

### Leases
- Create lease agreements linked to properties + units
- Track renter details, rent amount, duration, due date
- Lifecycle management: Pending → Active → Expired / Terminated
- Automatic unit count update on lease status change

### Payments
- Record payments against active leases
- Auto-generate receipt numbers
- Detect overdue payments (past due date + status PENDING)
- Bulk generate monthly dues for all active leases
- Payment methods: Cash, UPI, Bank Transfer, Cheque, Online
- Filter: All payments / Overdue only

### Maintenance
- Submit requests with priority levels (Low / Medium / High / Emergency)
- Categorize by type: Plumbing, Electrical, HVAC, Structural, Appliance
- Status tracking: Open → In Progress → Resolved → Closed
- Filter requests by status

---

## Project Structure

```
rentflow/
├── backend/                    # Spring Boot application
│   ├── pom.xml
│   └── src/main/java/com/rentflow/
│       ├── RentFlowApplication.java
│       ├── model/              # JPA entities
│       │   ├── Tenant.java
│       │   ├── User.java
│       │   ├── Property.java
│       │   ├── Lease.java
│       │   ├── Payment.java
│       │   └── MaintenanceRequest.java
│       ├── repository/         # Spring Data JPA repositories
│       ├── service/            # Business logic
│       │   ├── AuthService.java
│       │   ├── PropertyService.java
│       │   ├── LeaseService.java
│       │   ├── PaymentService.java
│       │   └── MaintenanceService.java
│       ├── controller/         # REST controllers
│       ├── config/             # Security, JWT, CORS
│       └── dto/                # Request/Response DTOs
│
└── frontend/                   # React.js SPA
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── main.jsx
        ├── App.jsx             # Router setup
        ├── context/
        │   └── AuthContext.jsx # Global auth state
        ├── services/
        │   └── api.js          # Axios API layer
        ├── components/
        │   └── layout/
        │       └── Layout.jsx  # Sidebar + nav
        ├── pages/
        │   ├── Dashboard.jsx
        │   ├── Properties.jsx
        │   ├── Leases.jsx
        │   ├── Payments.jsx
        │   ├── Maintenance.jsx
        │   └── Auth.jsx        # Login + Register
        └── assets/css/
            └── global.css
```

---

## Getting Started

### Prerequisites
- Java 17+
- Node.js 18+
- PostgreSQL 14+
- Maven 3.8+

### 1. Database Setup
```sql
CREATE DATABASE rentflow_db;
CREATE USER rentflow_user WITH PASSWORD 'yourpassword';
GRANT ALL PRIVILEGES ON DATABASE rentflow_db TO rentflow_user;
```

### 2. Backend Setup
```bash
cd backend

# Update application.properties with your DB credentials
nano src/main/resources/application.properties

# Run the Spring Boot application
mvn spring-boot:run
```
Backend runs on `http://localhost:8080`

### 3. Frontend Setup
```bash
cd frontend
npm install
npm run dev
```
Frontend runs on `http://localhost:3000`

### 4. First Steps
1. Visit `http://localhost:3000/register`
2. Create your organization (this creates a `tenantCode` automatically)
3. Start adding properties, create leases, record payments

---

## API Reference

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new org + admin user |
| POST | `/api/auth/login` | Login, returns JWT |

### Dashboard
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/dashboard/stats` | Get org-level summary stats |

### Properties
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/properties` | List all properties |
| POST | `/api/properties` | Create property |
| PUT | `/api/properties/{id}` | Update property |
| DELETE | `/api/properties/{id}` | Delete property |

### Leases
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/leases` | List all leases |
| GET | `/api/leases/expiring` | Leases expiring in 30 days |
| POST | `/api/leases/property/{id}` | Create lease for property |
| PUT | `/api/leases/{id}/status` | Update lease status |

### Payments
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/payments` | List all payments |
| GET | `/api/payments/overdue` | Get overdue payments |
| POST | `/api/payments/lease/{id}` | Record payment for lease |
| POST | `/api/payments/generate-dues` | Auto-generate monthly dues |

### Maintenance
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/maintenance` | List all requests |
| POST | `/api/maintenance` | Submit new request |
| PUT | `/api/maintenance/{id}/status` | Update request status |

---

## Key Engineering Decisions

### 1. Multi-Tenant with Shared Schema
All tables include a `tenant_code` column. Repositories filter all queries by this column, extracted from the JWT token. This means:
- Zero cross-tenant data leakage
- Single deployment serves multiple organizations
- Easy to scale horizontally

### 2. JWT + Spring Security
Stateless auth using signed JWTs. The token embeds `role` and `tenantCode`, so every request is self-contained — no DB lookup needed to authorize.

### 3. Optimized Queries
Custom JPQL queries with targeted indexing on `tenant_code`, `status`, and `due_date` columns — avoiding full table scans at scale.

### 4. React Context for Auth
Lightweight global auth state using React Context + localStorage persistence — no Redux needed for auth state.

---

## Built By

**Ganga Lova Raju Yerikireddy** — Java Full Stack Developer  
[LinkedIn](https://linkedin.com) · [GitHub](https://github.com)

> This project showcases multi-tenant architecture, Spring Boot microservices, React.js SPA development, and PostgreSQL query optimization — technologies used in production at NthPhase Software Solutions.

---

## License

MIT — free to use, fork, and build on.
