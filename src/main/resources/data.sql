-- ============================================================
-- Seed Data  (INSERT IGNORE = safe to re-run)
-- Passwords are intentionally set to a placeholder hash here.
-- The DatabaseInitializer bean re-encodes them with BCryptPasswordEncoder
-- on every startup so the plaintext passwords below always work.
-- Admin password  : admin123
-- Rahim password  : rahim123
-- Ahona password  : ahona123
-- ============================================================

-- Admin user (placeholder hash — overwritten by DatabaseInitializer at boot)
INSERT IGNORE INTO `customer` (name, phone, address, email, password, role)
VALUES ('Admin User', '01712345678', 'Dhaka, Bangladesh', 'admin@fruitsstore.com',
        'PLACEHOLDER', 'ADMIN');

-- Sample customer accounts (placeholder — overwritten at boot)
INSERT IGNORE INTO `customer` (name, phone, address, email, password, role)
VALUES ('Rahim Ahmed', '01812345678', 'Mirpur-10, Dhaka, Bangladesh', 'rahim@gmail.com',
        'PLACEHOLDER', 'CUSTOMER');

INSERT IGNORE INTO `customer` (name, phone, address, email, password, role)
VALUES ('Ahona Begum', '01912345678', 'Gulshan-2, Dhaka, Bangladesh', 'ahona@gmail.com',
        'PLACEHOLDER', 'CUSTOMER');

-- Fruit catalogue
INSERT IGNORE INTO `fruit` (name, available_quantity, unit_price) VALUES ('Red Apple',     150,  45.50);
INSERT IGNORE INTO `fruit` (name, available_quantity, unit_price) VALUES ('Yellow Banana', 200,  12.00);
INSERT IGNORE INTO `fruit` (name, available_quantity, unit_price) VALUES ('Mango',          80,  85.00);
INSERT IGNORE INTO `fruit` (name, available_quantity, unit_price) VALUES ('Orange',        120,  60.00);
INSERT IGNORE INTO `fruit` (name, available_quantity, unit_price) VALUES ('Green Grapes',   50, 120.00);
INSERT IGNORE INTO `fruit` (name, available_quantity, unit_price) VALUES ('Watermelon',     30, 200.00);
INSERT IGNORE INTO `fruit` (name, available_quantity, unit_price) VALUES ('Papaya',         90,  35.00);
INSERT IGNORE INTO `fruit` (name, available_quantity, unit_price) VALUES ('Pineapple',      40,  75.00);
