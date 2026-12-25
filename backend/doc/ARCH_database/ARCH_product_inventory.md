# Product Catalogue and Inventory

### 2.2 Product Catalogue and Inventory

#### 2.2.1 `categories`

Purpose: Stores product categories and supports hierarchical category structures.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `category_id` | `categoryId` | Long | BIGINT | PK, AUTO_INCREMENT |
| `category_name` | `categoryName` | String | VARCHAR(100) | NOT NULL |
| `parent_id` | `parent` | Category | BIGINT | Nullable, self-referencing FK |
| `slug` | `slug` | String | VARCHAR(120) | NOT NULL, UNIQUE |

Relationships:
- A category can have one parent category.
- A category can have multiple child categories.
- One category can contain multiple products.

#### 2.2.2 `products`

Purpose: Stores product-level information.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `category_id` | `category` | Category | BIGINT | FK, NOT NULL |
| `seller_id` | `seller` | UserAccount | BIGINT | Nullable, FK to `user_account.id`, delete restricted |
| `name` | `name` | String | VARCHAR(255) | NOT NULL |
| `description` | `description` | String | TEXT | Nullable |
| `brand` | `brand` | String | VARCHAR(255) | Nullable |
| `status` | `status` | String | VARCHAR(30) | NOT NULL |
| `created_at` | `createdAt` | LocalDateTime | DATETIME | NOT NULL |
| `updated_at` | `updatedAt` | LocalDateTime | DATETIME | NOT NULL |

Relationships:
- Many-to-one with `categories`.
- Optional many-to-one with the owning seller's `user_account`.
- One-to-many with `product_variants`.
- One-to-many with `product_image`.

Integrity note:
- `seller_id` is an ownership relationship and is mapped to `UserAccount`.
- V8 adds `fk_products_seller`; deleting an account that still owns products is restricted. Reassign or remove those products before hard deletion.

Indexes:
- `idx_product_seller`
- `idx_product_cat_status`

#### 2.2.3 `product_variants`

Purpose: Stores individual purchasable variations of a product.

For example, a product may have multiple sizes or colours, each with its own SKU and price.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `product_id` | `product` | Product | BIGINT | FK, NOT NULL |
| `sku` | `sku` | String | VARCHAR(255) | NOT NULL, UNIQUE |
| `price` | `price` | BigDecimal | DECIMAL(12,2) | NOT NULL |
| `color` | `color` | String | VARCHAR(255) | Nullable |
| `size` | `size` | String | VARCHAR(255) | Nullable |
| `weight` | `weight` | BigDecimal | DECIMAL(10,3) | Nullable |
| `status` | `status` | String | VARCHAR(30) | NOT NULL |

Relationship:
- Many-to-one with `products`.
- One-to-one with `inventory`.

#### 2.2.4 `product_image`

Purpose: Stores product image references.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `product_id` | `product` | Product | BIGINT | FK, NOT NULL |
| `image_url` | `imageUrl` | String | VARCHAR(1000) | NOT NULL |
| `display_order` | `displayOrder` | Integer | INT | NOT NULL |

Relationship:
- Many-to-one with `products`.

Index:
- `idx_product_image_order`

#### 2.2.5 `inventory`

Purpose: Stores the available and reserved stock quantities for each product variant.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `variant_id` | `variant` | ProductVariant | BIGINT | FK, NOT NULL, UNIQUE |
| `stock_quantity` | `stockQuantity` | Integer | INT | NOT NULL |
| `reserved_quantity` | `reservedQuantity` | Integer | INT | NOT NULL |
| `updated_at` | `updatedAt` | LocalDateTime | DATETIME | NOT NULL |
| `version` | `version` | Long | BIGINT | NOT NULL, default 0 |

Relationships:
- One-to-one with `product_variants`.

Integrity constraints:

- `stock_quantity >= 0`
- `reserved_quantity >= 0`
- `stock_quantity >= reserved_quantity`

Concurrency:
- `version` uses JPA `@Version` for optimistic locking.
