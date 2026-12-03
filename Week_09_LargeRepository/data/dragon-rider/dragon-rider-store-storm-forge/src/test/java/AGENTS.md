# java

This folder is the Java test source root (`src/test/java`) of the `dragon-rider-store-storm-forge` module in the dragon-rider Maven project. It has no Java files of its own; all test classes live under the `org/` package tree.

## Files

No files are directly in this folder.

## Subfolders

- `org/`: Package root for the test sources. Contains only the `dragonrider/` package tree. See `org/AGENTS.md` for the subfolder map, and go to `org/dragonrider/stormforge/` for StormForge cache-manager tests and `org/dragonrider/stormforge/store/` for store tests.

## Gotchas

- Searching this folder for test classes returns nothing. Start searching in `org/dragonrider/stormforge/` instead.
- Tests are written with JUnit 4 (`org.junit`), not JUnit 5.
- The base class `org.dragonrider.test.cache.AbstractCacheManagerJUnitTest` is not in this module's test tree. Find its source elsewhere in the repository before changing tests that extend it.
