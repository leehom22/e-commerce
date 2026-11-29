ALTER TABLE user_account
    MODIFY email VARCHAR(255) NOT NULL,
    ADD CONSTRAINT uk_user_account_email UNIQUE (email);

ALTER TABLE inventory
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0,
    ADD CONSTRAINT chk_inventory_stock_non_negative CHECK (stock_quantity >= 0),
    ADD CONSTRAINT chk_inventory_reserved_non_negative CHECK (reserved_quantity >= 0),
    ADD CONSTRAINT chk_inventory_stock_ge_reserved CHECK (stock_quantity >= reserved_quantity);

CREATE TABLE coupon_redemptions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    coupon_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    redeemed_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_coupon_user UNIQUE (coupon_id, user_id),
    CONSTRAINT fk_coupon_redemption_coupon FOREIGN KEY (coupon_id) REFERENCES coupons (id),
    CONSTRAINT fk_coupon_redemption_user FOREIGN KEY (user_id) REFERENCES user_account (id),
    CONSTRAINT fk_coupon_redemption_order FOREIGN KEY (order_id) REFERENCES orders (id)
);