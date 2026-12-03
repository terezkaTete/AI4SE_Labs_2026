# test

This folder is the test root (`src/test`) of the `dragon-rider-store-storm-forge` module in the dragon-rider Maven project. It holds the Java test sources and the test resources, and has no files of its own.

## Files

No files are directly in this folder.

## Subfolders

- `java/`: Java test source root (`src/test/java`). Contains all test classes under `org/dragonrider/`. Look here for JUnit tests. See `java/AGENTS.md`.
- `resources/`: Test config and logging files: `dragon-rider.xml`, `logback.xml`, `storm-forge-config.xml`. Look here when a test needs sample configuration. See `resources/AGENTS.md`.

## Gotchas

- Test classes are not in this folder. Search `java/org/dragonrider/stormforge/` for StormForge cache-manager tests and `java/org/dragonrider/stormforge/store/` for store tests.
- Tests use JUnit 4 (`org.junit`), not JUnit 5.
- The base class `org.dragonrider.test.cache.AbstractCacheManagerJUnitTest` is not in this module. Find its source elsewhere in the repository before changing tests that extend it.
- `storm-forge-config.xml` is only a default if the loader looks for that filename. The loaders are not in this folder.
- `dragon-rider.xml` uses a relative schema path (`../../main/resources/dragon-rider-1.4.0.xsd`), so schema validation resolves only from its location.
- `dragon-rider.xml` features `second` and `third` are `enable="false"`. Tests that expect them active must override this.
- Credentials in `storm-forge-config.xml` are test placeholders. Do not reuse them outside tests.
- `logback.xml` logs only to the console and has no file appender.
