# Database Architecture

> Database architecture documentation for the Shopee e-commerce backend.
>
> Repository: [leehom22/e-commerce](https://github.com/leehom22/e-commerce)
> Branch inspected: `main`
> Backend: Spring Boot, Spring Data JPA, Hibernate and Flyway
> Database: MySQL

## 1. Architecture Overview

The database is organized into the following business domains:

| Domain | Tables | Responsibility |
|---|---|---|
| Identity and access control | `user_account`, `user_profile`, `user_address`, `role`, `permission`, `user_role`, `role_permission`, `refresh_token` | User accounts, profiles, addresses, authentication and RBAC |
| Product catalogue | `categories`, `products`, `product_variants`, `product_image` | Product information, categories, SKUs and images |
| Inventory | `inventory` | Stock and reserved quantities |
| Shopping | `cart`, `cart_item`, `wishlist` | Shopping carts and saved products |
| Sales and fulfilment | `orders`, `order_items`, `payments`, `shipments` | Order processing, payments and delivery |
| Promotions | `coupons`, `coupon_redemptions` | Discounts and coupon usage |
| Seller onboarding | `seller_application` | Seller application and approval |
| Engagement | `reviews`, `notifications` | Customer reviews and notifications |
| Auditing | `audit_logs` | System activity and audit records |

### 1.1 Database conventions

- Primary keys generally use Java `Long` and MySQL `BIGINT AUTO_INCREMENT`.
- Monetary values use Java `BigDecimal` and MySQL `DECIMAL`.
- Date-only values use Java `LocalDate` and SQL `DATE`.
- Date-time values use Java `LocalDateTime` and SQL `DATETIME` or `DATETIME(6)`.
- Boolean values use Java `Boolean` or `boolean` and SQL `BIT`.
- Most enums use `@Enumerated(EnumType.STRING)`.
- `ShipmentStatus` currently uses the default JPA ordinal mapping.
- Many-to-many relationships are implemented using explicit join entities.
- Optimistic locking is implemented through `@Version` in inventory and seller applications.

## 2. Entity and Table Documentation

The SQL types below reflect the final intended schema after applying Flyway migrations V1–V6.

### 2.1 Identity and Access Control

See [2.1 Identity and Access Control](ARCH_identity_access_control.md).

### 2.2 Product Catalogue and Inventory

See [2.2 Product Catalogue and Inventory](ARCH_product_inventory.md).

### 2.3 Shopping

See [2.3 Shopping](ARCH_shopping.md).

### 2.4 Sales, Orders and Fulfilment

See [2.4 Sales, Orders and Fulfilment](ARCH_sales_orders_fulfilment.md).

### 2.5 Promotions and Coupons

See [2.5 Promotions and Coupons](ARCH_promotions_coupons.md).

### 2.6 Seller Onboarding

See [2.6 Seller Onboarding](ARCH_seller_onboarding.md).

### 2.7 Engagement and Auditing

See [2.7 Engagement and Auditing](ARCH_engagement_auditing.md).

## 3. Database Relationship Summary

| Parent Table | Child Table | Relationship | Foreign Key |
|---|---|---|---|
| `user_account` | `user_profile` | One-to-one | `user_profile.user_id` |
| `user_profile` | `user_address` | One-to-many | `user_address.user_profile_id` |
| `user_account` | `user_role` | One-to-many | `user_role.user_id` |
| `role` | `user_role` | One-to-many | `user_role.role_id` |
| `role` | `role_permission` | One-to-many | `role_permission.role_id` |
| `permission` | `role_permission` | One-to-many | `role_permission.permission_id` |
| `user_account` | `refresh_token` | One-to-many | `refresh_token.user_id` |
| `categories` | `categories` | Self-referencing | `categories.parent_id` |
| `categories` | `products` | One-to-many | `products.category_id` |
| `user_account` | `products` | One-to-many (optional seller) | `products.seller_id` |
| `products` | `product_variants` | One-to-many | `product_variants.product_id` |
| `products` | `product_image` | One-to-many | `product_image.product_id` |
| `product_variants` | `inventory` | One-to-one | `inventory.variant_id` |
| `user_account` | `cart` | One-to-one | `cart.user_id` |
| `cart` | `cart_item` | One-to-many | `cart_item.cart_id` |
| `product_variants` | `cart_item` | One-to-many | `cart_item.variant_id` |
| `user_account` | `wishlist` | One-to-many | `wishlist.user_id` |
| `product_variants` | `wishlist` | One-to-many | `wishlist.variant_id` |
| `user_account` | `orders` | One-to-many | `orders.user_id` |
| `user_address` | `orders` | One-to-many | `orders.address_id` |
| `coupons` | `orders` | One-to-many | `orders.coupon_id` |
| `orders` | `order_items` | One-to-many | `order_items.order_id` |
| `product_variants` | `order_items` | One-to-many | `order_items.variant_id` |
| `orders` | `payments` | One-to-many | `payments.order_id` |
| `orders` | `shipments` | One-to-many | `shipments.order_id` |
| `coupons` | `coupon_redemptions` | One-to-many | `coupon_redemptions.coupon_id` |
| `user_account` | `coupon_redemptions` | One-to-many | `coupon_redemptions.user_id` |
| `orders` | `coupon_redemptions` | One-to-many | `coupon_redemptions.order_id` |
| `user_account` | `seller_application` | One-to-many | `seller_application.applicant_user_id` |
| `user_account` | `seller_application` | One-to-many | `seller_application.reviewed_by_user_id` |
| `user_account` | `reviews` | One-to-many | `reviews.user_id` |
| `products` | `reviews` | One-to-many | `reviews.product_id` |
| `user_account` | `notifications` | One-to-many | `notifications.user_id` |

## 4. ER Diagram

```mermaid
erDiagram
    USER_ACCOUNT ||--|| USER_PROFILE : has
    USER_PROFILE ||--o{ USER_ADDRESS : stores

    USER_ACCOUNT ||--o{ USER_ROLE : assigned
    ROLE ||--o{ USER_ROLE : grants
    ROLE ||--o{ ROLE_PERMISSION : includes
    PERMISSION ||--o{ ROLE_PERMISSION : assigned
    USER_ACCOUNT ||--o{ REFRESH_TOKEN : owns

    CATEGORY ||--o{ CATEGORY : parent_of
    CATEGORY ||--o{ PRODUCT : classifies
    PRODUCT ||--o{ PRODUCT_VARIANT : has
    PRODUCT ||--o{ PRODUCT_IMAGE : displays
    PRODUCT_VARIANT ||--|| INVENTORY : has

    USER_ACCOUNT ||--|| CART : owns
    CART ||--o{ CART_ITEM : contains
    PRODUCT_VARIANT ||--o{ CART_ITEM : selected

    USER_ACCOUNT ||--o{ WISHLIST : saves
    PRODUCT_VARIANT ||--o{ WISHLIST : saved_as

    USER_ACCOUNT ||--o{ ORDERS : places
    USER_ADDRESS ||--o{ ORDERS : delivery_reference
    COUPON o|--o{ ORDERS : applied

    ORDERS ||--o{ ORDER_ITEMS : contains
    PRODUCT_VARIANT ||--o{ ORDER_ITEMS : purchased
    ORDERS ||--o{ PAYMENTS : payment_records
    ORDERS ||--o{ SHIPMENTS : fulfilment_records

    COUPON ||--o{ COUPON_REDEMPTIONS : redeemed
    USER_ACCOUNT ||--o{ COUPON_REDEMPTIONS : redeems
    ORDERS ||--o{ COUPON_REDEMPTIONS : records

    USER_ACCOUNT ||--o{ SELLER_APPLICATION : applies
    USER_ACCOUNT o|--o{ SELLER_APPLICATION : reviews

    USER_ACCOUNT ||--o{ REVIEWS : writes
    PRODUCT ||--o{ REVIEWS : receives
    USER_ACCOUNT ||--o{ NOTIFICATIONS : receives
```

## 5. Constraints and Indexes

### 5.1 Unique Constraints

| Table | Columns | Purpose |
|---|---|---|
| `role` | `name` | Prevent duplicate roles |
| `permission` | `name` | Prevent duplicate permissions |
| `user_profile` | `user_id` | One profile per account |
| `user_account` | `email` | Prevent duplicate account emails |
| `refresh_token` | `token` | Prevent duplicate refresh tokens |
| `categories` | `slug` | Unique category slug |
| `product_variants` | `sku` | Unique product SKU |
| `inventory` | `variant_id` | One inventory record per variant |
| `cart` | `user_id` | One cart per account |
| `cart_item` | `cart_id`, `variant_id` | One variant per cart |
| `wishlist` | `user_id`, `variant_id` | Prevent duplicate wishlist entries |
| `coupons` | `code` | Unique coupon code |
| `payments` | `transaction_id` | Unique payment transaction |
| `shipments` | `tracking_number` | Unique tracking number |
| `coupon_redemptions` | `coupon_id`, `user_id` | One redemption per user per coupon |

### 5.2 Check Constraints

**Inventory**

```sql
CHECK (stock_quantity >= 0);
CHECK (reserved_quantity >= 0);
CHECK (stock_quantity >= reserved_quantity);
```

**Seller application**

```sql
CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'));
```

Note: The review rating currently uses Java validation (`@Min(1)` and `@Max(5)`). The supplied migration history does not add a corresponding SQL CHECK constraint.

### 5.3 Indexes

| Table | Index | Columns |
|---|---|---|
| `products` | `idx_product_seller` | `seller_id` |
| `products` | `idx_product_cat_status` | `category_id, status` |
| `product_image` | `idx_product_image_order` | `product_id, display_order` |
| `orders` | `idx_order_user_id` | `user_id` |
| `orders` | `idx_order_status` | `status` |
| `orders` | `idx_order_user_created` | `user_id, created_at DESC` |
| `orders` | `idx_order_status_created` | `status, created_at DESC` |
| `order_items` | `idx_order_item_order_id` | `order_id` |
| `order_items` | `idx_order_item_variant_id` | `variant_id` |
| `order_items` | `idx_order_items_seller` | `seller_id, order_id` |
| `payments` | `idx_payment_order_id` | `order_id` |
| `shipments` | `idx_shipment_order_id` | `order_id` |
| `shipments` | `idx_shipment_tracking_number` | `tracking_number` |
| `reviews` | `idx_review_user_id` | `user_id` |
| `reviews` | `idx_review_product_id` | `product_id` |
| `reviews` | `idx_review_prod_created` | `product_id, created_at DESC` |
| `reviews` | `idx_review_user_created` | `user_id, created_at DESC` |
| `notifications` | `idx_notification_user_id` | `user_id` |
| `notifications` | `idx_notification_is_read` | `is_read` |
| `notifications` | `idx_notification_user_unread` | `user_id, is_read, created_at DESC` |
| `seller_application` | `idx_seller_application_applicant` | `applicant_user_id` |
| `seller_application` | `idx_seller_application_status_submitted` | `status, submitted_at` |
| `audit_logs` | `idx_audit_user_id` | `user_id` |
| `audit_logs` | `idx_audit_entity` | `entity` |
| `audit_logs` | `idx_audit_created_at` | `created_at` |
| `audit_logs` | `idx_audit_entity_id` | `entity, entity_id` |

## 6. Enum Reference

| Enum | Java Type | Values |
|---|---|---|
| Role | `RoleType` | `CUSTOMER`, `SELLER`, `ADMIN` |
| Audit action | `AuditAction` | `CREATE`, `UPDATE`, `DELETE`, `LOGIN`, `LOGOUT`, `PAYMENT`, `REFUND`, `STATUS_CHANGE` |
| Notification | `NotificationType` | `ORDER`, `PAYMENT`, `SHIPMENT`, `PROMOTION`, `SYSTEM` |
| Coupon status | `CouponStatus` | `ACTIVE`, `INACTIVE`, `EXPIRED` |
| Discount type | `DiscountType` | `PERCENTAGE`, `FIXED_AMOUNT` |
| Order status | `OrderStatus` | `PENDING`, `PAID`, `CONFIRMED`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED`, `COMPLETED`, `REFUNDED` |
| Payment method | `PaymentMethod` | `CARD`, `ONLINE_BANKING`, `E_WALLET`, `COD` |
| Payment status | `PaymentStatus` | `PENDING`, `PAID`, `FAILED`, `REFUNDED`, `CANCELLED` |
| Shipment status | `ShipmentStatus` | `PENDING`, `SHIPPED`, `IN_TRANSIT`, `DELIVERED`, `FAILED`, `RETURNED` |
| Seller application status | `SellerApplicationStatus` | `PENDING`, `APPROVED`, `REJECTED` |

Most enum entities explicitly use `@Enumerated(EnumType.STRING)`. Shipment status is the current exception and is persisted ordinally.

## 7. Database Migration History

The project uses Flyway to manage database schema changes.

Migration files:

`backend/src/main/resources/db/migration/`

| Migration | Purpose |
|---|---|
| `V1__initial_schema.sql` | Creates the initial user, RBAC, product, shopping, order, payment, shipment, review, notification, coupon and audit tables. |
| `V2__create_seller_application.sql` | Adds seller application functionality, applicant/reviewer relationships, indexes and status validation. |
| `V3__integrity_concurrency_improvement.sql` | Adds unique email validation, inventory optimistic locking, inventory CHECK constraints and coupon redemption tracking. |
| `V4__fix_suboptimal_indexes.sql` | Adds query-oriented indexes for products, notifications, reviews, orders, product images and audit logs. |
| `V5__improve_ecommerce_architecture.sql` | Adds order-item snapshots, shipping-address snapshots and hierarchical categories with unique slugs. |
| `V6__data_types_and_storage_optimization.sql` | Optimizes weight precision, status column sizes and timestamp precision. |

### 7.1 Runtime Configuration

Configuration file:

`backend/src/main/resources/application.properties`

Database configuration uses environment variables:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

Flyway configuration:

```properties
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.validate-on-migrate=true
spring.flyway.baseline-on-migrate=true
```

Hibernate configuration:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

Important:

- Flyway is responsible for creating and modifying the database schema.
- Hibernate validates the entity mappings against the database schema.
- Hibernate does not automatically modify the schema.
- Schema updates should be introduced through new Flyway migration files.

## 8. Schema Consistency and Technical Observations

The following points were identified by comparing the entity classes with the migration files.

### 8.1 Shipment status uses ordinal persistence

The `Shipment.status` field does not explicitly declare:

```java
@Enumerated(EnumType.STRING)
```

JPA therefore uses ordinal persistence by default.

This is consistent with the current `TINYINT` column in V1.

However, changing the order of constants in `ShipmentStatus` could change the interpretation of existing database records.

Consider standardizing enum persistence using `EnumType.STRING` and adding a corresponding migration if string persistence is preferred.

### 8.2 Product seller ID is an ownership relationship

`products.seller_id` is represented as an optional `UserAccount` relationship:

```java
private UserAccount seller;
```

Migration V8 adds `fk_products_seller` with `ON DELETE RESTRICT`. A seller account cannot be hard-deleted while it owns products; those products must first be reassigned or removed.

### 8.3 Order-item seller ID is a snapshot

`order_items.seller_id` is represented as a scalar `Long`.

It was introduced in V5 to support the seller information associated with an order item.

It is an order-time snapshot and intentionally has no foreign key, so historical attribution survives seller account changes or removal.

### 8.4 Audit user ID is a scalar reference

`audit_logs.user_id` is nullable and represented as `Long`.

There is no declared foreign key to `user_account`.

It is intentionally not a foreign key so audit history survives account deletion and preserves the original numeric actor ID.

### 8.5 Order shipping information is duplicated intentionally

The `orders` table stores:

- `address_id`
- `receiver_name`
- `phone`
- `address_line1`
- `address_line2`
- `city`
- `postcode`

The address ID provides the original address relationship, while the remaining fields should represent a snapshot taken when the order is placed.

### 8.6 Review rating validation

The entity uses:

```java
@Min(1)
@Max(5)
private Integer rating;
```

However, the migration does not currently add a database CHECK constraint for this range.

Consider enforcing the same rule at the database level to protect data integrity beyond application-level validation.

### 8.7 Composite key equality implementation

Review:

`RolePermissionId.java`

The current `equals()` implementation contains:

```java
Objects.equals(that, that.permission)
```

This appears to be an incorrect comparison. The second comparison should compare the `permission` property of both composite IDs.

Suggested implementation:

```java
return Objects.equals(role, that.role)
        && Objects.equals(permission, that.permission);
```

This should be corrected and covered by unit tests.

### 8.8 Timestamp precision

The migration history intentionally changes selected timestamps from `DATETIME(6)` to `DATETIME` in V6.

Other tables continue using `DATETIME(6)`.

Consider this when validating the final schema and application timestamp behaviour.

## 9. Source Files

This document was derived from the following repository files.

### Database configuration and migrations

- `backend/src/main/resources/application.properties`
- `backend/src/main/resources/db/migration/V1__initial_schema.sql`
- `backend/src/main/resources/db/migration/V2__create_seller_application.sql`
- `backend/src/main/resources/db/migration/V3__integrity_concurrency_improvement.sql`
- `backend/src/main/resources/db/migration/V4__fix_suboptimal_indexes.sql`
- `backend/src/main/resources/db/migration/V5__improve_ecommerce_architecture.sql`
- `backend/src/main/resources/db/migration/V6__data_types_and_storage_optimization.sql`

### Java entity classes

- `backend/src/main/java/com/ecommerce/shopee/user/`
- `backend/src/main/java/com/ecommerce/shopee/auth/`
- `backend/src/main/java/com/ecommerce/shopee/product/`
- `backend/src/main/java/com/ecommerce/shopee/shopping/`
- `backend/src/main/java/com/ecommerce/shopee/sales/`
- `backend/src/main/java/com/ecommerce/shopee/seller/`
- `backend/src/main/java/com/ecommerce/shopee/engagement/`
- `backend/src/main/java/com/ecommerce/shopee/audit/`

---

**End of Database Architecture Documentation**
