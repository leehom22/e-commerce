# Transaction and concurrency strategy

Service methods own transactions. Read endpoints map entities to DTOs inside read-only service transactions. Database constraints remain the final authority for uniqueness and referential integrity; a preflight existence check alone is not concurrency protection.

| Operation | Required consistency | Protection and transaction boundary |
| --- | --- | --- |
| Deduct inventory | Available stock cannot become negative | Conditional atomic UPDATE checks stock minus reservations, updates stock and increments version. A zero row count rejects the purchase. It joins the order-creation transaction. Quantities are aggregated and variant IDs processed in ascending order. |
| Edit inventory | Administrative edits cannot overwrite intervening deductions | Inventory uses optimistic versioning; bulk stock updates increment that same version. Reload after conflicts. |
| Redeem coupon | Usage limits and one redemption per user | Lock the coupon row before checking eligibility, checking prior redemption and incrementing usage. The coupon, order, inventory and redemption changes share one transaction. The unique coupon/user constraint is a final guard. |
| Create payment | One persisted attempt per transaction ID | The unique transaction_id constraint rejects competing inserts, including races after any existence check. Multiple attempts for an order remain allowed. This API creates a payment record; it does not itself charge a gateway. |
| Update payment | Conflicting status changes cannot overwrite each other | Payment transition validation plus @Version. Concurrent updates based on the same version allow one commit; the loser rolls back and receives a conflict. Unverified requests cannot mark payments PAID. |
| Update order | Validate status against the current locked state | Load through findByIdForUpdate, validate and save in the same transaction. Cancellation restores stock only on the implemented PENDING-to-CANCELLED path, in sorted variant order. Repeated payment-failure cancellation does nothing after leaving PENDING. |
| Create shipment | No duplicate tracking number | A unique tracking_number constraint is authoritative; the service's preflight check is only an early error. |
| Update shipment | Conflicting state changes cannot overwrite each other | Shipment transition validation plus @Version. Status and timestamps commit together. Repeated identical status is a no-op and publishes no new event. |

## Shipment transitions

| Current status | Allowed next statuses |
| --- | --- |
| PENDING | SHIPPED, FAILED |
| SHIPPED | IN_TRANSIT, DELIVERED, FAILED, RETURNED |
| IN_TRANSIT | DELIVERED, FAILED, RETURNED |
| DELIVERED | RETURNED |
| FAILED | RETURNED |
| RETURNED | None |

Direct SHIPPED-to-DELIVERED updates support carriers that omit transit notifications. Failed deliveries requiring a new attempt use a new shipment record and tracking number. Timestamps are written on the first successful transition; duplicate notifications preserve them.

## Conflicts and retries

Optimistic conflicts and integrity violations map to HTTP 409. Clients must reload the resource and reconsider the requested transition. Do not blindly retry payments or state changes. Payment transaction IDs must remain stable across retries of the same attempt; duplicate insertion currently returns a conflict rather than replaying an earlier response.

For gateway integration, a provider-supported idempotency key and verified callbacks are also required. Database uniqueness does not prevent two external charges made with different keys. There is currently no guarantee of one successful charge per order across separate attempts.

## Events and remaining boundaries

Payment and shipment events run AFTER_COMMIT. Their order listeners open REQUIRES_NEW transactions and lock the order. An optimistic failure in the source transaction prevents its after-commit event from running. The source record and order update are nevertheless separate commits: a crash or listener failure can leave them inconsistent. In-process events have no durable retry mechanism; an outbox or reconciliation worker is required before promising eventual delivery.

Existing order cancellation permits some states beyond PENDING, but stock restoration currently applies only to PENDING. Paid cancellation/refund stock policy requires a separate business decision; optimistic locking does not resolve that lifecycle gap.

Do not add pessimistic locks to every read. Use conditional updates for arithmetic invariants, unique constraints for duplicate identities, optimistic versions for independently edited records, and row locks for the existing multi-step coupon/order decisions. Future flows that acquire several locks must use a consistent order and keep network calls outside database transactions.

## Verification

The shipment transition regression tests cover progression, duplicate delivery, timestamp preservation and terminal-state rejection. Database concurrency verification should use independent transactions against MySQL: competing last-stock purchases, coupon redemptions, duplicate transaction IDs, stale payment/shipment updates and repeated cancellations. Domain tests alone do not prove database locking behavior.
