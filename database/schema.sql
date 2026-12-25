-- =====================================================================
-- AutoCare Pro — Vehicle Service Center Management System
-- Complete MySQL 8 Database Schema (21 Normalized Tables)
-- Generated to match all JPA @Entity classes in com.vehicle.servicecenter.entity
-- =====================================================================

CREATE DATABASE IF NOT EXISTS vehicle_service_center
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE vehicle_service_center;

-- 1. roles
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    description VARCHAR(150),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_roles_name UNIQUE (name)
) ENGINE=InnoDB;

-- 2. users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    last_login_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id),
    INDEX idx_users_email (email),
    INDEX idx_users_status (status)
) ENGINE=InnoDB;

-- 3. customers
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_code VARCHAR(30) NOT NULL,
    user_id BIGINT NOT NULL,
    address VARCHAR(300),
    city VARCHAR(80),
    state VARCHAR(80),
    pincode VARCHAR(15),
    registration_date DATE NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_customers_user UNIQUE (user_id),
    CONSTRAINT uk_customers_code UNIQUE (customer_code),
    CONSTRAINT fk_customers_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_customers_city (city),
    INDEX idx_customers_reg_date (registration_date)
) ENGINE=InnoDB;

-- 4. mechanics
CREATE TABLE IF NOT EXISTS mechanics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mechanic_code VARCHAR(30) NOT NULL,
    user_id BIGINT NOT NULL,
    address VARCHAR(300),
    specialization VARCHAR(100) NOT NULL,
    experience_years INT NOT NULL DEFAULT 0,
    availability_status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    salary DECIMAL(12, 2) DEFAULT 0.00,
    joining_date DATE NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_mechanics_user UNIQUE (user_id),
    CONSTRAINT uk_mechanics_code UNIQUE (mechanic_code),
    CONSTRAINT fk_mechanics_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_mechanics_availability (availability_status),
    INDEX idx_mechanics_specialization (specialization)
) ENGINE=InnoDB;

-- 5. service_categories
CREATE TABLE IF NOT EXISTS service_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(300),
    base_price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    estimated_hours DECIMAL(5, 2) DEFAULT 2.00,
    active BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_service_categories_name UNIQUE (name)
) ENGINE=InnoDB;

-- 6. vehicles
CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    registration_number VARCHAR(30) NOT NULL,
    brand VARCHAR(60) NOT NULL,
    model VARCHAR(80) NOT NULL,
    manufacturing_year INT NOT NULL,
    vehicle_type VARCHAR(30) NOT NULL,
    fuel_type VARCHAR(20) NOT NULL,
    color VARCHAR(40),
    current_mileage INT NOT NULL DEFAULT 0,
    chassis_number VARCHAR(60),
    service_interval_km INT DEFAULT 10000,
    service_interval_months INT DEFAULT 6,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_vehicles_reg_no UNIQUE (registration_number),
    CONSTRAINT fk_vehicles_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    INDEX idx_vehicles_customer (customer_id),
    INDEX idx_vehicles_reg_no (registration_number)
) ENGINE=InnoDB;

-- 7. suppliers
CREATE TABLE IF NOT EXISTS suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(150),
    address VARCHAR(300),
    gstin VARCHAR(30),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_suppliers_email UNIQUE (email)
) ENGINE=InnoDB;

-- 8. spare_parts
CREATE TABLE IF NOT EXISTS spare_parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    part_code VARCHAR(30) NOT NULL,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description VARCHAR(400),
    manufacturer VARCHAR(100),
    supplier_id BIGINT,
    purchase_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    selling_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    available_quantity INT NOT NULL DEFAULT 0,
    min_stock_level INT NOT NULL DEFAULT 5,
    version BIGINT DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_spare_parts_sku UNIQUE (part_code),
    CONSTRAINT fk_spare_parts_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    INDEX idx_spare_parts_category (category),
    INDEX idx_spare_parts_name (name)
) ENGINE=InnoDB;

-- 9. inventory_transactions
CREATE TABLE IF NOT EXISTS inventory_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    spare_part_id BIGINT NOT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    quantity_change INT NOT NULL,
    stock_after INT NOT NULL,
    unit_price DECIMAL(12, 2) DEFAULT 0.00,
    reference_code VARCHAR(60),
    remarks VARCHAR(300),
    performed_by_user_id BIGINT,
    transaction_date DATETIME(6) NOT NULL,
    CONSTRAINT fk_inv_tx_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id),
    CONSTRAINT fk_inv_tx_user FOREIGN KEY (performed_by_user_id) REFERENCES users(id),
    INDEX idx_inv_tx_part (spare_part_id),
    INDEX idx_inv_tx_type (transaction_type),
    INDEX idx_inv_tx_date (transaction_date)
) ENGINE=InnoDB;

