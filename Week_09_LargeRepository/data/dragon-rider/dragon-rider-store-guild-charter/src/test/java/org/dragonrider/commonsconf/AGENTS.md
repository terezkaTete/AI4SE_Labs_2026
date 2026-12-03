# commonsconf

Unit tests for the Commons Configuration bridge to the DRAGONRIDER property store. They cover `DragonCharter` (a Commons `Configuration` backed by a `PropertyStore`), its use inside a `CompositeConfiguration`, and `PropertyStoreGuildCharter`, which implements the `PropertyStore` contract on top of Commons Configuration. Tests are JUnit 4 (`org.junit.Test`, `@Before`, `@Ignore`).

## Files

- `DragonCharterTest.java`: Tests `DragonCharter` against an `InMemoryPropertyStore("dragonrider-configuration.xml")`, injected via `setDragonRiderStore(...)`.
  - Covers `subset`, `getProperties`, `containsKey`, `isEmpty`, `addProperty`, `addPropertyDirect`, `setProperty`, `clearProperty`, `clear`, `getKeys`, `getInt`.
  - Expects `InvalidPropertyTypeException` when `setProperty("propInt", "hello")` is called.
  - Uses `PropertyNotFoundException` from the main code (imported, not asserted in the visible part).
- `GuildCharterWithPropertyStoreTest.java`: Builds `DragonCharter(new InMemoryPropertyStore("dragonrider-properties.xml"))` and adds it to a `CompositeConfiguration` with `setThrowExceptionOnMissing(true)`. Checks that `config.getString("e")` returns `"hello"` and that `getDragonRiderStore().readProperty("e").getDescription()` returns `"comment"`.
- `PropertyStoreGuildCharterTest.java`: Extends `PropertyStoreTestSupport` (from `org.dragonrider.test.propertystore`), which supplies `testedStore`, `READ_OK_FIXED`, and `UPDATE_OK`.
  - `initPropertyStore()` loads `PropertiesConfiguration("application.properties")` and passes it to `new PropertyStoreGuildCharter(conf)`.
  - `initializationOK` checks `setConfiguration`/`getConfiguration`.
  - `initializationKO` expects `IllegalStateException` when `existProperty` is called before a configuration is set.
  - `updateKOInvalidValue` and `updateOKProperties` are `@Ignore`d because fixed values are ignored and all properties are strings.
  - `readOKFixed` and `updateOK` use `PropertyLogLevel` with `LogLevel.ERROR` and `"INFO"`.

## Gotchas

- Config file names differ between tests: `dragonrider-configuration.xml` in `DragonCharterTest`, `dragonrider-properties.xml` in `GuildCharterWithPropertyStoreTest`, and `application.properties` in `PropertyStoreGuildCharterTest`. Each file must be on the test classpath.
- `PropertyStoreGuildCharterTest.initPropertyStore()` swallows `ConfigurationException` and may pass `null` to `PropertyStoreGuildCharter`.
- `DragonCharterTest.testClearProperty` asserts `pStore.existProperty("myNewProp")` is false, although it clears `"propInt"`. The assertion does not check the cleared key.
- `DragonCharterTest` asserts that `setProperty` with a wrong type throws, so type checking is part of the expected behavior.
- Tests rely on `InMemoryPropertyStore`, so no external storage is needed. Each `@Before` creates fresh instances.
