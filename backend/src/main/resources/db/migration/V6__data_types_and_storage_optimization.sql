-- 1. Optimize weight precision
ALTER TABLE product_variants
    MODIFY COLUMN weight DECIMAL(10,3) NULL,
    MODIFY COLUMN status VARCHAR(30) NOT NULL;

-- 2. Optimize status size
ALTER TABLE products
    MODIFY COLUMN status VARCHAR(30) NOT NULL,
    MODIFY COLUMN created_at DATETIME NOT NULL,
    MODIFY COLUMN updated_at DATETIME NOT NULL;

-- 3. Optimize timestamps across high-volume tables
ALTER TABLE inventory
    MODIFY COLUMN updated_at DATETIME NOT NULL;

ALTER TABLE orders
    MODIFY COLUMN created_at DATETIME NOT NULL,
    MODIFY COLUMN updated_at DATETIME NOT NULL;

ALTER TABLE payments
    MODIFY COLUMN paid_at DATETIME NULL;

ALTER TABLE shipments
    MODIFY COLUMN shipped_at DATETIME NULL,
    MODIFY COLUMN delivered_at DATETIME NULL;

ALTER TABLE notifications
    MODIFY COLUMN created_at DATETIME NOT NULL;

ALTER TABLE reviews
    MODIFY COLUMN created_at DATETIME NOT NULL,
    MODIFY COLUMN updated_at DATETIME NOT NULL;

ALTER TABLE user_account
    MODIFY COLUMN created_at DATETIME NULL,
    MODIFY COLUMN updated_at DATETIME NULL;