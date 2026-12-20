# Shopping

### 2.3 Shopping

#### 2.3.1 `cart`

Purpose: Stores a user's shopping cart.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `user_id` | `userAccount` | UserAccount | BIGINT | FK, NOT NULL, UNIQUE |
| `created_at` | `createdAt` | LocalDateTime | DATETIME(6) | NOT NULL |
| `updated_at` | `updatedAt` | LocalDateTime | DATETIME(6) | NOT NULL |

Relationship:
- One-to-one with `user_account`.
- One user has one cart.

#### 2.3.2 `cart_item`

Purpose: Stores individual product variants inside a shopping cart.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `cart_id` | `cart` | Cart | BIGINT | FK, NOT NULL |
| `variant_id` | `variant` | ProductVariant | BIGINT | FK, NOT NULL |
| `quantity` | `quantity` | Integer | INT | NOT NULL |
| `created_at` | `createdAt` | LocalDateTime | DATETIME(6) | NOT NULL |
| `updated_at` | `updatedAt` | LocalDateTime | DATETIME(6) | NOT NULL |

Relationships:
- Many-to-one with `cart`.
- Many-to-one with `product_variants`.

Unique constraint:
- (`cart_id`, `variant_id`)

Purpose:
- Prevents adding duplicate cart lines for the same variant.

#### 2.3.3 `wishlist`

Purpose: Stores product variants saved by a user.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `user_id` | `userAccount` | UserAccount | BIGINT | FK, NOT NULL |
| `variant_id` | `variant` | ProductVariant | BIGINT | FK, NOT NULL |
| `created_at` | `createdAt` | LocalDateTime | DATETIME(6) | NOT NULL |

Relationships:
- Many-to-one with `user_account`.
- Many-to-one with `product_variants`.

Unique constraint:
- (`user_id`, `variant_id`)