-- 10. appointments
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_code VARCHAR(30) NOT NULL,
    customer_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    service_category_id BIGINT NOT NULL,
    assigned_mechanic_id BIGINT,
    appointment_date DATE NOT NULL,
    time_slot VARCHAR(30) NOT NULL,
    problem_description TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    admin_remarks VARCHAR(500),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_appointments_code UNIQUE (appointment_code),
    CONSTRAINT fk_appointments_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_appointments_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    CONSTRAINT fk_appointments_category FOREIGN KEY (service_category_id) REFERENCES service_categories(id),
    CONSTRAINT fk_appointments_mechanic FOREIGN KEY (assigned_mechanic_id) REFERENCES mechanics(id),
    INDEX idx_appointments_date (appointment_date),
    INDEX idx_appointments_status (status),
    INDEX idx_appointments_customer (customer_id),
    INDEX idx_appointments_vehicle (vehicle_id)
) ENGINE=InnoDB;

-- 11. service_jobs
CREATE TABLE IF NOT EXISTS service_jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_code VARCHAR(30) NOT NULL,
    appointment_id BIGINT,
    customer_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    mechanic_id BIGINT,
    service_category_id BIGINT NOT NULL,
    problem_description TEXT NOT NULL,
    inspection_details TEXT,
    repair_details TEXT,
    estimated_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    labor_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    actual_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    current_stage VARCHAR(35) NOT NULL DEFAULT 'VEHICLE_RECEIVED',
    odometer_reading INT,
    service_start_date DATE NOT NULL,
    expected_completion_date DATE,
    actual_completion_date DATE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_service_jobs_code UNIQUE (service_code),
    CONSTRAINT uk_service_jobs_appointment UNIQUE (appointment_id),
    CONSTRAINT fk_service_jobs_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(id),
    CONSTRAINT fk_service_jobs_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_service_jobs_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    CONSTRAINT fk_service_jobs_mechanic FOREIGN KEY (mechanic_id) REFERENCES mechanics(id),
    CONSTRAINT fk_service_jobs_category FOREIGN KEY (service_category_id) REFERENCES service_categories(id),
    INDEX idx_service_jobs_stage (current_stage),
    INDEX idx_service_jobs_customer (customer_id),
    INDEX idx_service_jobs_vehicle (vehicle_id),
    INDEX idx_service_jobs_mechanic (mechanic_id),
    INDEX idx_service_jobs_start_date (service_start_date)
) ENGINE=InnoDB;

-- 12. service_status_history
CREATE TABLE IF NOT EXISTS service_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_job_id BIGINT NOT NULL,
    stage VARCHAR(35) NOT NULL,
    notes TEXT,
    updated_by_user_id BIGINT,
    changed_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_status_history_job FOREIGN KEY (service_job_id) REFERENCES service_jobs(id),
    CONSTRAINT fk_status_history_user FOREIGN KEY (updated_by_user_id) REFERENCES users(id),
    INDEX idx_status_history_job (service_job_id),
    INDEX idx_status_history_time (changed_at)
) ENGINE=InnoDB;

-- 13. service_parts
CREATE TABLE IF NOT EXISTS service_parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_job_id BIGINT NOT NULL,
    spare_part_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    total_price DECIMAL(12, 2) NOT NULL,
    stock_deducted BIT(1) NOT NULL DEFAULT b'1',
    added_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_service_parts_job_part UNIQUE (service_job_id, spare_part_id),
    CONSTRAINT fk_service_parts_job FOREIGN KEY (service_job_id) REFERENCES service_jobs(id),
    CONSTRAINT fk_service_parts_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id),
    INDEX idx_service_parts_job (service_job_id),
    INDEX idx_service_parts_part (spare_part_id)
) ENGINE=InnoDB;

