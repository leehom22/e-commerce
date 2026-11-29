ALTER TABLE order_items
    ADD COLUMN product_name VARCHAR(255) NOT NULL,
    ADD COLUMN variant_name VARCHAR(255) NULL,
    ADD COLUMN sku VARCHAR(255) NOT NULL,
    ADD COLUMN image_url VARCHAR(1000) NULL,
    ADD COLUMN seller_id BIGINT NOT NULL,
    ADD INDEX idx_order_items_seller (seller_id, order_id);

ALTER TABLE orders
    ADD COLUMN receiver_name VARCHAR(255) NOT NULL,
    ADD COLUMN phone VARCHAR(20) NOT NULL,
    ADD COLUMN address_line1 VARCHAR(255) NOT NULL,
    ADD COLUMN address_line2 VARCHAR(255) NULL,
    ADD COLUMN city VARCHAR(100) NOT NULL,
    ADD COLUMN postcode VARCHAR(20) NOT NULL;

ALTER TABLE categories
    ADD COLUMN parent_id BIGINT NULL,
    ADD COLUMN slug VARCHAR(120) NOT NULL,
    ADD CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES categories (category_id),
    ADD CONSTRAINT uk_category_slug UNIQUE (slug);