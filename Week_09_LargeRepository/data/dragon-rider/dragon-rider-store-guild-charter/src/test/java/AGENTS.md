# java

Java test source root for the `dragon-rider-store-guild-charter` Maven module (`src/test/java`). This folder has no test classes of its own. All tests are under the package tree below it, and they use JUnit 4 and run against an in-memory property store.

## Files

None directly in this folder.

## Subfolders

- `org/`: Test root for the `org` package tree. It has no test classes of its own. Its only subfolder is `org/dragonrider/`, which holds the tests. Read `org/AGENTS.md` and the AGENTS.md files below it before changing any test.

## Conventions

- Tests use JUnit 4 (`org.junit.Test`, `@Before`, `@Ignore`).
- Tests run against `InMemoryPropertyStore`, so no external storage is needed. Each `@Before` creates fresh instances.

## Gotchas

- Each test class loads a different config file, and that file must be on the test classpath: `dragonrider-configuration.xml`, `dragonrider-properties.xml`, or `application.properties`. Check which file a test class expects before moving or renaming resources.
- `PropertyStoreGuildCharterTest.initPropertyStore()` swallows `ConfigurationException` and may pass `null` to `PropertyStoreGuildCharter`. A setup failure can therefore show up as an unrelated test failure later, so check setup first.
- Two tests in `PropertyStoreGuildCharterTest` (`updateKOInvalidValue`, `updateOKProperties`) are `@Ignore`d.
- Details for each test class are in `org/dragonrider/AGENTS.md` and its subfolders.
