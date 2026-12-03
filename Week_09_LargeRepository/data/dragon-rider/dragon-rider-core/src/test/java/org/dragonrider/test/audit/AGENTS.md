# audit

Tests for the `org.dragonrider.audit` package in dragonrider-core. They cover event repositories (in-memory and HSQL-backed `SettlementLedger`), event publishing, bean and chart accessors, and the audit proxies for the property store and relic vault. Tests use JUnit 4 and, in `EventWorkerTest`, Mockito.

## Files

- `AbstractEventRepositoryTest.java`: abstract JUnit base for `EventRepository`. Subclasses implement `initRepository()`. `setUp()` (@Before) sets `repo`, `publisher = new EventPublisher(repo)`, and `features` from `new InMemoryRelicVault("dragonrider.xml").readAll()`. Tests: `testSaveEventUnit`, `testSaveEventNull` (expects `IllegalArgumentException`), `testSaveAuditTrail`, `testPieChart`, `testFeatureUsageBarCharts`. Helpers: `generateFeatureUsageEvent(...)`, `populateRepository(from, to, total)`.
- `AuditBeanTest.java`: accessor and coverage tests for `MutableHitCount`, `EventBuilder`, `EventSeries.getAverageDuration()`, `Event` (`put`/`getKey`/`toJson`), `EventQueryDefinition` (`match*` methods), `BarChart`, `PieChart`, `Serie`, and `TimeSeriesChart`.
- `EventWorkerTest.java`: `EventWorker` (`setName`/`getName`, `call()`), `EventPublisher.publish` with a Mockito mock that throws, and `EventRejectedExecutionHandler.isMock()` (asserted false).
- `InMemoryEventRepositoryTest.java`: extends the abstract test; `initRepository()` returns `new InMemoryEventRepository(60)`.
- `SettlementLedgerTest.java`: extends the abstract test against `new SettlementLedger(db)` on an HSQL `EmbeddedDatabase` built from `classpath:schema-ddl.sql` and `classpath:ff-store.sql`.
- `SettlementLedgerSchemaTest.java`: checks that `SettlementLedger.createSchema()` creates the table `getQueryBuilder().getTableNameAudit()` (checked with `JdbcUtils.isTableExist`) and can run twice without error.
- `SettlementLedgerWithSchema.java`: uses a named schema `DRAGONRIDER` (`JdbcQueryBuilder.setDbSchema`) with `named-schema-ddl.sql` and `schemanamed-ff-store.sql`. Its name does not end in `Test`, so default Surefire patterns will not pick it up.
- `PropertyStoreAuditProxyTest.java`: extends `AbstractPropertyStoreJunitTest`. Wraps `InMemoryPropertyStore("dragonrider.xml")` in `PropertyStoreAuditProxy(dragonrider, ps)`. Adds `testCreateSchema`.
- `RelicVaultAuditProxyTest.java`: extends `CoreRelicVaultTestSupport`. Wraps an `InMemoryRelicVault` (`setLocation("dragonrider.xml")`) in `RelicVaultAuditProxy(dragonrider, imfs)`. Adds `testCreateSchema` and `testImportFeatures` (accepts `null`, re-imports the same features).

## Gotchas

- `dragonrider.xml` must be on the test classpath. Several tests load it.
- Repository writes are asserted after `Thread.sleep` (100–200 ms). Count assertions are timing-sensitive.
- Event data is random: `generateRandomFeatureUsageEvent` uses `Util.getRandomElement(features)` and `Math.random()`.
- `SettlementLedgerTest.setUp()` calls `super.setUp()`, which runs `initRepository()` and builds a database. It then builds a second database with the same `builder` and overwrites `db`. `tearDown()` shuts down only the second one.
- `SettlementLedgerTest.tearDown()` sleeps 200 ms before `db.shutdown()`.
- Repositories and proxies are constructed directly in each test. Nothing here uses Spring injection.
