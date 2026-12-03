# test

Test source tree for the `dragon-rider-store-guild-charter` Maven module (`src/test`). This folder has no files of its own. The JUnit 4 tests live under `java/`, and the sample configuration they load lives under `resources/`.

## Files

None directly in this folder.

## Subfolders

- `java/`: JUnit 4 test sources under `org/dragonrider/`, run against `InMemoryPropertyStore`. Look here when adding or changing tests, and read `java/AGENTS.md` first.
- `resources/`: Sample `application.properties`, `dragon-rider-configuration.xml`, and `dragon-rider-properties.xml` used by the tests. Look here when a test needs config input or a key's value or type.

## Gotchas

- Test classes load one of `dragonrider-configuration.xml`, `dragonrider-properties.xml`, or `application.properties`, and that file must be on the test classpath. Check which file a class expects before moving or renaming resources.
- `PropertyStoreGuildCharterTest.initPropertyStore()` swallows `ConfigurationException` and may leave `null` for `PropertyStoreGuildCharter`. A setup failure can therefore appear as an unrelated test failure.
- The `@Ignore`d tests in `PropertyStoreGuildCharterTest` are `updateKOInvalidValue` and `updateOKProperties`.
- The XML files in `resources/` reference the schema by relative path (`../../main/resources/dragon-rider-1.4.0.xsd`), so they resolve only from this folder layout.
