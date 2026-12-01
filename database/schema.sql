CREATE DATABASE IF NOT EXISTS freshmart_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE freshmart_db;

-- Administrator accounts
CREATE TABLE IF NOT EXISTS admins (
                                      admin_id VARCHAR(20) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    ) ENGINE=InnoDB;

-- Customer accounts
CREATE TABLE IF NOT EXISTS customers (
                                         customer_id VARCHAR(20) PRIMARY KEY,
    nic VARCHAR(12) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    contact_number VARCHAR(15) NOT NULL,
    delivery_address VARCHAR(250) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    ) ENGINE=InnoDB;

-- Product categories and billing rules
CREATE TABLE IF NOT EXISTS categories (
                                          category_id VARCHAR(30) PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL UNIQUE,
    delivery_fee DECIMAL(12,2) NOT NULL,
    minimum_order_value DECIMAL(12,2) NOT NULL,
    discount_rate DECIMAL(5,4) NOT NULL,
    tax_rate DECIMAL(5,4) NOT NULL,

    CHECK (delivery_fee >= 0),
    CHECK (minimum_order_value >= 0),
    CHECK (discount_rate BETWEEN 0 AND 1),
    CHECK (tax_rate BETWEEN 0 AND 1)
    ) ENGINE=InnoDB;

-- Product and inventory details
CREATE TABLE IF NOT EXISTS products (
                                        product_id VARCHAR(20) PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category_id VARCHAR(30) NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,

    stock_status VARCHAR(20)
    GENERATED ALWAYS AS (
                            CASE
                            WHEN stock_quantity = 0 THEN 'OUT_OF_STOCK'
                            WHEN stock_quantity <= 5 THEN 'LOW_STOCK'
                            ELSE 'IN_STOCK'
                            END
                        ) STORED,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (category_id)
    REFERENCES categories(category_id),

    CHECK (unit_price > 0),
    CHECK (stock_quantity >= 0),

    INDEX idx_product_name (product_name),
    INDEX idx_product_category (category_id)
    ) ENGINE=InnoDB;

-- Customer orders and original customer details
CREATE TABLE IF NOT EXISTS orders (
                                      order_id VARCHAR(20) PRIMARY KEY,
    customer_id VARCHAR(20) NOT NULL,

    customer_nic VARCHAR(12) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_contact VARCHAR(15) NOT NULL,
    customer_address VARCHAR(250) NOT NULL,
    customer_email VARCHAR(254) NOT NULL,

    order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delivery_date DATE NOT NULL,

    delivery_time_slot ENUM(
                               'MORNING',
                               'MIDDAY',
                               'AFTERNOON',
                               'EVENING'
                           ) NOT NULL,

    order_status ENUM(
                         'PENDING',
                         'CONFIRMED',
                         'PREPARING',
                         'OUT_FOR_DELIVERY',
                         'DELIVERED',
                         'CANCELLED'
                     ) NOT NULL DEFAULT 'PENDING',

    product_total DECIMAL(15,2) NOT NULL,
    discount DECIMAL(15,2) NOT NULL DEFAULT 0,
    delivery_fee DECIMAL(15,2) NOT NULL,
    tax DECIMAL(15,2) NOT NULL,
    final_amount DECIMAL(15,2) NOT NULL,

    FOREIGN KEY (customer_id)
    REFERENCES customers(customer_id),

    CHECK (delivery_date > DATE(order_date)),
    CHECK (product_total > 0),
    CHECK (discount >= 0),
    CHECK (discount <= product_total),
    CHECK (delivery_fee >= 0),
    CHECK (tax >= 0),
    CHECK (final_amount >= 0),
    CHECK (
              final_amount =
              product_total - discount + delivery_fee + tax
          ),

    INDEX idx_order_customer_date (customer_id, order_date),
    INDEX idx_order_status (order_status)
    ) ENGINE=InnoDB;

-- Preserve original ordered product details
CREATE TABLE IF NOT EXISTS order_items (
                                           order_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                           order_id VARCHAR(20) NOT NULL,
    product_id VARCHAR(20) NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    category_id VARCHAR(30) NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    quantity INT NOT NULL,

    subtotal DECIMAL(23,2)
    GENERATED ALWAYS AS (
                            unit_price * quantity
                        ) STORED,

    FOREIGN KEY (order_id)
    REFERENCES orders(order_id),

    FOREIGN KEY (product_id)
    REFERENCES products(product_id),

    FOREIGN KEY (category_id)
    REFERENCES categories(category_id),

    UNIQUE (order_id, product_id),

    CHECK (unit_price > 0),
    CHECK (quantity > 0)
    ) ENGINE=InnoDB;

-- Invoice records
CREATE TABLE IF NOT EXISTS invoices (
                                        invoice_id VARCHAR(20) PRIMARY KEY,
    order_id VARCHAR(20) NOT NULL UNIQUE,
    issued_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (order_id)
    REFERENCES orders(order_id)
    ) ENGINE=InnoDB;

-- Insert the four product categories
INSERT INTO categories (
    category_id,
    category_name,
    delivery_fee,
    minimum_order_value,
    discount_rate,
    tax_rate
)
VALUES
    ('VEGETABLES', 'Vegetables',
     300.00, 2000.00, 0.05, 0.05),

    ('FRUITS', 'Fruits',
     350.00, 2500.00, 0.05, 0.05),

    ('DAIRY', 'Dairy',
     400.00, 3000.00, 0.08, 0.08),

    ('HOUSEHOLD_ESSENTIALS', 'Household Essentials',
     500.00, 4000.00, 0.10, 0.10)

    ON DUPLICATE KEY UPDATE
                         category_name = VALUES(category_name),
                         delivery_fee = VALUES(delivery_fee),
                         minimum_order_value = VALUES(minimum_order_value),
                         discount_rate = VALUES(discount_rate),
                         tax_rate = VALUES(tax_rate);

-- Maintain unique record ID sequences
CREATE TABLE IF NOT EXISTS id_sequences (
                                            sequence_name VARCHAR(20) PRIMARY KEY,
    `last_value` BIGINT NOT NULL DEFAULT 0,

    CHECK (`last_value` >= 0)
    ) ENGINE=InnoDB;

INSERT IGNORE INTO id_sequences (
    sequence_name,
    `last_value`
)
VALUES
    ('ADMIN', 0),
    ('CUSTOMER', 0),
    ('PRODUCT', 0),
    ('ORDER', 0),
    ('INVOICE', 0);
