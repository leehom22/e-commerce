# Promotions and Coupons

### 2.5 Promotions and Coupons

#### 2.5.1 `coupons`

Purpose: Defines discounts, validity periods and usage limitations.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `code` | `code` | String | VARCHAR(100) | NOT NULL, UNIQUE |
| `discount_type` | `discountType` | DiscountType | VARCHAR(30) | NOT NULL |
| `discount_value` | `discountValue` | BigDecimal | DECIMAL(19,2) | NOT NULL |
| `min_order_amount` | `minOrderAmount` | BigDecimal | DECIMAL(19,2) | NOT NULL |
| `start_date` | `startDate` | LocalDate | DATE | NOT NULL |
| `end_date` | `endDate` | LocalDate | DATE | NOT NULL |
| `usage_limit` | `usageLimit` | Integer | INT | Nullable |
| `used_count` | `usedCount` | Integer | INT | NOT NULL |
| `status` | `status` | CouponStatus | VARCHAR(20) | NOT NULL |
| `created_at` | `createdAt` | LocalDateTime | DATETIME(6) | NOT NULL |
| `updated_at` | `updatedAt` | LocalDateTime | DATETIME(6) | NOT NULL |

Current `DiscountType` values:

- `PERCENTAGE`
- `FIXED_AMOUNT`

Current `CouponStatus` values:

- `ACTIVE`
- `INACTIVE`
- `EXPIRED`

Relationship:
- One coupon can be associated with multiple orders.
- One coupon can have multiple redemption records.

#### 2.5.2 `coupon_redemptions`

Purpose: Tracks individual coupon redemptions by users.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `coupon_id` | `coupon` | Coupon | BIGINT | FK, NOT NULL |
| `user_id` | `user` | UserAccount | BIGINT | FK, NOT NULL |
| `order_id` | `order` | Order | BIGINT | FK, NOT NULL |
| `redeemed_at` | `redeemedAt` | LocalDateTime | DATETIME | NOT NULL |

Relationships:
- Many-to-one with `coupons`.
- Many-to-one with `user_account`.
- Many-to-one with `orders`.

Unique constraint:
- (`coupon_id`, `user_id`)

Purpose:
- Prevents a user from redeeming the same coupon multiple times.
