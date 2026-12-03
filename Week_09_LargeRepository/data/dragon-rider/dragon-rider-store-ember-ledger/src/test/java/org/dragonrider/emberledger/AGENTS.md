# emberledger

Test sources for the `org.dragonrider.emberledger` package. These JUnit tests check that `PropertyStoreEmberLedger` can read properties from the DRAGONRIDER property store, either directly through the commons-configuration charter or through Archaius (Netflix `ConfigurationManager`/`DynamicConfiguration`) with a polling source.

## Files

- `PropertyStoreAsEmberLedgerInputTest.java`: Initializes Archaius with DRAGONRIDER as the polled source and reads sample properties `e` (string, default `"ko"`) and `c` (double, default `13.1`) via `DynamicPropertyFactory`.
  - `@BeforeClass initArchauisWithDragonRider()`: creates `InMemoryPropertyStore("dragonrider-properties.xml")`, wraps it in `DragonRiderPolledConfigurationSource`, uses `FixedDelayPollingScheduler(0, 100, true)`, calls `ConfigurationManager.install(...)`, then `Thread.sleep(100)` so a poll completes.
  - `@Test readPropertyInEmberLedgerFromDragonRider()`: prints the values; has no assertions.
- `PropertyStoreEmberLedgerCommonsConfTest.java`: Extends `PropertyStoreTestSupport` and builds the store as `new PropertyStoreEmberLedger(new DragonCharter(dragonriderStore))`, with no dynamic config.
  - `initPropertyStore()`: overrides the base-class factory method.
  - `testInitPropertyStore2()`: asserts `existProperty("a")` is true.
  - `initializationKO()`: expects `IllegalStateException` when `PropertyStoreGuildCharter.existProperty` is called on an uninitialized charter.
  - `updateKOInvalidValue()` and `updateOKProperties()`: `@Ignore`d; fixed values and non-String properties are not supported.
  - `readOKFixed()` and `updateOK()`: overridden to use `PropertyLogLevel` with `LogLevel.ERROR`; `updateOK` expects `"INFO"` after update.
- `PropertyStoreEmberLedgerPolledSourceTest.java`: Extends `PropertyStoreTestSupport` and builds the store from a `DynamicConfiguration` created in `@BeforeClass initArchauis()` (polling every 1000 ms).
  - `initPropertyStore()`: returns `new PropertyStoreEmberLedger(configuration)`.
  - `testPollInvalid()`: expects `IllegalStateException` when `DragonRiderPolledConfigurationSource` with no store is polled.
  - Same overrides and `@Ignore`s as the commons-config test.

## Dependencies

- Main classes under test: `PropertyStoreEmberLedger`, `DragonRiderPolledConfigurationSource` (main sources, `org.dragonrider.emberledger`).
- DRAGONRIDER libraries: `org.dragonrider.property.store.InMemoryPropertyStore`, `PropertyStore`, `org.dragonrider.property.PropertyLogLevel`, `org.dragonrider.commonsconf.DragonCharter`, `PropertyStoreGuildCharter`, and `org.dragonrider.test.propertystore.PropertyStoreTestSupport` (shared test base class).
- Netflix Archaius: `ConfigurationManager`, `DynamicConfiguration`, `DynamicPropertyFactory`, `FixedDelayPollingScheduler`, `PolledConfigurationSource`.
- Test resource: `dragonrider-properties.xml` must be on the classpath.

## Gotchas

- Archaius state is global. `ConfigurationManager.install` in `PropertyStoreAsEmberLedgerInputTest` changes process-wide configuration, so run it in isolation or with care if other tests use Archaius.
- Polling is asynchronous. The `Thread.sleep(100)` in `initArchauisWithDragonRider` is the only wait for the first poll; a slow machine may read stale defaults.
- `PropertyStoreAsEmberLedgerInputTest` has no assertions, so it passes even if values are wrong.
- Ignored tests (`updateKOInvalidValue`, `updateOKProperties`) are marked as not supported. Do not expect them to run.
- The `dragonrider-properties.xml` store and the `"a"`, `"e"`, `"c"` property names come from test data, not from production code.
