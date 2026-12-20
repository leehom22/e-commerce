# Identity and Access Control

### 2.1 Identity and Access Control

#### 2.1.1 `user_account`

Purpose: Stores user authentication information and account status.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | `Long` | BIGINT | PK, AUTO_INCREMENT |
| `email` | `email` | String | VARCHAR(255) | NOT NULL, UNIQUE |
| `password_hash` | `passwordHash` | String | VARCHAR(60) | NOT NULL |
| `enabled` | `enabled` | Boolean | BIT | Nullable |
| `locked` | `locked` | Boolean | BIT | Nullable |
| `created_at` | `createdAt` | LocalDateTime | DATETIME | Nullable |
| `updated_at` | `updatedAt` | LocalDateTime | DATETIME | Nullable |

Relationships:
- One-to-one with `user_profile`.
- One-to-many with `user_role`.
- One-to-many with `refresh_token`.
- One-to-one with `cart`.
- One-to-many with `wishlist`.
- One-to-many with `orders`.
- One-to-many with `reviews`.
- One-to-many with `notifications`.
- One-to-many with `seller_application`.

#### 2.1.2 `user_profile`

Purpose: Stores additional personal information separately from authentication credentials.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `first_name` | `firstName` | String | VARCHAR(100) | NOT NULL |
| `last_name` | `lastName` | String | VARCHAR(100) | NOT NULL |
| `phone` | `phone` | String | VARCHAR(20) | Nullable |
| `date_of_birth` | `dob` | LocalDate | DATE | Nullable |
| `avatar_url` | `avatarUrl` | String | VARCHAR(500) | Nullable |
| `user_id` | `userAccount` | UserAccount | BIGINT | FK, NOT NULL, UNIQUE |

Relationships:
- One-to-one with `user_account`.
- One-to-many with `user_address`.

#### 2.1.3 `user_address`

Purpose: Stores user delivery addresses.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `receiver_name` | `receiverName` | String | VARCHAR(150) | NOT NULL |
| `phone` | `phone` | String | VARCHAR(20) | NOT NULL |
| `country` | `country` | String | VARCHAR(100) | NOT NULL |
| `state` | `state` | String | VARCHAR(100) | NOT NULL |
| `city` | `city` | String | VARCHAR(100) | NOT NULL |
| `postcode` | `postcode` | String | VARCHAR(20) | NOT NULL |
| `address_line1` | `addressLine1` | String | VARCHAR(255) | NOT NULL |
| `address_line2` | `addressLine2` | String | VARCHAR(255) | Nullable |
| `default_address` | `defaultAddress` | Boolean | BIT | NOT NULL |
| `created_at` | `createdAt` | LocalDateTime | DATETIME(6) | NOT NULL |
| `updated_at` | `updatedAt` | LocalDateTime | DATETIME(6) | NOT NULL |
| `user_profile_id` | `userProfile` | UserProfile | BIGINT | FK, NOT NULL |

Relationship:
- Many-to-one with `user_profile`.
- One user profile can have multiple addresses.

#### 2.1.4 `role`

Purpose: Defines user authorization roles.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `name` | `name` | RoleType | VARCHAR(50) | NOT NULL, UNIQUE |

Current `RoleType` values:

- `CUSTOMER`
- `SELLER`
- `ADMIN`

#### 2.1.5 `permission`

Purpose: Defines individual system permissions.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `name` | `name` | String | VARCHAR(100) | NOT NULL, UNIQUE |

Example permissions:

- `USER_READ`
- `USER_CREATE`
- `USER_UPDATE`
- `USER_DELETE`
- `PRODUCT_READ`
- `PRODUCT_CREATE`
- `PRODUCT_UPDATE`
- `PRODUCT_DELETE`

#### 2.1.6 `user_role`

Purpose: Join entity connecting users and roles.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `user_id` | `userAccount` | UserAccount | BIGINT | PK part 1, FK |
| `role_id` | `role` | Role | BIGINT | PK part 2, FK |

Primary key: Composite primary key (`user_id`, `role_id`).

Java composite key: `UserRoleId`.

Relationship:
- Many-to-many between `user_account` and `role`, implemented through `user_role`.

#### 2.1.7 `role_permission`

Purpose: Join entity connecting roles and permissions.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `role_id` | `role` | Role | BIGINT | PK part 1, FK |
| `permission_id` | `permission` | Permission | BIGINT | PK part 2, FK |

Primary key: Composite primary key (`role_id`, `permission_id`).

Java composite key: `RolePermissionId`.

Relationship:
- Many-to-many between `role` and `permission`, implemented through `role_permission`.

#### 2.1.8 `refresh_token`

Purpose: Stores refresh tokens associated with user accounts.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `user_id` | `userAccount` | UserAccount | BIGINT | FK, NOT NULL |
| `token` | `token` | String | VARCHAR(500) | NOT NULL, UNIQUE |
| `expires_at` | `expiresAt` | LocalDateTime | DATETIME(6) | NOT NULL |
| `created_at` | `createdAt` | LocalDateTime | DATETIME(6) | NOT NULL |

Relationship:
- Many-to-one with `user_account`.
