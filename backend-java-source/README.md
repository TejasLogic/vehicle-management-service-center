# AutoCare Pro — Standalone Backend & SQL Export Guide

This folder (`backend-java-source/`) stores an organized standalone copy of the **entire Java Spring Boot 3 backend** (`132` `.java` files + `pom.xml` + `application.properties`), paired with the complete **MySQL 8 SQL scripts** inside `../database/`.

> **Note:** The active runnable Maven application continues to use `src/main/java/com/vehicle/servicecenter/` and `src/main/resources/` so nothing in the working application is broken.

---

## Folder Structure

### 1. Backend Java Source (`backend-java-source/`)
- `VehicleServiceCenterApplication.java` — Main Spring Boot entry point (`@EnableScheduling`)
- `pom.xml` — Maven dependencies (Spring Boot 3.4.3, Security, JPA, Validation, MySQL 8, H2, OpenPDF, Commons CSV)
- `application.properties` — MySQL 8 + environment-variable configuration
- `config/` — `SecurityConfig`, `GlobalModelAdvice`, `DataInitializer`
- `controller/` — 19 MVC & REST controllers (`ApiController`, `ReviewController`, `ContractorController`, `BillingController`, `InventoryController`, etc.)
- `dto/` — Validated Request/Response DTOs
- `entity/` — **21 JPA Entities** (+ `BaseEntity`) matching every SQL table
- `enums/` — Domain enums (roles, stages, statuses, payment methods, notification types)
- `exception/` — Custom exceptions + `@ControllerAdvice` (`GlobalExceptionHandler`)
- `repository/` — 21 Spring Data JPA repositories
- `security/` — `CustomUserDetails`, `CustomUserDetailsService`, `RoleBasedAuthSuccessHandler`, `SecurityService`
- `service/` & `service/impl/` — Service interfaces and `@Transactional` business logic implementations
- `util/` — `InvoicePdfGenerator`, `CsvExporter`, `ReferenceCodeGenerator`

### 2. MySQL 8 Database Files (`database/`)
- [`../database/schema.sql`](../database/schema.sql) — Creates `vehicle_service_center` and all **21 normalized tables** with PKs, FKs, unique constraints, and indexes.
- [`../database/seed_data.sql`](../database/seed_data.sql) — Inserts all existing sample data entries (3 roles, 6 users with real BCrypt password hashes, 2 mechanics, 3 customers, 6 service categories, 5 vehicles, 3 suppliers, 10 spare parts, 10 inventory transactions, 6 appointments, 6 service jobs, 10 service parts, status history, 4 GST invoices, 13 invoice items, 4 payments, 3 reminders, 4 notifications, 8 app settings, 8 realistic reviews averaging `4.3/5.0`, and 6 specialist contractors).
- [`../database/verify_data.sql`](../database/verify_data.sql) — Row-count, financial summary, low-stock alert, and average-rating verification queries.

---

## Importing into MySQL Workbench

1. Open **MySQL Workbench** and connect to your local MySQL 8 server.
2. Run **`database/schema.sql`** (`Ctrl + Shift + Enter`) to create the database and all 21 tables.
3. Run **`database/seed_data.sql`** to insert all sample data entries (with real BCrypt hashes).
4. Run **`database/verify_data.sql`** to verify all row counts and totals.

### Demo Login Credentials (in `seed_data.sql`)
| Role | Email | Password |
| :--- | :--- | :--- |
| Admin | `admin@autocare.com` | `Admin@123` |
| Mechanic | `vikram@autocare.com` | `Mechanic@123` |
| Mechanic | `suresh@autocare.com` | `Mechanic@123` |
| Customer | `arjun@example.com` | `Customer@123` |
| Customer | `priya@example.com` | `Customer@123` |
| Customer | `karthik@example.com` | `Customer@123` |
