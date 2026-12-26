# REST response loading

Controllers return dedicated response DTOs. Nested responses, including order items and user addresses, also use DTOs. Keep mapping inside service transactions so serialization does not require managed entities.

User list and detail reads use dedicated repository entity graphs for `userProfile` and `userProfile.addresses`, which `UserMapper` needs. Authentication lookups retain their existing fetch behavior. The list query uses DISTINCT so multiple addresses do not duplicate users.

Order detail reads already fetch items explicitly. Order pages use collection batch loading; do not add a collection fetch join to a paginated query, since it can cause in-memory pagination. Checkout already batches variants and product images.

The user fetch graph covers an unpaginated list. If user listing becomes paginated, page user IDs first and fetch their profiles and addresses in a second query, or use a summary projection without addresses.

No endpoint latency measurements were taken for this change. Before expanding fetch graphs or introducing projections, measure query counts and response times with representative data. Relationships used only for identifiers do not automatically require full entity fetches.
