ALTER TABLE products
    ADD INDEX idx_product_seller (seller_id),
    ADD INDEX idx_product_cat_status (category_id, status);

ALTER TABLE notifications
    ADD INDEX idx_notification_user_unread (user_id, is_read, created_at DESC);

ALTER TABLE reviews
    ADD INDEX idx_review_prod_created (product_id, created_at DESC),
    ADD INDEX idx_review_user_created (user_id, created_at DESC);

ALTER TABLE orders
    ADD INDEX idx_order_user_created (user_id, created_at DESC),
    ADD INDEX idx_order_status_created (status, created_at DESC);

ALTER TABLE product_image
    ADD INDEX idx_product_image_order (product_id, display_order ASC);

ALTER TABLE audit_logs
    ADD INDEX idx_audit_entity_id (entity, entity_id);