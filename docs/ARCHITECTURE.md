# RentEase — System Architecture

## 1. Architectural Style: Modular Monolith
RentEase uses a **single deployable Spring Boot modular monolith** paired with a **React Single-Page Application (SPA)**. This avoids distributed-system overhead, minimizes hosting costs (₹0), and keeps code cleanly separated by business domain using **package-by-feature**.

```
[ Browser / Mobile ]
   React + Vite + Tailwind + shadcn/ui (Cloudflare Pages - ₹0)
          │
          │ HTTPS / JSON REST API (Authorization: Bearer <JWT>)
          ▼
[ Spring Boot 3.x / Java 21 ] (Render Free Tier + Docker - ₹0)
   ├── security/      (JWT filter, password hashing, TenantContext, RBAC)
   ├── auth/          (Login, register business, refresh/me)
   ├── organization/  (Tenant profile, UPI settings, staff, super-admin)
   ├── property/      (PG buildings)
   ├── room/          (Rooms & beds)
   ├── resident/      (Resident directory & portal queries)
   ├── allocation/    (Check-in, bed assignment, checkout)
   ├── rent/          (Idempotent monthly invoice generation)
   ├── payment/       (Manual payment verification & OpenPDF receipts)
   ├── expense/       (Property operating expenses)
   ├── maintenance/   (Complaint lifecycle)
   ├── dashboard/     (Aggregated KPIs & reports)
   └── common/        (GlobalExceptionHandler, ApiResponse, AuditService, BaseEntity)
          │
          │ JPA / Hibernate + Flyway Migrations (JDBC/TLS)
          ▼
[ PostgreSQL 16 ] (Neon Free Tier - ₹0)
```

## 2. Technology Choices & Rationale

| Layer | Choice | Why |
|---|---|---|
| **Language & Runtime** | Java 21 (LTS) | Modern language features (records, pattern matching), strong type safety, industry standard |
| **Backend Framework** | Spring Boot (Web, Security, Data JPA, Validation) | Productive convention-over-configuration, robust transaction & security ecosystem |
| **Build Tool** | Maven | Standard dependency & lifecycle management (`pom.xml`) |
| **Database** | PostgreSQL + Flyway | Strict relational integrity, partial unique indexes for concurrency safety, repeatable schema migrations |
| **Authentication** | Spring Security + Stateless JWT (HMAC-SHA256) | Scales cleanly on stateless free-tier containers without sticky sessions or Redis |
| **API Docs** | springdoc-openapi (Swagger UI) | Auto-generated interactive REST documentation |
| **PDF Generation** | OpenPDF | Lightweight, Apache/LGPL-compatible open-source library for rent receipts |
| **Frontend** | React + Vite + TypeScript | Fast builds, strict typing for API DTOs, smooth Cloudflare Pages deployment |
| **Styling & UI** | Tailwind CSS + shadcn/ui + Lucide + Recharts | Accessible, lightweight components copied into the repo with zero runtime license cost |
| **Testing** | JUnit 5, Mockito, Spring Boot Test | Fast unit tests for business rules + integration tests for security & DB constraints |

## 3. Multi-Tenancy & Security Design

### 3.1 Shared Database, Shared Schema (`organization_id` Isolation)
Every organization-owned table stores a non-null `organization_id` foreign key.
1. **Authentication (`JwtAuthenticationFilter`)**: Validates the Bearer JWT and extracts `userId`, `organizationId`, and `role`.
2. **Tenant Context (`TenantContext`)**: Stores the authenticated `organizationId` and `userId` in a request-scoped `ThreadLocal` (always cleared in a `finally` block).
3. **Authorization (`@PreAuthorize` + Service-Layer Scoping)**:
   - Role checks enforce `OWNER`, `MANAGER`, `RESIDENT`, or `SUPER_ADMIN`.
   - Every repository query for tenant-owned entities filters explicitly by `organizationId` from the authenticated security context—**never** trusting an `organization_id` sent in a request body or query parameter.
   - `RESIDENT` users are additionally restricted to records linked to their own `resident_id` / `user_id`.

### 3.2 Concurrency & Data Integrity
- **Duplicate Bed Allocation Prevention**: Enforced at *both* the service layer (`@Transactional` with pessimistic locking or state validation) and the database layer (PostgreSQL partial unique index on `allocations(bed_id) WHERE status = 'ACTIVE'`).
- **Idempotent Invoice Generation**: Enforced via `@Transactional` and a unique constraint on `(allocation_id, billing_month)` in `rent_invoices`.
- **Monetary Precision**: All monetary amounts use `BigDecimal` in Java (`scale = 2, RoundingMode.HALF_UP`) and `NUMERIC(12, 2)` in PostgreSQL—never `float` or `double`.

## 4. Repository Structure
```text
RentEase/
├── backend/
│   ├── src/main/java/com/rentease/
│   │   ├── auth/
│   │   ├── organization/
│   │   ├── property/
│   │   ├── room/
│   │   ├── resident/
│   │   ├── allocation/
│   │   ├── rent/
│   │   ├── payment/
│   │   ├── maintenance/
│   │   ├── expense/
│   │   ├── dashboard/
│   │   ├── security/
│   │   └── common/
│   ├── src/main/resources/
│   │   ├── db/migration/
│   │   └── application.yml
│   ├── src/test/
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── layouts/
│   │   ├── services/
│   │   ├── hooks/
│   │   ├── routes/
│   │   └── utils/
│   └── package.json
├── docs/
├── .gitignore
├── .env.example
└── README.md
```

## 5. Free Hosting & Limitations
- **Frontend**: Cloudflare Pages (`₹0`).
- **Backend**: Render Free Web Service (`₹0`) via Docker. Note: Sleeps after 15 minutes of inactivity (~50–60s cold start).
- **Database**: Neon Free Tier PostgreSQL (`₹0`).
- **Scope Disclaimer**: Free tiers are intended strictly for MVP validation and live demos; commercial production deployment requires upgrading to always-on tiers once revenue supports it.