-- 14. invoices
CREATE TABLE IF NOT EXISTS invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(35) NOT NULL,
    service_job_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    invoice_date DATE NOT NULL,
    due_date DATE,
    labor_charges DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    spare_parts_charges DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    additional_charges DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    subtotal DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    discount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    taxable_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    gst_rate DECIMAL(5, 2) NOT NULL DEFAULT 18.00,
    gst_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    grand_total DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    paid_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    payment_status VARCHAR(25) NOT NULL DEFAULT 'UNPAID',
    customer_gstin VARCHAR(30),
    notes VARCHAR(500),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_invoices_number UNIQUE (invoice_number),
    CONSTRAINT uk_invoices_job UNIQUE (service_job_id),
    CONSTRAINT fk_invoices_job FOREIGN KEY (service_job_id) REFERENCES service_jobs(id),
    CONSTRAINT fk_invoices_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_invoices_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    INDEX idx_invoices_customer (customer_id),
    INDEX idx_invoices_date (invoice_date),
    INDEX idx_invoices_status (payment_status)
) ENGINE=InnoDB;

-- 15. invoice_items
CREATE TABLE IF NOT EXISTS invoice_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    item_type VARCHAR(30) NOT NULL,
    description VARCHAR(250) NOT NULL,
    hsn_sac_code VARCHAR(20),
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_invoice_items_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    INDEX idx_invoice_items_invoice (invoice_id)
) ENGINE=InnoDB;

-- 16. payments
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_reference VARCHAR(40) NOT NULL,
    invoice_id BIGINT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    payment_method VARCHAR(25) NOT NULL,
    transaction_id VARCHAR(80),
    refund BIT(1) NOT NULL DEFAULT b'0',
    notes VARCHAR(300),
    recorded_by_user_id BIGINT,
    payment_date DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_payments_reference UNIQUE (payment_reference),
    CONSTRAINT fk_payments_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    CONSTRAINT fk_payments_user FOREIGN KEY (recorded_by_user_id) REFERENCES users(id),
    INDEX idx_payments_invoice (invoice_id),
    INDEX idx_payments_date (payment_date)
) ENGINE=InnoDB;

-- 17. service_reminders
CREATE TABLE IF NOT EXISTS service_reminders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    last_service_date DATE,
    next_service_date DATE NOT NULL,
    recommended_mileage INT,
    interval_months INT DEFAULT 6,
    interval_km INT DEFAULT 10000,
    title VARCHAR(150) NOT NULL,
    message VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'UPCOMING',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_reminders_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_reminders_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    INDEX idx_reminders_customer (customer_id),
    INDEX idx_reminders_vehicle (vehicle_id),
    INDEX idx_reminders_due_date (next_service_date),
    INDEX idx_reminders_status (status)
) ENGINE=InnoDB;

-- 18. notifications
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(35) NOT NULL DEFAULT 'GENERAL',
    title VARCHAR(150) NOT NULL,
    message VARCHAR(600) NOT NULL,
    reference_url VARCHAR(250),
    is_read BIT(1) NOT NULL DEFAULT b'0',
    email_sent BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_notifications_user (user_id),
    INDEX idx_notifications_read (is_read)
) ENGINE=InnoDB;

-- 19. app_settings
CREATE TABLE IF NOT EXISTS app_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(80) NOT NULL,
    setting_value VARCHAR(1000),
    description VARCHAR(250),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_app_settings_key UNIQUE (setting_key)
) ENGINE=InnoDB;

-- 20. customer_reviews
CREATE TABLE IF NOT EXISTS customer_reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    reviewer_name VARCHAR(120) NOT NULL,
    vehicle_model VARCHAR(120),
    service_category_id BIGINT,
    rating INT NOT NULL DEFAULT 5,
    title VARCHAR(150) NOT NULL,
    comment TEXT NOT NULL,
    verified BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_reviews_category FOREIGN KEY (service_category_id) REFERENCES service_categories(id),
    INDEX idx_reviews_rating (rating),
    INDEX idx_reviews_category (service_category_id)
) ENGINE=InnoDB;

-- 21. service_contractors
CREATE TABLE IF NOT EXISTS service_contractors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(140) NOT NULL,
    contact_person VARCHAR(120) NOT NULL,
    specialty VARCHAR(100) NOT NULL,
    phone VARCHAR(25) NOT NULL,
    email VARCHAR(150),
    city VARCHAR(80) NOT NULL,
    experience_years INT NOT NULL DEFAULT 1,
    rating DECIMAL(3, 1) DEFAULT 4.5,
    completed_jobs INT NOT NULL DEFAULT 0,
    rate_note VARCHAR(100),
    description VARCHAR(500),
    availability_status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    verified BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_contractors_specialty (specialty),
    INDEX idx_contractors_city (city)
) ENGINE=InnoDB;
