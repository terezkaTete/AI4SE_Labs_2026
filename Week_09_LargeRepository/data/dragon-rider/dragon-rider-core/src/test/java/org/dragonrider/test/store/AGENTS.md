# store

Test classes for the DragonRider relic vault (feature store) implementations. Shared test logic lives in the abstract `CoreRelicVaultTestSupport`, which each concrete store test extends, and the JDBC-specific tests exercise `RelicLedger` against embedded HSQL databases.

## Files
- `CoreRelicVaultTestSupport.java` - Abstract base (implements `TestConstantsDragonRider`). `@Before setUp()` creates a `DragonRider`, calls the abstract `initStore()`, injects it via `dragonrider.setRelicVault(...)`, and builds `AssertDragonRider`. Common `@Test` methods cover `read`, `readAll`, `enable`/`disable` with null, empty and unknown feature inputs. Subclasses must implement `protected RelicVault initStore()`.
- `InMemoryRelicVaultTest.java` - Extends the base; `initStore()` returns `new InMemoryRelicVault()` with `setLocation("dragonrider.xml")`. Adds unit tests for constructors (`Map`, `String` file name; null/empty/invalid rejected with `IllegalArgumentException`), `toJson()`, and `importFeaturesFromXmlFile(...)`.
- `JdbcFeatureDataSourceTest.java` - Extends the base; builds a `RelicLedger` on `JdbcTestHelper.createInMemoryHQLDataSource()` and calls `JdbcTestHelper.initDBSchema(ds, dropTable)` in `@Before`. Uses `JdbcUtils` helpers (`buildStatement`, `rollback`, `closeStatement`, `closeResultSet`, `closeConnection`) and Mockito to check `FeatureAccessException` on failing close/rollback/getConnection. Uses `JdbcStoreConstants.SQL_EXIST`.
- `RelicLedgerCoreTest.java` - Extends the base; HSQL `EmbeddedDatabase` built from `classpath:schema-ddl.sql` and `classpath:ff-store.sql`, `@After` shuts it down. Covers `removeFromGroup`, `readGroup` (`GroupNotFoundException`) and `JdbcQueryBuilder` query methods.
- `RelicLedgerPrefixTest.java` - Extends the base; uses `classpath:ddl-prefix-schema.sql` and `ddl-prefix-data.sql`, and sets `new JdbcQueryBuilder("T_DRAGONRIDER_", "_01")` as table prefix/suffix.
- `RelicLedgerXmlTest.java` - Extends the base; `new RelicLedger(db, "dragonrider.xml")` on an HSQL database with `schema-ddl.sql`.
- `RelicLedgerErrorTest.java` - Standalone (does not extend the base). Mocks `DataSource` with Mockito `doThrow(new SQLException())` on `getConnection()` and asserts `FeatureAccessException` from `JdbcUtils` and `RelicLedger` methods (`exist`, `read`, `readGroup`, `create`, `delete`, `readAll`, `clear`, `update`, `readAllGroups`).
- `RelicLedgerSchemaTest.java` - Standalone. Creates schemas `DRAGONRIDER` and `DRAGONRIDER_2`; tests `createSchema()`, `createCustomProperties(...)`, `setDbSchema(...)` and table checks via `JdbcUtils.isTableExist`.
- `RelicLedgerTestInvalidData.java` - Standalone. Uses `ff-invalidstore.sql`; expects `FeatureAccessException` from `read("forth")` and `MappingUtil.instanceToggleDoctrine("ID", "com.KO", ...)`.

## Gotchas
- Tests in the base class are inherited; each subclass runs the full base suite against its own store, so changes to `CoreRelicVaultTestSupport` affect every store.
- `RelicLedgerCoreTest` and `RelicLedgerPrefixTest` create the embedded DB in `initStore()` and again in `setUp()`; `tearDown()` shuts down only the latest `db`.
- `JdbcFeatureDataSourceTest` uses a static `dropTable` flag: the first test does not drop tables, later ones do. Test order affects state.
- `RelicLedgerSchemaTest` and `RelicLedgerErrorTest` use JUnit 4 `@Test(expected = ...)` and do not extend the shared base.
- Several test names are misspelled or unclear (`testClosess`, `tesDeleteKO`, `testexis...`); `testClosess` has no assertions.
- Some tests reference `dragonrider.xml` and `invalid.xml` as resource or file names; these must be on the classpath or are expected to fail.
