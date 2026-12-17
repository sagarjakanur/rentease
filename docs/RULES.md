# RentEase — Development, Security & Zero-Cost Rules

## 1. Zero-Cost & AI Quota Rules
1. **Strict ₹0 Budget**: Never introduce paid APIs, paid SaaS subscriptions, paid templates, or paid cloud add-ons.
2. **No Paid Infra**: Avoid Redis, Kafka, Kubernetes, microservices, AWS paid tiers, SMS gateways, WhatsApp Business APIs, or paid payment gateways in the MVP.
3. **One Module Per Phase**: Implement only the currently approved phase in `docs/PROGRESS.md`. Do not rewrite unrelated modules or add unrequested features.
4. **Minimal Token Churn**: Read only relevant files, reuse existing `common/` and `security/` helpers, and verify only the affected module + core tests.

## 2. Backend Engineering Rules (Java 21 / Spring Boot)
1. **Package-by-Feature**: Place code in `com.rentease.<feature>` (`controller`, `service`, `repository`, `entity`, `dto`). Do not create global `controllers/` or `services/` buckets.
2. **Constructor Injection**: Always use constructor injection (`private final` fields); never use field `@Autowired`.
3. **DTOs & Validation**: Never expose JPA `@Entity` classes directly in controllers. Use Java `record` DTOs with Jakarta Bean Validation (`@NotBlank`, `@NotNull`, `@Positive`, etc.).
4. **Monetary Math**: Always use `BigDecimal` (never `double` or `float`) for rent, deposits, payments, and expenses.
5. **Global Exception Handling**: Handle validation, authorization, not-found, and conflict errors uniformly via `@RestControllerAdvice` in `common/`.
6. **Transactions**: Use `@Transactional` on all multi-step writes (registration, allocation, checkout, payment verification) and `@Transactional(readOnly = true)` on read paths.
7. **Migrations**: Every schema change must be a new versioned Flyway SQL script in `src/main/resources/db/migration/`. Keep `spring.jpa.hibernate.ddl-auto=validate`.

## 3. Security & Multi-Tenancy Rules
1. **Tenant Isolation**: Every tenant-owned query MUST filter by `organizationId` extracted from the authenticated JWT / `TenantContext`—never from client request parameters.
2. **Role-Based Access Control (RBAC)**: Enforce `@PreAuthorize` on endpoints (`OWNER`, `MANAGER`, `RESIDENT`, `SUPER_ADMIN`).
3. **No Hardcoded Secrets**: JWT signing keys, DB URLs, and credentials must come exclusively from environment variables (`.env.example` documents keys without real secrets).
4. **Password Hashing**: Use `BCryptPasswordEncoder` with strong work factor; never log passwords, tokens, or PII secrets.
5. **Input & Concurrency Safety**: Rely on both service checks and PostgreSQL unique/check constraints to prevent duplicate allocations or duplicate rent invoices.

## 4. Frontend Engineering Rules (React / Tailwind / shadcn/ui)
1. **Visual Consistency**: Primary `#0D9488`, background `#F8FAFC`, Inter font, semantic green/red/blue status indicators.
2. **Mobile-First & Non-Technical UX**: Large tap targets, clear plain-English labels, desktop sidebar + mobile bottom navigation, no heavy animations.
3. **Centralized API Client**: All HTTP requests go through `frontend/src/services/` with automatic JWT attachment and 401 handling.

## 5. Testing & Verification Rules
1. Every backend module with business logic must include JUnit 5 / Mockito unit tests (and repository/security integration tests for critical invariants).
2. Run Maven tests (`mvn test`) and frontend build (`npm run build`) before marking a phase complete.
