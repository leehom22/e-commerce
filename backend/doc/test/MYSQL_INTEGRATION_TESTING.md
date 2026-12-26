# MySQL integration tests

Run `mvn -Dtest=MySqlWorkflowIntegrationTest test` from `backend` with Docker running. The suite requires Docker and fails instead of silently skipping when it is unavailable. Testcontainers starts MySQL 8.4 and supplies the datasource properties directly; local .env imports are disabled.

The full Spring application uses real repositories, services and mappers. Flyway applies the checked-in migrations to an empty database, then Hibernate validates the migrated schema. No H2 substitution or Hibernate schema creation is used in this suite. Existing focused tests that use create-drop remain separate.

| Area | Assertions |
| --- | --- |
| Schema | MySQL version, successful Flyway history through V9, Hibernate mapping validation |
| Authentication | Registration/login, rotation, hashed persistence, reuse revocation committed despite rejection |
| User | Profile update round-trip and address ownership lookup |
| Product | Product/variant/seller relationships and seller foreign key |
| Cart | Database rejects duplicate cart/variant pair |
| Order | Full service creation, persisted items/totals, stock deduction, rollback after database insert failure |
| Inventory | Two independent order transactions race for the last unit; one order commits |
| Coupon | Concurrent redemption of a limit-one coupon commits one redemption and one stock deduction |
| Payment | Duplicate transaction ID rejected; failed payment persists, cancels pending order and restores stock; illegal transition rejected |
| Shipment | Persisted lifecycle and after-commit order updates, rejected regression |
| Review | Bean validation enforces rating range; current database/service policy permits multiple reviews per user/product |

Tests have no surrounding test transaction. Fixtures commit before worker threads start; assertions query committed state. Unique fixture identifiers isolate test data, which is discarded with the container. The rollback test temporarily installs a trigger limited to its fixture user to force an orders INSERT failure after stock deduction, and removes it in finally. Run this suite sequentially.

The shared container support evicts Spring's context after each class so cached datasource pools cannot refer to a stopped container. Race helpers coordinate both workers, bound waits, propagate unexpected failures and shut down the executor.

Rating bounds are request validation, not database CHECK constraints. The duplicate-review test records the current permissive behavior; a one-review-per-purchase policy requires an explicit schema/business change. Fresh-schema migration tests do not prove upgrades containing legacy data; add separate populated upgrade fixtures when changing existing column data.

The GitHub Actions workflow runs the suite on Java 21 with Docker and uploads Surefire results even on failure. Local execution must pass before claiming migrations or concurrency behavior are verified.
