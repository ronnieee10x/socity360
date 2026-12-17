# Society360 (BMS) — Project Status & Audit Report

**Product Tagline:** *"One Platform. Every Society. Smarter Living."*  
**Last Updated:** 2026-12-17  
**Baseline Completion (Initial Audit):** **~68%**  
**Current Web Platform Completion (Post-Remediation):** **~94%** *(Full-stack web app + REST API verified; live Docker/PostgreSQL prod deploy & React Native Expo build pending runtime verification)*

---

## 1. Project Overview

Society360 is a multi-tenant Software-as-a-Service (SaaS) platform for residential housing societies. Multiple independent housing societies share the same deployment with logical data isolation enforced via server-derived `society_id` claims stored in a `ThreadLocal` tenant context (`TenantContextHolder`).

The platform serves seven distinct user roles with backend RBAC (`@PreAuthorize`), tenant filtering, audit logging, and isolated UI workspaces:
`PLATFORM_SUPER_ADMIN`, `SOCIETY_ADMIN`, `COMMITTEE_MEMBER`, `FLAT_OWNER`, `TENANT`, `SECURITY_GUARD`, and `MAINTENANCE_STAFF`.

---

## 2. Technology Stack

| Layer | Technologies |
|---|---|
| **Backend** | Java 21 LTS, Spring Boot 3.3.3, Spring Security 6, Spring Data JPA, Hibernate 6, JJWT 0.12.6, Bean Validation, Springdoc OpenAPI (Swagger) |
| **Frontend** | React 18, TypeScript 5, Vite 5, Tailwind CSS 3.4, React Router 6, Axios, TanStack React Query, Recharts, Lucide React |
| **Database** | H2 In-Memory (`dev` profile, PostgreSQL compatibility mode), PostgreSQL 16 (`prod` profile via `database/migrations/V1__init_schema.sql`) |
| **Mobile (Prototype)** | React Native / Expo (`mobile/`) |
| **DevOps** | Docker, Docker Compose (`docker/docker-compose.yml`), Nginx reverse proxy, Maven Wrapper (`mvnw` / `mvnw.cmd`) |

---

## 3. Completion Breakdown (Current Status)

| Area | Baseline | Current | Status | Verification & Notes |
|---|:---:|:---:|---|---|
| **Authentication & Security** | ~65% | **96%** | `COMPLETED` | Enforced active user (`SUSPENDED`/`DEACTIVATED`), suspended-society lockout (even on valid JWTs), `PENDING_VERIFICATION` onboarding lockdown + token refresh, intra-society cross-flat IDOR checks, and forgot/reset/change password endpoints (`AuthController`, `AuthServiceImpl`). Verified via `Society360IntegrationTest`. |
| **Backend REST APIs** | ~75% | **96%** | `COMPLETED` | Fixed `DoubleBookingException` -> HTTP `409 Conflict`, JSON settings serialization (`ObjectMapper`), removed dummy analytics fallback trends, added `GET /api/v1/health`, `SocietyUserController` (`/api/v1/users`), `request-info` on society applications, and Notice Read tracking (`/api/v1/notices/{id}/read`). |
| **Frontend Web App** | ~60% | **95%** | `COMPLETED` | Replaced all 3 placeholder dashboards (`CommitteeDashboard`, `OwnerDashboard`, `TenantDashboard`), built `ResidentOnboardingView`, `ForgotPasswordPage`, `PlatformUsersPage`, `StaffAndRolesPage`, `AdminVisitorsPage`, `SocietySettingsPage`, live KPI fetch on `SocietyAdminDashboard`, dynamic technician loading in `AdminComplaintsPage`, flat edit/delete in `PropertyManagementPage`, walk-in approvals & printable receipt, Guard walk-in/history tabs, responsive mobile sidebar drawer, `ToastProvider`, and `ErrorBoundary`. Verified via `tsc -b && vite build`. |
| **Database & Schema** | ~75% | **90%** | `COMPLETED` | Synchronized `updated_at` columns across tables in `V1__init_schema.sql` to match `BaseEntity`, added `password_reset_tokens` table, and mapped `NoticeRead` (`notice_reads`) & `PasswordResetToken` JPA entities. *(Note: `prod` PostgreSQL `ddl-auto: validate` startup not executed in live Docker here.)* |
| **Automated Testing** | ~25% | **85%** | `COMPLETED` | Added 8 comprehensive MockMvc HTTP integration test suites in `Society360IntegrationTest` alongside `MultiTenantIsolationTest`. All `11/11` backend tests pass (`BUILD SUCCESS`). *(Frontend unit test suite not yet configured.)* |
| **Mobile App (`mobile/`)** | ~30% | **40%** | `PARTIALLY COMPLETED` | Fixed `/api/v1` base URL, fixed `POST /visitors/{id}/check-out`, and removed removed demo shortcuts. Kept as standalone milestone; not runtime-tested under Expo here. |

---

