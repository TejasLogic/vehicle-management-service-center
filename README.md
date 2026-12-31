# AutoCare Pro — Vehicle Service Center Management System

A complete, database-driven, role-based **Vehicle Service Center Management System** built with **Spring Boot 3**, **Spring Security**, **Spring Data JPA / Hibernate**, **MySQL 8**, **Thymeleaf**, **Bootstrap 5**, **Chart.js**, **Font Awesome**, and **OpenPDF**.

---

## Features Overview

- **Authentication & Role-Based Access Control (Spring Security + BCrypt)**
  - Three distinct roles: `ADMIN`, `MECHANIC`, and `CUSTOMER`
  - Protected routes, ownership enforcement, CSRF protection for forms, secure session management
- **Admin Dashboard**
  - 10 live database-backed KPIs (Customers, Vehicles, Mechanics, Today's & Pending Appointments, Under Service, Completed, Total Revenue, Pending Payments, Low Stock Alerts)
  - 5 interactive **Chart.js** charts (Monthly Revenue, Weekly Service Volume, Service Categories, Appointment Status, Most Popular Services)
  - Recent Activity tables (Customers, Appointments, Completed Services, Invoices)
- **Customer & Vehicle Management**
  - Full CRUD, search, pagination, city/status filters, duplicate registration number prevention, multiple vehicles per customer, complete service history
- **Online Appointment Booking**
  - Slot capacity limits, unavailable holiday date blocking, past-date rejection, duplicate vehicle/date/slot conflict prevention, approve/reject/reschedule/cancel, one-click convert to Service Job
- **8-Stage Vehicle Service Management & Live Tracking**
  - Stages: `VEHICLE_RECEIVED` → `INITIAL_INSPECTION` → `PROBLEM_DIAGNOSED` → `REPAIR_IN_PROGRESS` → `SPARE_PARTS_REPLACEMENT` → `QUALITY_CHECK` → `READY_FOR_DELIVERY` → `DELIVERED`
  - Timestamped status history, mechanic inspection & repair notes, live customer tracking page with auto-polling (`/api/tracking/{serviceCode}`) every 15 seconds
- **Mechanic Management & Dashboard**
  - Specialization, experience, availability, salary (admin-only), workload tracking, dedicated mechanic workspace
- **Spare Parts & Inventory Management**
  - Suppliers, SKU tracking, atomic transactional stock deduction on service issue, no double deduction on part edits, stock return on removal, optimistic locking (`@Version`), low-stock alerts, full transaction ledger
- **Billing, Indian GST Invoices & Payments**
  - Automatic calculations: `Subtotal → Discount → Taxable Amount → CGST/SGST → Grand Total`
  - Configurable GST rate & company GSTIN in System Settings
  - Partial/Full payments, refunds, print-ready view, and downloadable **PDF Tax Invoices** (OpenPDF)
- **Service Reminders & Notifications**
  - Automatic post-service maintenance reminders (interval months & km), daily scheduled reminder processor
  - Optional SMTP email (`JavaMailSender`) with honest fallback to in-app inbox notifications when SMTP is not configured
- **Reports & Analytics**
  - Daily/Weekly/Monthly/Yearly Revenue, Pending Payments, Services, Appointments, Mechanic Performance, Inventory, Customers, Vehicles
  - Date range & category filters + **CSV Export** for every report

---

## Demo Login Credentials (Development Mode)

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@autocare.com` | `Admin@123` |
| **Mechanic** | `vikram@autocare.com` | `Mechanic@123` |
| **Mechanic** | `suresh@autocare.com` | `Mechanic@123` |
| **Customer** | `arjun@example.com` | `Customer@123` |
| **Customer** | `priya@example.com` | `Customer@123` |
| **Customer** | `karthik@example.com` | `Customer@123` |

Demo data is initialized automatically only when `app.demo-data.enabled=true` **and** the database has zero users. Existing data is never overwritten.

---

## Tech Stack & Compatibility

- **Java**: Configured for Java 17 (`<java.version>17</java.version>`) so it builds and runs seamlessly on both **Java 17** and **Java 21**.
- **Spring Boot**: `3.4.3`
- **Database**: **MySQL 8** (default profile) — optional `h2` profile included for zero-config local evaluation.
- **Frontend**: Thymeleaf, Bootstrap 5.3, Font Awesome 6.5, Chart.js 4.4

---

## MySQL 8 Setup

1. Ensure MySQL 8 is running on `localhost:3306`.
2. Create the database (or let `createDatabaseIfNotExist=true` create it automatically):
   ```sql
   SOURCE database/schema.sql;
   ```
3. Set environment variables (never commit real passwords):
   ```powershell
   $env:DB_URL = "jdbc:mysql://localhost:3306/vehicle_service_center?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "your_mysql_password"
   ```

### Optional Email (SMTP) Configuration
```powershell
$env:APP_MAIL_ENABLED = "true"
$env:MAIL_HOST = "smtp.gmail.com"
$env:MAIL_PORT = "587"
$env:MAIL_USERNAME = "your_email@gmail.com"
$env:MAIL_PASSWORD = "your_app_password"
```
When left unconfigured, notifications are safely stored in the in-app inbox without claiming emails were sent.

---

## Running the Application

### Option 1: Using MySQL 8 (Default)
```bash
mvn spring-boot:run
```

### Option 2: Quick Local Run with File-Backed H2 (No MySQL password needed)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Open **http://localhost:8080** in your browser.

### Running Tests
```bash
mvn test
```

### IntelliJ IDEA / Eclipse
1. Open the folder as a Maven project (`pom.xml`).
2. Wait for Maven dependency sync.
3. Run `VehicleServiceCenterApplication.java` (with `DB_PASSWORD` set as an environment variable, or VM option `-Dspring.profiles.active=h2` for local testing).

---

## REST API Endpoints (Authenticated)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/dashboard/stats` | `ADMIN` | Live dashboard KPIs and chart datasets |
| `GET` | `/api/tracking/{serviceCode}` | Owner / Assigned Mechanic / Admin | Live tracking JSON for polling |
| `GET` | `/api/notifications/unread-count` | Authenticated | Unread notification counter |
| `GET` | `/api/vehicles` | Authenticated | Vehicles (filtered by owner for customers) |
| `GET` | `/api/inventory/parts` | `ADMIN`, `MECHANIC` | Spare parts stock list |
| `GET` | `/api/invoices` | `ADMIN`, Customer (own) | Invoices summary list |
| `GET` | `/invoices/{id}/pdf` | `ADMIN`, Customer (own) | Download GST tax invoice PDF |
| `GET` | `/reports/export?type=...` | `ADMIN` | Download report CSV |

---

## Project Structure

```
src/main/java/com/vehicle/servicecenter
├── config/          # SecurityConfig, GlobalModelAdvice, DataInitializer
├── controller/      # MVC Web Controllers + REST ApiController
├── dto/             # Validated Form & Response DTOs
├── entity/          # 19 JPA Entities (normalized relational schema)
├── enums/           # Domain Enums (roles, stages, statuses, methods)
├── exception/       # Custom Exceptions + @ControllerAdvice handler
├── repository/      # Spring Data JPA Repositories
├── security/        # CustomUserDetails, AuthSuccessHandler, Ownership Service
├── service/         # Service Interfaces
│   └── impl/        # Transactional Business Logic Implementations
└── util/            # PDF Generator, CSV Exporter, Reference Code Generator
```


## Live deployment

- **Live website:** https://autocare-pro-cvavebugpa-as.a.run.app
- **Public tracking demo codes:** `SRV-2601-102`, `SRV-2601-101`, `SRV-2601-104`
- **Source repository:** https://github.com/TejasLogic/vehicle-management-service-center

> Demo login credentials are intentionally not published in this repository. Use credentials supplied through the project team’s approved channel. Never reuse or expose production passwords in source control.

## Quick start (local development)

Requirements: Java 17+ and Maven 3.9+.

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Then open http://localhost:8080. For MySQL, configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as environment variables before starting the application.
