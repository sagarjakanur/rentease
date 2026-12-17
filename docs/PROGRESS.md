# RentEase — Phased Implementation Checklist

Track progress one phase at a time.

- [x] **Day 1 — Requirements & Planning**
- [x] **Day 2 — Project Initialization**
- [x] **Day 3 — UI Foundation**
- [x] **Day 4 — Authentication**
- [x] **Day 5 — Multi-Tenancy & RBAC**
  - [x] `TenantContext`, JWT organization/role claims, and `AuditService` + `audit_logs`
  - [x] `OrganizationController` (settings, UPI details, staff `MANAGER` creation)
  - [x] Super Admin organization listing/status endpoints (`/admin`)
  - [x] Cross-tenant isolation verification tests
- [x] **Day 6 — Property Management**
- [x] **Day 7 — Rooms & Beds**
- [x] **Day 8 — Resident Management & Allocations**
  - [x] Resident onboarding, optional resident portal login creation, bed allocation, and checkout
  - [x] Pessimistic locking + PostgreSQL partial unique indexes (`V5`) for duplicate-allocation prevention
  - [x] Frontend `/residents` and `/residents/:id` pages
- [x] **Day 9 — Rent Management**
  - [x] Idempotent monthly invoice generation and overdue status handling
  - [x] WhatsApp `wa.me` share reminder helper
  - [x] Frontend `/rent` and `/resident/rent` pages + idempotency tests
- [x] **Day 10 — Payments & PDF Receipts**
  - [x] Manual payment verification updating invoice paid amounts & statuses
  - [x] OpenPDF rent receipt download endpoint
  - [x] Frontend `/payments` page and resident receipt download + tests
- [x] **Day 11 — Maintenance & Expenses**
  - [x] Complaint submission (resident/staff), status workflow, and expense tracking
  - [x] Frontend `/maintenance`, `/resident/complaints`, `/expenses`, and `/resident/dashboard`
- [x] **Day 12 — Dashboard & Reports**
  - [x] Live dashboard summary API and reports API
  - [x] Frontend `/dashboard` and `/reports` with Recharts
- [x] **Day 13 — Security & Testing Hardening**
  - [x] Tenant isolation, RBAC, validation, and full backend test suite + frontend build check
- [ ] **Day 14 — Deployment Setup**
  - [x] `backend/Dockerfile` and deployment instructions in `README.md`
  - [ ] Provision Neon PostgreSQL, Render Web Service, and Cloudflare Pages accounts & run live smoke test
- [ ] **Day 15 — Final Review**
  - [ ] Live end-to-end manual walkthrough and customer demo polish
