# org

This folder is the `org` package root of the `dragon-rider-store-storm-forge` test sources. It holds no Java files of its own, and its only content is the `dragonrider/` package tree.

## Files

No files are directly in this folder.

## Subfolders

- `dragonrider/`: Root of the `org.dragonrider` test package for the StormForge module. Contains no test classes itself. Go to `dragonrider/stormforge/` for StormForge cache-manager tests and `dragonrider/stormforge/store/` for store tests.

## Gotchas

- This folder has no Java sources, so a test class search here returns nothing. The tests are under `dragonrider/stormforge/` and its `store/` subfolder.
- The base class `org.dragonrider.test.cache.AbstractCacheManagerJUnitTest` is not in this tree. Find its source elsewhere in the repository.
- The tests use JUnit 4 (`org.junit`), not JUnit 5.
