# Sales, Orders and Fulfilment

### 2.4 Sales, Orders and Fulfilment

#### 2.4.1 `orders`

Purpose: Stores the order header, ownership, delivery details and financial totals.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `user_id` | `user` | UserAccount | BIGINT | FK, NOT NULL |
| `address_id` | `address` | Address | BIGINT | FK, NOT NULL |
| `coupon_id` | `coupon` | Coupon | BIGINT | Nullable FK |
| `receiver_name` | `receiverName` | String | VARCHAR(255) | NOT NULL |
| `phone` | `phone` | String | VARCHAR(20) | NOT NULL |
| `address_line1` | `addressLine1` | String | VARCHAR(255) | NOT NULL |
| `address_line2` | `addressLine2` | String | VARCHAR(255) | Nullable |
| `city` | `city` | String | VARCHAR(100) | NOT NULL |
| `postcode` | `postcode` | String | VARCHAR(20) | NOT NULL |
| `status` | `status` | OrderStatus | VARCHAR(30) | NOT NULL |
| `subtotal` | `subtotal` | BigDecimal | DECIMAL(19,2) | NOT NULL |
| `shipping_fee` | `shippingFee` | BigDecimal | DECIMAL(19,2) | NOT NULL |
| `tax` | `tax` | BigDecimal | DECIMAL(19,2) | NOT NULL |
| `total_price` | `totalPrice` | BigDecimal | DECIMAL(19,2) | NOT NULL |
| `created_at` | `createdAt` | LocalDateTime | DATETIME | NOT NULL |
| `updated_at` | `updatedAt` | LocalDateTime | DATETIME | NOT NULL |

Relationships:
- Many-to-one with `user_account`.
- Many-to-one with `user_address`.
- Many-to-one with `coupons`.
- One-to-many with `order_items`.
- One-to-many with `payments`.
- One-to-many with `shipments`.

Current `OrderStatus` values:

- `PENDING`
- `PAID`
- `CONFIRMED`
- `PROCESSING`
- `SHIPPED`
- `DELIVERED`
- `CANCELLED`
- `COMPLETED`
- `REFUNDED`

Important design:
- The order references the original saved address through `address_id`.
- It also stores a snapshot of the receiver and delivery address fields.
- This allows historical order delivery information to remain unchanged if a user updates their saved address.

Indexes:
- `idx_order_user_id`
- `idx_order_status`
- `idx_order_user_created`
- `idx_order_status_created`

#### 2.4.2 `order_items`

Purpose: Stores individual items belonging to an order.

The order item stores product information as snapshots, so historical orders are less dependent on changes to the current product catalogue.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `order_id` | `order` | Order | BIGINT | FK, NOT NULL |
| `variant_id` | `variant` | ProductVariant | BIGINT | FK, NOT NULL |
| `product_name` | `productName` | String | VARCHAR(255) | NOT NULL |
| `variant_name` | `variantName` | String | VARCHAR(255) | Nullable |
| `sku` | `sku` | String | VARCHAR(255) | NOT NULL |
| `image_url` | `imageUrl` | String | VARCHAR(1000) | Nullable |
| `seller_id` | `sellerId` | Long | BIGINT | NOT NULL |
| `price` | `price` | BigDecimal | DECIMAL(19,2) | NOT NULL |
| `quantity` | `quantity` | Integer | INT | NOT NULL |
| `discount` | `discount` | BigDecimal | DECIMAL(19,2) | NOT NULL |
| `total_price` | `totalPrice` | BigDecimal | DECIMAL(19,2) | NOT NULL |

Relationships:
- Many-to-one with `orders`.
- Many-to-one with `product_variants`.

Design note:
- `product_name`, `variant_name`, `sku`, `image_url` and `seller_id` preserve order-time information.
- `seller_id` is an intentional scalar snapshot without a foreign key. Historical order attribution remains available if the seller account is later removed.

Indexes:
- `idx_order_item_order_id`
- `idx_order_item_variant_id`
- `idx_order_items_seller`

#### 2.4.3 `payments`

Purpose: Stores payment information associated with orders.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `order_id` | `order` | Order | BIGINT | FK, NOT NULL |
| `method` | `method` | PaymentMethod | VARCHAR(30) | NOT NULL |
| `status` | `status` | PaymentStatus | VARCHAR(30) | NOT NULL |
| `transaction_id` | `transactionId` | String | VARCHAR(150) | NOT NULL, UNIQUE |
| `paid_at` | `paidAt` | LocalDateTime | DATETIME | Nullable |
| `amount` | `amount` | BigDecimal | DECIMAL(19,2) | NOT NULL |

Relationships:
- Many-to-one with `orders`.

Current `PaymentMethod` values:

- `CARD`
- `ONLINE_BANKING`
- `E_WALLET`
- `COD`

Current `PaymentStatus` values:

- `PENDING`
- `PAID`
- `FAILED`
- `REFUNDED`
- `CANCELLED`

Index:
- `idx_payment_order_id`

#### 2.4.4 `shipments`

Purpose: Stores shipment tracking and delivery status.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `order_id` | `order` | Order | BIGINT | FK, NOT NULL |
| `carrier` | `carrier` | String | VARCHAR(100) | NOT NULL |
| `tracking_number` | `trackingNumber` | String | VARCHAR(150) | NOT NULL, UNIQUE |
| `status` | `status` | ShipmentStatus | TINYINT | NOT NULL, ordinal enum mapping |
| `shipped_at` | `shippedAt` | LocalDateTime | DATETIME | Nullable |
| `delivered_at` | `deliveredAt` | LocalDateTime | DATETIME | Nullable |

Relationships:
- Many-to-one with `orders`.

Current `ShipmentStatus` values:

- `PENDING`
- `SHIPPED`
- `IN_TRANSIT`
- `DELIVERED`
- `FAILED`
- `RETURNED`

Important:
- The entity does not explicitly specify `@Enumerated(EnumType.STRING)`.
- JPA therefore uses ordinal enum persistence by default.
- V1 defines the status column as `TINYINT`, consistent with ordinal storage.
- Changing the enum order can change the meaning of previously stored values. Consider making the persistence strategy explicit.

Indexes:
- `idx_shipment_order_id`
- `idx_shipment_tracking_number`
