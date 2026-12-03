# dragonrider

This folder is the test root for the `org.dragonrider` package tree under `src/test/java`. It contains no test classes of its own, so look in the subfolder for the actual tests.

## Subfolders

- `emberledger/`: JUnit tests for `org.dragonrider.emberledger` (`PropertyStoreEmberLedger`, `DragonRiderPolledConfigurationSource`). Covers the commons-configuration path and the Archaius polled-source path. Look here for anything about reading DRAGONRIDER properties into the ember ledger.

## Gotchas

- Archaius configuration is process-wide. `ConfigurationManager.install` in `emberledger/PropertyStoreAsEmberLedgerInputTest` affects every test in the same JVM, so run it in isolation or with care when other tests use Archaius.
- Test data is fixed: `dragonrider-properties.xml` must be on the test classpath, and the property names `a`, `e`, and `c` come from that test data, not from production code.
- Polling is asynchronous. The only wait for the first poll is `Thread.sleep(100)` in `initArchauisWithDragonRider`, so a slow machine may read stale defaults.
- `PropertyStoreAsEmberLedgerInputTest` has no assertions and passes even when values are wrong.
- `@Ignore`d tests (`updateKOInvalidValue`, `updateOKProperties`) are marked as unsupported. Do not expect them to run.
