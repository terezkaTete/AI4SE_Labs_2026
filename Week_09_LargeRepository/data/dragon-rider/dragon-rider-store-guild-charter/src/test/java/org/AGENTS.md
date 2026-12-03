# org

Test root for the `org` package tree under `src/test/java` in the `dragon-rider-store-guild-charter` Maven module. This folder has no test classes or helper files of its own. The tests are in the `org.dragonrider` subfolder.

## Files

None directly in this folder.

## Subfolders

- `dragonrider/`: Test root for `org.dragonrider`. Contains the `commonsconf/` tests for the Commons Configuration bridge (`DragonCharter`, `PropertyStoreGuildCharter`). Look here for any test change in the `org.dragonrider` package. Read `dragonrider/AGENTS.md` for the test conventions and gotchas.

## Conventions

- Tests use JUnit 4 (`org.junit.Test`, `@Before`, `@Ignore`).
- Tests run against `InMemoryPropertyStore`, so no external storage is needed. Each `@Before` creates fresh instances.
- `PropertyStoreGuildCharterTest` extends `PropertyStoreTestSupport` (package `org.dragonrider.test.propertystore`), which supplies `testedStore`, `READ_OK_FIXED`, and `UPDATE_OK`.

## Gotchas

- Each test class loads a different config file, and that file must be on the test classpath:
  - `dragonrider-configuration.xml` (`DragonCharterTest`)
  - `dragonrider-properties.xml` (`GuildCharterWithPropertyStoreTest`)
  - `application.properties` (`PropertyStoreGuildCharterTest`)
- `PropertyStoreGuildCharterTest.initPropertyStore()` swallows `ConfigurationException` and may pass `null` to `PropertyStoreGuildCharter`. A setup failure can therefore appear as an unrelated test failure later.
- `DragonCharterTest.testClearProperty` clears `"propInt"` but checks `existProperty("myNewProp")`, not the cleared key.
- Two tests in `PropertyStoreGuildCharterTest` (`updateKOInvalidValue`, `updateOKProperties`) are `@Ignore`d because fixed values are ignored and all properties are strings.
