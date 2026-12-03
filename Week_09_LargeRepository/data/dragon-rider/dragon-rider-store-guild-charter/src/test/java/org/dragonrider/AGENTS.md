# dragonrider

Test root for the `org.dragonrider` package in the `dragon-rider-store-guild-charter` Maven module. This folder has no test classes of its own. All tests live in subfolders.

## Files

No files are directly in this folder.

## Subfolders

- `commonsconf/`: JUnit 4 tests for the Commons Configuration bridge: `DragonCharterTest`, `GuildCharterWithPropertyStoreTest`, and `PropertyStoreGuildCharterTest`. Look here when changing `DragonCharter`, its use in a `CompositeConfiguration`, or `PropertyStoreGuildCharter`.

## Test conventions

- Tests use JUnit 4 (`org.junit.Test`, `@Before`, `@Ignore`).
- Tests use `InMemoryPropertyStore`, so no external storage is needed. Each `@Before` creates fresh instances.
- `PropertyStoreGuildCharterTest` extends `PropertyStoreTestSupport` (package `org.dragonrider.test.propertystore`), which supplies `testedStore`, `READ_OK_FIXED`, and `UPDATE_OK`.

## Gotchas

- Each test reads a different config file, and each file must be on the test classpath:
  - `dragonrider-configuration.xml` (`DragonCharterTest`)
  - `dragonrider-properties.xml` (`GuildCharterWithPropertyStoreTest`)
  - `application.properties` (`PropertyStoreGuildCharterTest`)
- `PropertyStoreGuildCharterTest.initPropertyStore()` swallows `ConfigurationException` and may pass `null` to `PropertyStoreGuildCharter`. Setup failures can therefore show up later as unrelated test failures.
- `DragonCharterTest.testClearProperty` clears `"propInt"` but asserts `existProperty("myNewProp")` is false. It never checks the cleared key.
- Type checking is expected behavior: `DragonCharterTest` expects `setProperty("propInt", "hello")` to throw `InvalidPropertyTypeException`.
- `updateKOInvalidValue` and `updateOKProperties` in `PropertyStoreGuildCharterTest` are `@Ignore`d because fixed values are ignored and all properties are strings.
- `PropertyStoreGuildCharterTest.initializationKO` expects `IllegalStateException` when `existProperty` is called before a configuration is set.
