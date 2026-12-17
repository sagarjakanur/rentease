# RentEase — Product Requirements Document (PRD)

## 1. Product Vision
**RentEase** is a mobile-first, multi-tenant SaaS application built for small Paying Guest (PG), hostel, and rental property operators in India. It replaces error-prone WhatsApp threads and Excel spreadsheets with a clean, low-friction workflow designed for owners who have limited technical experience.

## 2. Target Users & Roles
| Role | Code | Primary Responsibilities |
|---|---|---|
| **Super Admin** | `SUPER_ADMIN` | Platform-level administration, organization activation/suspension, support oversight |
| **Business Owner** | `OWNER` | Full control over their organization: properties, staff/managers, finances, reports, settings |
| **Property Manager** | `MANAGER` | Day-to-day operations: rooms, beds, residents, rent collection, payment verification, maintenance |
| **Resident** | `RESIDENT` | Self-service portal: view rent status & UPI payment details, download PDF receipts, raise/track maintenance complaints |

## 3. MVP Scope (Zero-Cost Functional Core)

### 3.1 Public & Onboarding
- **Landing Page (`/`) & Pricing (`/pricing`)**: Clear value proposition and zero-cost/manual-activation MVP plans.
- **Business Registration (`/register`)**: Creates an `Organization`, an initial `OWNER` user, and `organization_members` record in a single transaction.
- **Login (`/login`)**: JWT-based authentication for all roles.

### 3.2 Property, Room & Bed Management
- Manage multiple PG buildings (`properties`) under one organization.
- Define `rooms` (floor, room number, room type/sharing capacity, base monthly rent) and individual `beds` (`AVAILABLE`, `OCCUPIED`, `MAINTENANCE`).
- Live vacancy visibility with color-coded statuses (Green = Paid, Red = Pending, Blue = Vacant bed).

### 3.3 Resident Onboarding, Allocation & Checkout
- Register residents (full name, phone, email, emergency contact, ID reference metadata—no paid file storage uploads in MVP).
- **Bed Allocation**: Assign a resident to a specific available bed with check-in date, agreed monthly rent, and security deposit.
  - Must prevent double-booking a bed or giving a resident multiple active allocations simultaneously.
- **Checkout**: End an active allocation with a checkout date, freeing the bed atomically.

### 3.4 Rent Invoices & Zero-Cost Payments
- **On-Demand Idempotent Rent Generation**: Generate monthly `rent_invoices` for all active allocations for a billing month (`YYYY-MM`). Re-running generation for the same month never creates duplicate invoices.
- **Zero-Cost Collection Workflow**:
  - Organization configures its UPI ID / payment instructions in Settings.
  - Residents view pending invoice and owner's UPI details on `/resident/rent`.
  - Owner/Manager sends payment reminders via a pre-filled `wa.me` WhatsApp share link (zero API cost).
  - Owner/Manager manually records/verifies received payments (UPI, Cash, Bank Transfer, reference number), updating invoice status (`PENDING`, `PARTIAL`, `PAID`, `OVERDUE`).
- **PDF Receipts**: Generate and download GST-free/simple rent receipts using **OpenPDF** on verified payments.

### 3.5 Maintenance & Expenses
- **Maintenance (`/maintenance`, `/resident/complaints`)**: Residents or staff raise complaints; managers/owners assign and resolve (`OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`).
- **Expenses (`/expenses`)**: Track property operating expenses (electricity, water, Wi-Fi, salaries, repairs) by category and date.

### 3.6 Dashboard, Reports & Audit Logs
- **Owner/Manager Dashboard (`/dashboard`)**: Total beds, occupied/available count, total pending rent, quick action buttons (*Add resident*, *Collect rent*, *Assign bed*, *Complaint*), monthly rent collection progress bar, and top pending payments list.
- **Reports (`/reports`)**: Monthly collection vs. pending rent, expense summary, net operating view, and occupancy trends (Recharts).
- **Staff Management (`/staff`) & Settings (`/settings`)**: Owner invites/creates `MANAGER` accounts and updates UPI/business settings.
- **Audit Logs**: Immutable record of sensitive actions (allocations, checkouts, payment verifications, role changes).

## 4. Application Routes
| Page | Route | Access |
|---|---|---|
| Landing page | `/` | Public |
| Pricing | `/pricing` | Public |
| Login | `/login` | Public |
| Register business | `/register` | Public |
| Dashboard | `/dashboard` | Owner, Manager |
| Properties | `/properties` | Owner, Manager |
| Rooms | `/rooms` | Owner, Manager |
| Residents | `/residents` | Owner, Manager |
| Resident details | `/residents/:id` | Owner, Manager |
| Rent management | `/rent` | Owner, Manager |
| Payments | `/payments` | Owner, Manager |
| Expenses | `/expenses` | Owner, Manager |
| Maintenance | `/maintenance` | Owner, Manager |
| Reports | `/reports` | Owner |
| Staff | `/staff` | Owner |
| Settings | `/settings` | Owner |
| Resident dashboard | `/resident/dashboard` | Resident |
| My rent | `/resident/rent` | Resident |
| My complaints | `/resident/complaints` | Resident |
| Platform administration | `/admin` | Super Admin |

## 5. UI / UX Guidelines
- **Theme**: Primary Teal `#0D9488`, Light Grey background `#F8FAFC`, Inter font.
- **Semantic Colors**: Green (Rent paid), Red (Rent pending), Blue (Vacant beds).
- **Navigation**: Sidebar on desktop, fixed bottom navigation bar on mobile (`Home`, `Rooms`, `Residents`, `Rent`, `More`).
- **Simplicity**: Large clearly labelled buttons, short forms, minimal animations, keyboard accessible, English first (i18n-ready structure for Kannada and Hindi later).

## 6. Explicitly Deferred (Post-MVP)
- Automated payment gateway webhooks (Razorpay/Cashfree)
- Paid WhatsApp Business API / SMS OTPs
- Cloud object storage (S3/R2) for KYC document uploads
- Redis caching, Kafka event streaming, microservices, and multi-region infrastructure
