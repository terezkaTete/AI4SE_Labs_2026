# store

JUnit 4 tests for the WillowLedger stores (`TreasuryLedger`, `CustodyLedger`, `AuditLedger`) in `org.dragonrider.test.store`. Most tests run the shared `RelicVaultTestSupport`, `PropertyStoreTestSupport`, or `EventRepositoryTestSupport` suites against an in-memory HSQL database.

## Files
- `TestWillowLedgerErrors.java`: Asserts `IllegalStateException` when `getJdbcTemplate()` is called on a `TreasuryLedger` or `CustodyLedger` with no DataSource set.
- `WillowLedgerEmbedDataSourceStoreTest.java`: Extends `RelicVaultTestSupport`. Builds an HSQL `EmbeddedDatabase` from `schema-ddl.sql` and `ff-store.sql`, then wires a `TreasuryLedger` via `setDataSource`. Shuts the DB down in `@After`.
- `WillowLedgerEventRepositoryTest.java`: Extends `EventRepositoryTestSupport`. Returns `new AuditLedger(db)` from `initRepository()`.
- `WillowLedgerPropertyStoreTest.java`: Extends `PropertyStoreTestSupport`. Uses `CustodyLedger` with `setDataSource` and the `schema-ddl.sql`/`ff-store.sql` scripts.
- `WillowLedgerPropertyStorePrefixTest.java`: Same suite, but `CustodyLedger` gets `setQueryBuilder(new JdbcQueryBuilder("T_DRAGONRIDER_", "_01"))` and loads `ddl-prefix-schema.sql`/`ddl-prefix-data.sql`.
- `WillowLedgerRelicVaultTest.java`: Extends `RelicVaultTestSupport`, uses `TreasuryLedger` with `schema-ddl.sql`/`ff-store.sql`.
- `WillowLedgerRelicVaultPrefixTest.java`: Same as above, with the prefix `JdbcQueryBuilder` and `ddl-prefix-*.sql` scripts.
- `WillowLedgerRelicVaultTestInitXml.java`: Code is identical to `WillowLedgerRelicVaultTest`; no Spring XML is loaded despite the name.
- `WillowLedgerXMLDataSourceStoreTest.java`: Runs under `SpringJUnit4ClassRunner` with `@ContextConfiguration("classpath:*applicationContext-jdbc-test.xml")`. Injects `RelicVault` with `@Autowired` and overrides several `RelicVaultTestSupport` tests (e.g. `testReadAllGroup` expects 2 groups; `testRemoveFromGroupFeatureDoeNotExist` expects `FeatureNotFoundException`).
- `WillowLedgerStoresCreateSchema.java`: Not a `RelicVaultTestSupport` subclass. Tests `createSchema()` on both stores and checks tables with `JdbcUtils.isTableExist`. The second test sets `setDbSchema("DRAGONRIDER")` and verifies tables are absent from `DRAGONRIDER_2`.

## Gotchas
- Store setup order: call `setDataSource(...)` before `getJdbcTemplate()`. Without a DataSource, `getJdbcTemplate()` throws `IllegalStateException`.
- Each test class creates its own `EmbeddedDatabase` through `EmbeddedDatabaseBuilder`. `setUp()` (`@Before`) rebuilds the DB, and `tearDown()` (`@After`) calls `db.shutdown()`.
- In the prefix test classes, `initStore()`/`initPropertyStore()` load the `ddl-prefix-*` scripts, but `setUp()` then reassigns `db` using `schema-ddl.sql` and `ff-store.sql`. The two setups are inconsistent.
- `WillowLedgerXMLDataSourceStoreTest` depends on the `*applicationContext-jdbc-test.xml` resource and on the fixture data expected by `TestsDragonRiderConstants`.
