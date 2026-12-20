# BOLA prevention checklist

Broken Object Level Authorization (BOLA) happens when an authenticated caller can use a valid object ID to read or change a record they do not own. A role check such as `hasRole('SELLER')` controls access to a function; it does not prove ownership of the specific product, cart, or order.

## Apply to every endpoint

- [ ] Inventory every controller route that accepts an object ID, user ID, seller ID, or owner ID from a path, query parameter, or request body.
- [ ] Derive the caller ID from the server-authenticated principal/JWT (`@AuthenticationPrincipal UserAccount currentUser`), never trust the frontend's user/owner ID for authorization.
- [ ] Before read, update, or delete, verify the target record belongs to the caller; allow cross-owner access only through an explicit admin policy.
- [ ] Prefer repository lookups constrained by both record ID and owner ID (for example, `findByIdAndUserAccount_Id(id, callerId)`) so the check and fetch stay together.
- [ ] Apply the same check to nested IDs and related records (e.g. cart item -> cart -> user, inventory -> variant -> seller, order -> address/coupon/items).
- [ ] Ignore or reject caller-supplied ownership fields on create/update DTOs. Set ownership from the authenticated principal.
- [ ] Put authorization in the service/domain operation too, so other callers cannot bypass a controller-only check.
- [ ] Return the agreed denial response (403, or 404 where hiding resource existence is intended) consistently.
- [ ] Add tests with two users: owner succeeds; other user cannot read, edit, or delete; admin behavior matches policy; guessed/changed IDs are rejected.

## Project routes to fix or explicitly classify

- [ ] **Cart** — `GET /api/carts/{cartId}` and `DELETE /api/carts/{cartId}` load by cart ID without checking its owner. Pass the caller ID to the service and constrain both operations to the caller's cart. The current-user cart route should continue to derive the user from the principal.
- [ ] **Addresses** — `GET /api/public/users/{userId}/addresses` and `GET .../{addressId}` read by path `userId` without the principal. Require authentication and enforce self-or-admin access; keep address lookup scoped to that authorized user. Mutations currently choose the principal ID when available, but should also require authentication and use an explicit policy rather than falling back to the path ID.
- [ ] **Users** — `GET /api/public/users/{userId}/profile`, `DELETE /{userId}`, and the account/profile PATCH routes accept arbitrary user IDs. Restrict to self or admin (and admin-only where appropriate). `GET /api/public/users` already has an admin role check.
- [ ] **Wishlists** — `POST /api/wishlists` accepts a request `userId` when supplied; always set it from the principal. `GET /user/{userId}` and `DELETE /{wishlistId}` need self/admin or item-owner checks. `/me` already derives identity from the principal.
- [ ] **Orders** — `GET /api/orders/{id}`, `/user/{userId}`, and list/status routes, plus status update and delete, need explicit customer-owner, seller/business, or admin policy. Scope order lookup/mutation by caller and the relevant relationship. Create already replaces a mismatched request user ID with the principal ID; simplify by always setting it from the principal.
- [ ] **Audit logs** — `GET /api/audit-logs/{id}`, `/user/{userId}`, and `/entity/{entity}` expose potentially sensitive records; restrict to admin or an explicitly authorized owner policy. Audit-log creation should derive the actor from the principal rather than trusting actor identity in the request.
- [ ] **Seller resources** — for product update/delete, inventory create/update/delete, coupons, shipments, and similar seller operations, verify that the target product/variant/coupon/order belongs to the authenticated seller. A seller role by itself must not grant access to another seller's records. Keep public catalog reads public only if intended.

## Verify access-control rules

- [ ] Review every `@PreAuthorize` expression and add object ownership checks where a route addresses a specific record.
- [ ] Use `hasAnyRole('SELLER', 'ADMIN')` when either role is allowed; `hasRole` is for a single role.
- [ ] Confirm all non-public routes require authentication and every public route is intentionally public.
- [ ] Recheck authorization after any route, DTO, repository, or ownership relationship changes.

