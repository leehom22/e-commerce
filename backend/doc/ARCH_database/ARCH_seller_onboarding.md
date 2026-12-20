# Seller Onboarding

### 2.6 Seller Onboarding

#### 2.6.1 `seller_application`

Purpose: Stores seller registration applications and administrative review information.

| Column | Java Property | Java Type | SQL Type | Constraints |
|---|---|---|---|---|
| `id` | `id` | Long | BIGINT | PK, AUTO_INCREMENT |
| `applicant_user_id` | `applicant` | UserAccount | BIGINT | FK, NOT NULL |
| `shop_name` | `shopName` | String | VARCHAR(150) | NOT NULL |
| `business_contact` | `businessContact` | String | VARCHAR(255) | NOT NULL |
| `description` | `description` | String | VARCHAR(1000) | Nullable |
| `status` | `status` | SellerApplicationStatus | VARCHAR(20) | NOT NULL |
| `submitted_at` | `submittedAt` | LocalDateTime | DATETIME(6) | NOT NULL |
| `reviewed_by_user_id` | `reviewedBy` | UserAccount | BIGINT | Nullable FK |
| `reviewed_at` | `reviewedAt` | LocalDateTime | DATETIME(6) | Nullable |
| `rejection_reason` | `rejectionReason` | String | VARCHAR(1000) | Nullable |
| `version` | `version` | Long | BIGINT | NOT NULL, default 0 |

Current `SellerApplicationStatus` values:

- `PENDING`
- `APPROVED`
- `REJECTED`

Relationships:
- Many-to-one with `user_account` as applicant.
- Many-to-one with `user_account` as reviewer.

Indexes:
- `idx_seller_application_applicant`
- `idx_seller_application_status_submitted`

Integrity constraints:
- Status must be `PENDING`, `APPROVED` or `REJECTED`.
- `version` uses JPA optimistic locking.
