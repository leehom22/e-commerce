# Engagement and Auditing

### 2.7 Engagement and Auditing

#### 2.7.1 `reviews`

Purpose: Stores customer ratings and comments for products.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `user_id` | `user` | UserAccount | BIGINT | FK, NOT NULL |
| `product_id` | `product` | Product | BIGINT | FK, NOT NULL |
| `rating` | `rating` | Integer | INT | NOT NULL, Java validation 1–5 |
| `comment` | `comment` | String | VARCHAR(2000) | Nullable |
| `created_at` | `createdAt` | LocalDateTime | DATETIME | NOT NULL |
| `updated_at` | `updatedAt` | LocalDateTime | DATETIME | NOT NULL |

Relationships:
- Many-to-one with `user_account`.
- Many-to-one with `products`.

Indexes:
- `idx_review_user_id`
- `idx_review_product_id`
- `idx_review_prod_created`
- `idx_review_user_created`

#### 2.7.2 `notifications`

Purpose: Stores notifications for individual users.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `user_id` | `user` | UserAccount | BIGINT | FK, NOT NULL |
| `title` | `title` | String | VARCHAR(200) | NOT NULL |
| `message` | `message` | String | VARCHAR(2000) | NOT NULL |
| `type` | `type` | NotificationType | VARCHAR(30) | NOT NULL |
| `is_read` | `isRead` | boolean | BIT | NOT NULL |
| `created_at` | `createdAt` | LocalDateTime | DATETIME | NOT NULL |

Current `NotificationType` values:

- `ORDER`
- `PAYMENT`
- `SHIPMENT`
- `PROMOTION`
- `SYSTEM`

Relationship:
- Many-to-one with `user_account`.

Indexes:
- `idx_notification_user_id`
- `idx_notification_is_read`
- `idx_notification_user_unread`

#### 2.7.3 `audit_logs`

Purpose: Stores audit events, including the user, action and affected entity.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `user_id` | `userId` | Long | BIGINT | Nullable |
| `action` | `action` | AuditAction | VARCHAR(30) | NOT NULL |
| `entity` | `entity` | String | VARCHAR(100) | NOT NULL |
| `entity_id` | `entityId` | Long | BIGINT | Nullable |
| `ip_address` | `ipAddress` | String | VARCHAR(64) | Nullable |
| `created_at` | `createdAt` | LocalDateTime | DATETIME(6) | NOT NULL |

Current `AuditAction` values:

- `CREATE`
- `UPDATE`
- `DELETE`
- `LOGIN`
- `LOGOUT`
- `PAYMENT`
- `REFUND`
- `STATUS_CHANGE`

Important:
- `user_id` is an intentional nullable scalar actor snapshot, not a foreign key. Audit rows remain intact and retain the actor ID if the account is removed.
- The migration does not define a foreign key to `user_account`.

Indexes:
- `idx_audit_user_id`
- `idx_audit_entity`
- `idx_audit_created_at`
- `idx_audit_entity_id`
