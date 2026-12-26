# Order creation responsibilities

`OrderServiceImpl` owns the transaction and use-case sequence: authenticate the customer ID, verify address ownership, snapshot shipping details, create item snapshots, calculate totals, apply the coupon, deduct stock, persist the order and record redemption.

| Component | Business responsibility |
| --- | --- |
| OrderItemFactory | Batch-load variants and primary images; capture catalog prices and immutable product/variant/seller metadata for each requested item. Return a mutable item collection for JPA. |
| OrderPricingCalculator | Compute line totals from captured prices and quantities, sum subtotal, and apply the existing zero shipping/tax policy. No repository dependencies. |
| OrderInventoryCoordinator | Aggregate quantities by variant and process IDs in sorted order for deduction and restoration. |
| OrderCouponCoordinator | Lock and validate the coupon, enforce per-user redemption, increment usage, and record redemption against the persisted order. |

Coupon and inventory coordinators use MANDATORY propagation. They must run inside the service transaction; they do not start independent transactions or commit side effects separately. The coupon row remains locked through stock deduction and order/redemption persistence. Failures roll back the enclosing operation.

Address validation and snapshots remain in the service because they are a short part of this use case. State-transition decisions also remain in the service; the inventory coordinator performs restoration only when requested by that policy.

This extraction preserves existing calculations: coupons are validated and recorded but their discount value is not currently subtracted from order totals. Coupon pricing, taxes, shipping charges, and cancellation policy changes require separate business-rule changes.

Existing order service tests instantiate the real components over mocked repositories to retain sequence, batch lookup, coupon and stock assertions. MySqlWorkflowIntegrationTest exercises the Spring-managed components through order creation, rollback and concurrent redemption.
