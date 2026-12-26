# Security integration tests

Run from `backend`: `mvn -Dtest=SecurityIntegrationTest test`.

The suite uses @SpringBootTest, MockMvc and the actual Spring Security filter chain, controllers, services and repositories. It sends real signed JWTs in Authorization headers; it does not use mock principals or mocked authorization decisions. Test signing keys are local fixtures only.

H2 supplies an isolated schema generated from the entities. Flyway and local .env imports are disabled. Test transactions roll back fixtures. This verifies HTTP authorization behavior, not MySQL migrations, concurrency, or performance.

Coverage includes valid JWTs, missing tokens, malformed tokens, expiry, signatures from a different key, disabled/locked accounts, role restrictions, customer address ownership, seller product ownership, and forbidden customer payment/order updates. Positive owner requests prevent a blanket-deny policy from satisfying all assertions. Denied order and payment updates leave the records unchanged.

Current order-detail policy permits SELLER/ADMIN only, so the cross-customer order test verifies role denial; it does not claim that customers can retrieve their own orders by ID. Customers use /api/orders/me. Address tests independently exercise same-role ownership checks.

Remaining authorization review: seller access to order and payment endpoints is currently role-based and does not check which seller owns the order items. Payment creation also needs an explicit order-ownership policy. This suite covers customer update denial and seller product ownership, not those broader policies or gateway callback verification.
