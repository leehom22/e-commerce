-- Products have an owning seller account; hard deletion is restricted until ownership is reassigned.
ALTER TABLE products
    ADD CONSTRAINT fk_products_seller
        FOREIGN KEY (seller_id) REFERENCES user_account (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT;