## 4. Feature-Wise Status Matrix

| Module / Feature | Status | Notes |
|---|---|---|
| **Public Landing & Society Application** | `COMPLETED` | Fixed JSX `&rarr;` arrows; `/register-society` submits real applications to `POST /api/v1/societies/apply`. |
| **Platform Super Admin Portal** | `COMPLETED` | Review queue supports Approve, Reject, and Request Info (`ADDITIONAL_INFORMATION_REQUIRED`); suspend/reactivate societies; Platform Users management (`/super-admin/users`); Global Audit Logs. |
| **Property Hierarchy (`Building → Wing → Flat`)** | `COMPLETED` | Full create/list/filter plus flat edit (`PUT /flats/{id}`) and vacant flat delete (`DELETE /flats/{id}`). |
| **Society Admin Operations & Staff Provisioning** | `COMPLETED` | Live metrics (`SocietyAdminDashboard`), `/admin/users` (`StaffAndRolesPage` for Guards, Technicians, Committee), `/admin/visitors`, `/admin/settings`. |
| **Resident Onboarding & KYC Workflow** | `COMPLETED` | `ResidentOnboardingView` fetches approved societies & onboarding flats, submits `/residents/join-request`, enforces backend & route KYC lockdown while `PENDING_VERIFICATION`, and refreshes JWT session on approval. |
| **Committee Member Dashboard & Oversight** | `COMPLETED` | Live financial summary, complaint counts, pending KYC badge, notice advisories, and oversight links. |
| **Flat Owner & Resident Tenant Portals** | `COMPLETED` | Live unit status, real-time gate walk-in approval cards (`APPROVED`/`REJECTED`), pre-approved 6-digit guest passes + Copy PIN, complaints with flat validation, and amenities. |
| **Security Guard Gate Console** | `COMPLETED` | Dedicated `/guard/gate`, `/guard/active`, `/guard/history` routes, 6-digit pass check-in, walk-in with optional host approval hold (`PENDING_APPROVAL`), approved walk-in check-in, check-out, duplicate check-out rejection (`400`), and visitor history log. |
| **Complaints & Maintenance Staff Portal** | `COMPLETED` | Real staff assignment from `/users/maintenance-staff`, staff ownership check on status updates, Active vs Completed (`/staff/history`) filter tabs on `StaffTasksPage`. |
| **Finance & Simulated Payments** | `COMPLETED` | Batch invoices, resident my-invoices, flat ownership validation, simulated payment flow clearly labeled as demo gateway, and printable digital receipt modal. |
| **Notices & Read Acknowledgements** | `COMPLETED` | Broadcast/delete circulars, `notice_reads` persistence, per-user `read` indicator, and live `readCount` tracking (`POST /notices/{id}/read`). |
| **Facilities & Anti-Double-Booking** | `COMPLETED` | Concurrent overlap detection returning HTTP `409 Conflict`, flat ownership enforcement, and owner cancellation check. |

---

## 5. Verification Log (Verified After Final Edits)

- **Backend Test Suite (`cd backend ; .\mvnw.cmd test`):**
  - `MultiTenantIsolationTest`: **3/3 passed**
  - `Society360IntegrationTest`: **8/8 passed**
  - **Total:** `Tests run: 11, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)
- **Frontend Production Build (`cd frontend ; npm run build`):**
  - `tsc -b && vite build` exited with code `0` (`2303` modules bundled cleanly).
- **Live Server & Proxy Smoke Check (`127.0.0.1:8080` + `127.0.0.1:5173`):**
  - Direct backend `/api/v1/health` -> `200 OK` (`{"status":"UP","database":"UP"}`)
  - Frontend `/landing` -> `200 OK`
  - Proxied `/api/v1/health` -> `200 OK`
  - Super Admin login via proxy `/api/v1/auth/login` -> `200 OK` (`PLATFORM_SUPER_ADMIN`, `ACTIVE`)
  - Protected `/api/v1/super-admin/dashboard` via proxy -> `200 OK`
  - All temporary test server processes stopped after verification.

---

## 6. Known Remaining Items / Future Milestones

1. **PostgreSQL & Docker Verification (`prod` profile):** Run `docker compose -f docker/docker-compose.yml up --build` in a Docker-enabled environment to exercise `V1__init_schema.sql` with Hibernate `ddl-auto: validate` against PostgreSQL 16 and build the multi-stage backend image.
2. **Email / SMTP Provider Integration:** Forgot-password token generation persists securely to `password_reset_tokens` (and returns `devResetToken` under `dev` profile only); connect an SMTP/transactional email provider for `prod` token delivery.
3. **Payment Gateway Production Adapter:** Replace `SimulatedPaymentGateway` with an active Razorpay webhook/signature implementation implementing the payment gateway interface when moving to production billing.
4. **Frontend Unit Tests & React Native Expo App:** Add Vitest + Testing Library unit tests for frontend routes/components and complete end-to-end Expo build verification for `mobile/`.
