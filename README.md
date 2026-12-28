# Society360 — Multi-Tenant Residential Society Management Platform

<div align="center">

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.3-brightgreen.svg?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21%20LTS-ED8B00.svg?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![React](https://img.shields.io/badge/React-18-61DAFB.svg?logo=react&logoColor=black)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6.svg?logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-3.4-38B2AC.svg?logo=tailwind-css&logoColor=white)](https://tailwindcss.com/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1.svg?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg?logo=docker&logoColor=white)](https://www.docker.com/)
[![Build Status](https://img.shields.io/badge/Tests-Passing%20(100%25)-brightgreen.svg)]()
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

<p align="center">
  <strong>"One Platform. Every Society. Smarter Living."</strong>
</p>

<p align="center">
  A production-style, multi-tenant Software-as-a-Service (SaaS) platform built to digitize, govern, and streamline residential housing society operations. Designed according to academic and enterprise software engineering principles derived from the research paper <em>"A Multi-Tenant Digital Platform for Residential Society Management"</em>.
</p>

</div>

---

## 🎬 Live Full-HD Product Demo (02:15)

<p align="center">
  <a href="https://github.com/ronnieee10x/socity360/releases/download/v1.0.0-demo/society360-live-demo.mp4">
    <img src="./docs/screenshots/society360-live-demo-preview.gif" alt="Society360 Live Full-HD Product Demo Preview — Click to Watch or Download MP4" width="100%"/>
  </a>
</p>

<p align="center">
  <b>Click the preview above or use the links below to watch/download the full 1080p walkthrough (<code>1920x1080</code> H.264 MP4, 11.6 MB, 02:15)</b><br/>
  <a href="https://github.com/ronnieee10x/socity360/releases/download/v1.0.0-demo/society360-live-demo.mp4"><b>▶️ Watch / Download Full-HD MP4</b></a>
  &nbsp;&bull;&nbsp;
  <a href="https://github.com/ronnieee10x/socity360/releases/tag/v1.0.0-demo"><b>📦 View GitHub Release (<code>v1.0.0-demo</code>)</b></a>
</p>

<details>
<summary><b>📑 Demo Chapters & Feature Walkthrough Timestamps</b></summary>

| Timestamp | Role / Area | Feature Demonstrated |
| :--- | :--- | :--- |
| `00:00` | **Public SaaS** | Landing Page Tour (`/landing`) |
| `00:17` | **Society Admin** | Overview & Operational Analytics |
| `00:29` | **Society Admin** | Property Setup & Resident KYC Approval |
| `00:39` | **Society Admin** | Billing & Batch Invoice Generation |
| `00:45` | **Flat Owner** | Dashboard & Pre-Approved 6-Digit Guest Pass (`890190`) |
| `00:59` | **Flat Owner** | Maintenance Dues Payment & Digital Receipt |
| `01:07` | **Flat Owner** | Smart Amenity Booking (`Tennis Court 1`) |
| `01:13` | **Flat Owner** | Submit Maintenance Complaint |
| `01:23` | **Security Guard** | 6-Digit Pass Verification & Walk-In Entry |
| `01:40` | **Admin & Staff** | Admin Triage & Maintenance Staff Resolution |
| `02:04` | **Committee Member** | Collections & Complaints Oversight |

</details>

---

## 📸 Live Application Showcase

<table align="center" width="100%">
  <tr>
    <td width="50%" align="center">
      <img src="./docs/screenshots/01-landing-page.png" alt="Public SaaS Landing Page" width="100%"/>
      <br/><b>🌐 Public SaaS Marketing Landing Page</b>
    </td>
    <td width="50%" align="center">
      <img src="./docs/screenshots/02-login-register.png" alt="Authentication Portal" width="100%"/>
      <br/><b>🔐 Centralized Role-Based Sign In Portal</b>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="./docs/screenshots/03-super-admin-dashboard.png" alt="Super Admin Dashboard" width="100%"/>
      <br/><b>👑 Platform Super Admin Governance & Society Reviews</b>
    </td>
    <td width="50%" align="center">
      <img src="./docs/screenshots/04-society-admin-dashboard.png" alt="Society Admin Workspace" width="100%"/>
      <br/><b>🏢 Society Administrator Operations Workspace</b>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="./docs/screenshots/05-property-tree.png" alt="5-Tier Property Hierarchy" width="100%"/>
      <br/><b>🏛️ 5-Tier Property Management (Buildings, Wings, Flats)</b>
    </td>
    <td width="50%" align="center">
      <img src="./docs/screenshots/06-resident-dashboard.png" alt="Resident Owner Invoices" width="100%"/>
      <br/><b>🏠 Resident Portal — Maintenance Bills & Dues</b>
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center">
      <img src="./docs/screenshots/07-security-console.png" alt="Security Guard Gate Console" width="100%"/>
      <br/><b>🛡️ Security Guard Perimeter Gate Console (6-Digit OTP Verification & Active Roster)</b>
    </td>
  </tr>
</table>

---

## 1. Project Overview

### What is Society360?
**Society360** is an enterprise-grade web application engineered to manage multi-building housing complexes, gated communities, and residential societies. Instead of deploying separate websites for each housing society, Society360 hosts multiple independent societies on a single, shared infrastructure with strict logical data isolation between them.

> **What is Multi-Tenancy?**  
> Multi-tenancy is an architecture where multiple customer organizations (called "tenants" or societies) share the exact same software application and database, while strict digital barriers ensure that no society can ever view or touch another society's data.

### The Problem It Solves
Traditional residential society management is chaotic and fragmented:
- **Paper registers at security gates:** Lost visitor entries, long wait times, and illegible handwriting.
- **Messy WhatsApp groups:** Important maintenance notices get lost in everyday chatter, and arguments break out.
- **Manual maintenance collection:** Collecting checks, tracking unpaid dues in Excel spreadsheets, and handing out paper receipts.
- **Unresolved complaints:** Residents report water leaks or broken elevators, but nobody knows who is working on it or when it will be fixed.
- **Double-booked facilities:** Two residents show up to use the clubhouse or banquet hall at the exact same hour.

**Society360 replaces all of that with a clean, unified digital hub.**

---

### The 7 Tailored User Roles
Everyone in a residential community has different responsibilities. Society360 gives each person a tailored dashboard matching their exact role:

| # | Role Name | Primary Users | Key Responsibilities & Capabilities |
|:---:|---|---|---|
| **1** | `PLATFORM_SUPER_ADMIN` | Platform Owners & Operators | Reviews and approves new society registration requests, views system-wide statistics, and monitors security audit logs. |
| **2** | `SOCIETY_ADMIN` | Society President or Office Manager | Adds buildings and flats, verifies new resident accounts, creates maintenance invoices, and assigns complaints to staff. |
| **3** | `COMMITTEE_MEMBER` | Elected Board / Committee Members | Views financial reports, audits resident KYC applications, and posts official society-wide announcements. |
| **4** | `FLAT_OWNER` | Landlords & Homeowners | Views ownership records, pays monthly maintenance dues, generates 6-digit visitor passes, and books community amenities. |
| **5** | `TENANT` | Renters living in the flat | Pre-approves incoming guests/deliveries, submits maintenance complaints, views notice boards, and books amenities. |
| **6** | `SECURITY_GUARD` | Main Gate Security Staff | Verifies 6-digit guest pass codes, logs walk-in visitors/couriers, tracks active visitors, and logs checkout timestamps. |
| **7** | `MAINTENANCE_STAFF` | Electricians, Plumbers, Handymen | Views assigned repair tickets, updates job progress (`ASSIGNED` $\to$ `IN_PROGRESS` $\to$ `RESOLVED`), and logs resolution notes. |

---

## 2. Key Features & Innovations

1. **Strict Multi-Tenant Logical Isolation:**
   - Society tenancy is derived exclusively from cryptographically signed server-side JWT claims (`society_id`).
   - The platform enforces **Zero Trust in client-supplied tenant identifiers**: any client header or payload attempting to manipulate `society_id` is discarded.
   - Repository-level scoping ensures all database queries automatically filter by the authenticated user's `society_id`.

2. **Perimeter Security & 6-Digit Gate Pass Verification:**
   - Residents generate unique 6-digit numerical pass codes for guests, cabs, and couriers.
   - Security guards verify codes at the gate with instant feedback, reducing entrance wait times to seconds.
   - Real-time active visitor roster with stay duration tracking on checkout.

3. **Anti-Double-Booking Concurrency Engine:**
   - Amenities (Clubhouse, Banquet Hall, Sports Courts) utilize timestamp interval collision detection:
     $$\max(Start_A, Start_B) < \min(End_A, End_B)$$
   - Overlapping reservation attempts are automatically rejected with a clean `HTTP 409 Conflict` error.

4. **Payment Gateway Abstraction (Anti-Corruption Layer):**
   - Clean architectural interface (`PaymentGateway`) decoupling business logic from third-party payment processors.
   - Bundled with `SimulatedPaymentGateway` that generates verifiable bank transaction references (`TXN-...`) and instant cryptographic digital receipts.

5. **SLA-Driven Maintenance Dispatch:**
   - Residents submit tickets with categories, priority flags, and photo URLs.
   - Admins and Committee Members dispatch work orders directly to assigned maintenance staff.
   - Transparent progression states (`SUBMITTED` $\to$ `ASSIGNED` $\to$ `IN_PROGRESS` $\to$ `RESOLVED`) with mandatory technician resolution notes.

6. **Society Notice Bulletins & Emergency Alerts:**
   - Committee broadcast circulars with priority tags (`NORMAL`, `HIGH`, `URGENT`).
   - High-priority emergencies display a prominent alert banner on all resident dashboards.

---

## 3. Tech Stack (What & Why)

| Technology | Layer | What it is used for in Society360 | Why we chose it (in simple words) |
|---|---|---|---|
| **Java 21 (LTS)** | Backend | The core programming language powering the server. | Fast, type-safe, rock-solid, and supported by long-term industry standards. |
| **Spring Boot 3.3.3** | Backend | The primary backend framework handling web servers, controllers, and services. | Eliminates boilerplate setup, starts up quickly, and provides built-in enterprise features. |
| **Spring Security 6** | Backend | Protects every API endpoint, manages login sessions, and checks user roles. | Provides bank-grade security and blocks unauthorized requests before they touch our database. |
| **Spring Data JPA & Hibernate** | Backend | Talks to the database without writing raw SQL strings for every basic query. | Automatically translates Java classes into database tables (ORM) and speeds up development. |
| **JJWT (io.jsonwebtoken)** | Backend | Creates, signs, and decodes secure digital login badges (JSON Web Tokens). | Allows stateless login so the server does not need to store millions of sessions in memory. |
| **PostgreSQL 16** | Database | The main relational database for production data storage. | Highly reliable, supports ACID transactions, handles complex relationships, and scales gracefully. |
| **H2 In-Memory Database** | Database | Lightweight database that runs in RAM during local development. | Allows teammates to clone and run the backend immediately without installing PostgreSQL first. |
| **Springdoc OpenAPI (Swagger)** | Backend | Generates interactive API documentation at `/swagger-ui.html`. | Lets teammates view and test all 35+ backend REST API routes directly in their browser. |
| **React 18** | Frontend | The user interface library that builds dynamic web pages. | Allows modular, reusable component architecture with fast virtual-DOM updates. |
| **Vite 5** | Frontend | The build tool and local development server for the React app. | Extremely fast hot-reloading (updates your browser instantly when you save a file). |
| **TypeScript 5** | Frontend | Adds strict type checking to JavaScript code. | Catches spelling mistakes and bugs in code before running the browser, making teamwork seamless. |
| **Tailwind CSS 3.4** | Frontend | Utility-first CSS styling framework. | Enables rapid UI development and responsive design directly in component markup. |
| **Axios** | Frontend | HTTP client that sends network requests to the backend API. | Built-in request interceptors make it effortless to attach the user's JWT login token to every outgoing call. |
| **TanStack React Query** | Frontend | Manages fetching, caching, and auto-refreshing server data on the frontend. | Prevents duplicate network calls, provides loading states, and keeps dashboard data synchronized. |
| **React Hook Form + Zod** | Frontend | Form handling and input validation. | Ensures users cannot submit forms with missing fields or invalid email formats before sending data. |
| **Lucide React** | Frontend | Clean and modern SVG icon set. | Provides lightweight, consistent icons across navigation bars, cards, and action buttons. |
| **Recharts** | Frontend | Charting library for graphs and visual analytics. | Renders clean visual charts for society admin revenue, occupancy percentages, and complaint metrics. |
| **Docker & Docker Compose** | DevOps | Packages the database, backend, and frontend into portable containers. | Ensures the entire project runs identically on every computer with just one terminal command. |
| **Maven Wrapper (`mvnw`)** | Tooling | Java dependency and build management tool. | Bundles the exact right version of Maven so teammates don't need manual Maven installation. |

---

## 4. How Everything Connects (Architecture Walkthrough)

```mermaid
flowchart TD
    User["👤 Resident / Frontline User (React 18 UI)"] -->|"1. HTTP Request with Bearer JWT"| Axios["Frontend Axios Client (api.ts)"]
    Axios -->|"2. POST /api/v1/..."| SpringSec["Spring Security & JwtAuthenticationFilter"]
    SpringSec -->|"3. Validate Token Signature"| TenantFilter["TenantContextFilter"]
    TenantFilter -->|"4. Store society_id safely"| ThreadLocal["TenantContextHolder (ThreadLocal)"]
    ThreadLocal -->|"5. Forward request"| Controller["REST Controller"]
    Controller -->|"6. Run business validation"| Service["Domain Service Layer"]
    Service -->|"7. Tenant-aware query"| Repository["Spring Data JPA Repository"]
    Repository -->|"8. SELECT/INSERT WHERE society_id = :id"| Database[("Database (PostgreSQL 16 / H2)")]
    Database -->|"9. Isolated records returned"| Service
    Service -->|"10. Formatted DTO response"| Controller
    Controller -->|"11. JSON Response (HTTP 200 OK)"| User
```

### The 5 Simple Steps:
1. **Frontend Action:** A user clicks a button on the React page. The Axios client automatically takes the user's saved JWT login token and attaches it to the request header (`Authorization: Bearer <token>`).
2. **Security Check (Spring Security):** The backend receives the request. `JwtAuthenticationFilter` verifies the token signature, checks `type=access`, confirms the user account and society workspace are both `ACTIVE`, and limits `PENDING_VERIFICATION` onboarding tokens strictly to `/api/v1/auth/me` and `/api/v1/residents/join-request` (plus flat lookup) until KYC approval.
3. **Tenant Isolation (Multi-Tenancy Guard):** `TenantContextFilter` extracts the user's `society_id` from the secure token and stores it in `TenantContextHolder`.
   > **What is ThreadLocal?**  
   > `ThreadLocal` is a secure memory pocket in Java that keeps variables isolated to the specific thread handling that user's request, guaranteeing that one user's data can never accidentally mix into another user's request.
4. **Business Logic (Service Layer):** The controller passes the data to the service layer. The service performs checks—such as ensuring no other resident booked that exact facility at that exact time.
5. **Database Execution & Safe Return:** The repository executes the query, strictly including the `society_id`. The database returns the matching record, which flows back to the frontend as a clean JSON response.

---

## 5. Quick Start (Run Locally)

You can run Society360 on any computer using either **Option A (One-Command Docker Setup)** or **Option B (Manual Dev Setup with In-Memory H2)**.

### Prerequisites
Make sure you have installed on your computer:
- **Java 21 LTS** (`java -version`)
- **Node.js 18+ & npm** (`node -v` and `npm -v`)
- **Docker Desktop** (Optional, for running full containerized stack)

---

### Option A: Fastest One-Command Startup (Docker Compose)

Start the entire distributed platform (PostgreSQL 16 database + Spring Boot backend + React frontend) with a single command:

```bash
# 1. Clone the repository
git clone https://github.com/your-username/society360.git
cd society360

# 2. Start all services via Docker Compose
docker-compose -f docker/docker-compose.yml up --build
```

- **Frontend Web Application:** `http://localhost:3000`
- **Backend REST API:** `http://localhost:8080`
- **Interactive Swagger Docs:** `http://localhost:8080/swagger-ui.html`
- **PostgreSQL 16 Database:** `localhost:5432` (`society360_db` / `society360_user` / `society360_password`)

To stop all running containers:
```bash
docker-compose -f docker/docker-compose.yml down
```

---

### Option B: Manual Local Development (Zero-Config In-Memory H2)

This mode requires **no database setup**. The backend automatically boots an in-memory database with the default Super Admin account pre-configured.

#### 1. Setup Environment Variables
```bash
# Copy the template to .env
cp .env.example .env

# Generate a secure 48-byte Base64 JWT secret and export / place in .env as JWT_SECRET
openssl rand -base64 48
```
> **Important:** `JWT_SECRET` must be set as a standard Base64 string that decodes to **at least 32 bytes (256 bits)**. Backend startup will fail if it is missing, invalid Base64, or shorter than 32 bytes.

#### 2. Start the Java Spring Boot Backend
Open a terminal in the project root:
```bash
cd backend

# On Windows PowerShell / Command Prompt:
.\mvnw.cmd spring-boot:run

# On Linux / macOS:
chmod +x ./mvnw
./mvnw spring-boot:run
```
- **Backend API Base:** `http://localhost:8080`
- **Interactive Swagger API Docs:** `http://localhost:8080/swagger-ui.html`
- **H2 Web Console:** `http://localhost:8080/h2-console`  
  *(JDBC URL: `jdbc:h2:mem:society360`, Username: `sa`, Password: leave blank)*

#### 3. Start the React Frontend
Open a **second** terminal window in the project root:
```bash
cd frontend

# Install node dependencies (first time only)
npm install

# Start Vite local development server
npm run dev
```
- **Web Application URL:** `http://localhost:3000`

---

### Initial Platform Super Admin Bootstrap

When starting on a fresh database, configure `SUPERADMIN_EMAIL` and `SUPERADMIN_PASSWORD` in `.env` (or environment variables). Outside the `dev` profile, backend startup **fails** if `SUPERADMIN_PASSWORD` is unset.

| Field | Value / Env Variable | Notes |
|---|---|---|
| **Login URL** | `http://localhost:3000/login` | Sign in here |
| **Email** | `SUPERADMIN_EMAIL` (default `superadmin@society360.com`) | Global Platform Operator |
| **Initial Password** | `SUPERADMIN_PASSWORD` (no default password) | Must be changed immediately on first login (`must_change_password`) |
| **Role** | `PLATFORM_SUPER_ADMIN` | Approve new societies, governance & telemetry |

#### Complete Real-World Onboarding Workflow:
1. **Configure & Bootstrap:** Set `JWT_SECRET` and `SUPERADMIN_PASSWORD` in your environment before launching.
2. **Apply for a Society:** Go to `http://localhost:3000/register-society` and submit a society onboarding application.
3. **Super Admin Approval:** Sign in with your configured Super Admin credentials (complete the mandatory first-login password change if prompted), open **Society Applications**, and click **Approve**.
4. **Workspace Provisioned:** The society workspace is created, and the Society Admin can now log in to add wings, flats, and staff.
5. **Resident Sign Up & KYC:** Residents register at `http://localhost:3000/register` and submit their flat join request. Once verified by the admin or committee member, their flat dashboard is unlocked!

---

### Running Automated Test Suite

To verify tenant isolation and anti-double-booking concurrency control:

```bash
cd backend

# On Windows:
.\mvnw.cmd test

# On Linux / macOS:
./mvnw test
```

#### Verified Test Cases:
1. `testTenantContextLifecycle`: Validates `ThreadLocal` thread-safety, setting, retrieval, and guaranteed clean teardown without context contamination.
2. `testCrossTenantFlatIsolation`: Confirms that queries executed under Society A's scope strictly return Society A's records and **never leak any data belonging to Society B**.
3. `testAntiDoubleBookingOverlapDetection`: Proves that overlapping facility booking requests for the same time window trigger collision detection and throw `DoubleBookingException` (`HTTP 409 Conflict`).

---

## 6. Monorepo Directory Layout

```
BMS/
├── .env.example                   # Environment variables configuration template
├── README.md                      # Project documentation and showcase guide
├── docker/
│   └── docker-compose.yml         # Multi-container orchestration (PostgreSQL, Backend, Frontend)
│
├── database/
│   └── migrations/
│       └── V1__init_schema.sql    # 17 Relational tables, indexes, and foreign keys
│
├── backend/                       # Java 21 Spring Boot REST Application
│   ├── src/main/java/com/society360/
│   │   ├── config/                # SecurityConfig, CorsConfig, SuperAdminBootstrapDataLoader
│   │   ├── controller/            # 11 REST Controllers (Auth, Society, Property, Finance, etc.)
│   │   ├── domain/                # 17 JPA Entities (Society, UserAccount, Flat, Invoice, etc.)
│   │   ├── dto/                   # Request / Response Data Transfer Objects
│   │   ├── exception/             # Centralized GlobalExceptionHandler
│   │   ├── repository/            # Tenant-aware Spring Data JPA Repositories
│   │   ├── security/              # TenantContextHolder, TenantContextFilter, JwtTokenProvider
│   │   └── service/               # Domain Services & SimulatedPaymentGateway
│   ├── src/test/java/             # Automated Multi-Tenant Isolation & Concurrency Tests
│   ├── pom.xml                    # Maven dependencies (Spring Boot 3.3.3, Java 21)
│   ├── mvnw.cmd & mvnw            # Cross-platform Maven Wrappers
│   └── Dockerfile                 # Multi-stage Eclipse Temurin JRE container
│
├── frontend/                      # React 18 + TypeScript + Vite + Tailwind CSS SPA
│   ├── src/
│   │   ├── components/            # Reusable UI components (Navbar, Sidebar, MetricCard)
│   │   ├── context/               # AuthContext managing user login state & JWT tokens
│   │   ├── pages/                 # Full web screens grouped by user role
│   │   │   ├── public/            # LandingPage, SocietyRegistrationPage
│   │   │   ├── auth/              # LoginPage, RegisterPage
│   │   │   ├── superadmin/        # SuperAdminDashboard, SocietyApplications, AuditLogs
│   │   │   ├── admin/             # PropertyManagement, ResidentVerification, Finance, Analytics
│   │   │   ├── resident/          # Invoices, Pre-Approve Visitors, Complaints
│   │   │   ├── guard/             # Security Guard Gate Console
│   │   │   ├── staff/             # Maintenance Technician Work Order Board
│   │   │   ├── facilities/        # Amenity slot booking with anti-double-booking guard
│   │   │   └── notices/           # Society broadcast bulletin board
│   │   ├── routes/                # ProtectedRoute checking user role permissions
│   │   ├── services/api.ts        # Central Axios client targeting /api/v1/...
│   │   └── types/index.ts         # TypeScript interfaces for entities & DTOs
│   ├── package.json               # Dependencies & scripts
│   ├── vite.config.ts             # Vite development server configuration
│   └── Dockerfile & nginx.conf    # Production Nginx container configuration
│
└── docs/                          # Comprehensive technical blueprints and viva guides
    ├── USER_MANUAL.md             # Complete step-by-step end-user guide for 5 operational roles
    ├── 01_PRODUCT_REQUIREMENTS_DOCUMENT.md
    ├── 02_SYSTEM_ARCHITECTURE.md
    ├── 03_DATABASE_ERD_AND_SCHEMA.md
    ├── 04_ROLE_BASED_ACCESS_CONTROL_MATRIX.md
    ├── 05_API_DEVELOPMENT_PLAN.md
    ├── 06_IMPLEMENTATION_ROADMAP.md
    ├── SOCIETY360_MASTER_TECHNICAL_BLUEPRINT.md
    ├── VIVA_AND_EVALUATION_GUIDE.md
    └── screenshots/               # Application screenshot repository
```

---

## 7. Documentation & User Manuals

For in-depth operational guides and academic viva preparation, refer to the documents in [`docs/`](docs/):

| Document | Link | Summary |
|---|---|---|
| **📖 End-User Operations Manual** | [docs/USER_MANUAL.md](docs/USER_MANUAL.md) | **Step-by-step user manual** for Committee Members, Flat Owners, Tenants, Security Guards, and Maintenance Staff. |
| **🎓 Viva & Evaluation Guide** | [docs/VIVA_AND_EVALUATION_GUIDE.md](docs/VIVA_AND_EVALUATION_GUIDE.md) | 15 deep-dive viva questions & answers, live demo walkthrough script, and defense cheat-sheet. |
| **🏛️ Master Technical Blueprint** | [docs/SOCIETY360_MASTER_TECHNICAL_BLUEPRINT.md](docs/SOCIETY360_MASTER_TECHNICAL_BLUEPRINT.md) | Comprehensive engineering blueprint covering multi-tenancy, cybersecurity, and concurrency controls. |
| **📋 Product Requirements (PRD)** | [docs/01_PRODUCT_REQUIREMENTS_DOCUMENT.md](docs/01_PRODUCT_REQUIREMENTS_DOCUMENT.md) | Functional and non-functional product specifications and real-world requirements. |
| **🏗️ System Architecture** | [docs/02_SYSTEM_ARCHITECTURE.md](docs/02_SYSTEM_ARCHITECTURE.md) | Architectural tiers, security filters, and data flow diagrams. |
| **💾 Database ERD & Schema** | [docs/03_DATABASE_ERD_AND_SCHEMA.md](docs/03_DATABASE_ERD_AND_SCHEMA.md) | 17 relational database tables, foreign keys, indexes, and entity-relationship models. |
| **🔐 RBAC Permission Matrix** | [docs/04_ROLE_BASED_ACCESS_CONTROL_MATRIX.md](docs/04_ROLE_BASED_ACCESS_CONTROL_MATRIX.md) | Complete 7-role granular permission grid for all endpoints and modules. |
| **📡 REST API Development Plan** | [docs/05_API_DEVELOPMENT_PLAN.md](docs/05_API_DEVELOPMENT_PLAN.md) | 35+ REST API endpoint specifications with request payloads and response bodies. |
| **🗺️ Implementation Roadmap** | [docs/06_IMPLEMENTATION_ROADMAP.md](docs/06_IMPLEMENTATION_ROADMAP.md) | Development milestones, deliverables, and architecture phases. |

---

## 8. Team & Contributors

This project was developed by the engineering team below. Feel free to connect with us!

| Contributor | Role & Specialization | GitHub Profile |
|:---:|:---:|:---:|
| **Rohan Sonwane** | Project Lead, Full-Stack Architect, Backend & Cybersecurity | [@ronnieee10x](https://github.com/ronnieee10x) |
| **Mrunmayee Jadhav** | Team Lead, Full-Stack Architecture, UI/UX Design, Integration & Cybersecurity | [@mrunmayee2113](https://github.com/mrunmayee2113) |
| **Saksham Kale** | Requirement Gathering & Research | [@SakshamKale](https://github.com/SakshamKale) |
| **Samiksha Nagrale** | Technical Documentation & Report |[@samikshanagrale2724](https://github.com/samikshanagrale2724) |
| **Sneha Chakure** | Backend Lead, Manual Testing & Bug Reporting | [@snehaa08x](https://github.com/snehaa08x) |
| **Anjali Bandare** | Frontend & UI/UX| [@aanjali04!](https://github.com/aanjali04!) |

---

## 9. License & Acknowledgments

- **License:** This project is licensed under the [MIT License](LICENSE).
- **Academic Foundation:** Derived from the research paper *"A Multi-Tenant Digital Platform for Residential Society Management"*.
- **Technologies:** Built with Java 21, Spring Boot 3, React 18, Vite, TypeScript, Tailwind CSS, PostgreSQL 16, and Docker.

---

<p align="center">
  <strong>Society360 — One Platform. Every Society. Smarter Living.</strong>
</p>Contributed by Mrunmayee Jadhav.
