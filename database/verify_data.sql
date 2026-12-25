-- =====================================================================
-- AutoCare Pro — Quick Database Verification Queries (MySQL Workbench)
-- =====================================================================

USE vehicle_service_center;

-- 1. Row count check across all 21 tables
SELECT 'roles' AS table_name, COUNT(*) AS row_count FROM roles
UNION ALL SELECT 'users', COUNT(*) FROM users
UNION ALL SELECT 'customers', COUNT(*) FROM customers
UNION ALL SELECT 'mechanics', COUNT(*) FROM mechanics
UNION ALL SELECT 'service_categories', COUNT(*) FROM service_categories
UNION ALL SELECT 'vehicles', COUNT(*) FROM vehicles
UNION ALL SELECT 'suppliers', COUNT(*) FROM suppliers
UNION ALL SELECT 'spare_parts', COUNT(*) FROM spare_parts
UNION ALL SELECT 'inventory_transactions', COUNT(*) FROM inventory_transactions
UNION ALL SELECT 'appointments', COUNT(*) FROM appointments
UNION ALL SELECT 'service_jobs', COUNT(*) FROM service_jobs
UNION ALL SELECT 'service_status_history', COUNT(*) FROM service_status_history
UNION ALL SELECT 'service_parts', COUNT(*) FROM service_parts
UNION ALL SELECT 'invoices', COUNT(*) FROM invoices
UNION ALL SELECT 'invoice_items', COUNT(*) FROM invoice_items
UNION ALL SELECT 'payments', COUNT(*) FROM payments
UNION ALL SELECT 'service_reminders', COUNT(*) FROM service_reminders
UNION ALL SELECT 'notifications', COUNT(*) FROM notifications
UNION ALL SELECT 'app_settings', COUNT(*) FROM app_settings
UNION ALL SELECT 'customer_reviews', COUNT(*) FROM customer_reviews
UNION ALL SELECT 'service_contractors', COUNT(*) FROM service_contractors;

-- 2. Financial summary
SELECT
    SUM(grand_total) AS total_billed_inr,
    SUM(paid_amount) AS total_collected_inr,
    SUM(grand_total - paid_amount) AS pending_dues_inr,
    SUM(gst_amount) AS total_gst_inr
FROM invoices
WHERE payment_status <> 'REFUNDED';

-- 3. Low-stock spare parts alert list
SELECT part_code, name, available_quantity, min_stock_level
FROM spare_parts
WHERE available_quantity <= min_stock_level
ORDER BY available_quantity ASC;

-- 4. Average customer rating & distribution
SELECT
    ROUND(AVG(rating), 1) AS average_rating,
    COUNT(*) AS total_reviews
FROM customer_reviews;
