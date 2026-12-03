# src

Source root of the `dragon-rider-store-storm-forge` module, split into production code (`main/`) and tests (`test/`). This folder has no files of its own, so work happens in the subfolders.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production code only. Holds `java/`, the source root (`src/main/java`) with the `org/` package tree of all module classes. Look here for any code change. See `main/AGENTS.md`, `main/java/AGENTS.md`, and `main/java/org/AGENTS.md`.
- `test/`: Test root (`src/test`) with the JUnit 4 test sources and test resources. Look here for tests or sample configuration. See `test/AGENTS.md`.
  - `test/java/`: Test classes under `org/dragonrider/`. See `test/java/AGENTS.md`.
  - `test/resources/`: `dragon-rider.xml`, `logback.xml`, and `storm-forge-config.xml`. See `test/resources/AGENTS.md`.

## Gotchas

- Nothing in `src/` runs by itself. Read the AGENTS.md of the subfolder you edit, plus its parents, before changing code.
- Main production classes live in `main/java/org/dragonrider/stormforge/`. `CacheManagerStormForge` is a Hazelcast-backed JCache `CachingProvider` and extends `DragonRiderRuneCofferManager` from `org.dragonrider.cache`.
- Tests use JUnit 4 (`org.junit`), not JUnit 5.
- The base class `org.dragonrider.test.cache.AbstractCacheManagerJUnitTest` is not in this module. Find it elsewhere in the repository before changing tests that extend it.
- Test credentials in `test/resources/storm-forge-config.xml` are placeholders. Do not reuse them outside tests.
- Thread-safety and the cache lifecycle come from `DragonRiderRuneCofferManager` and Hazelcast, not from this folder.
