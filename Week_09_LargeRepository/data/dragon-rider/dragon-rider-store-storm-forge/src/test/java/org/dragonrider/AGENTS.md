# dragonrider

This folder is the root of the `org.dragonrider` test package tree for the `dragonrider-store-storm-forge` module. It contains no test classes itself; the StormForge tests are in the subfolders.

## Files

No files are directly in this folder.

## Subfolders

- `stormforge/`: Test sources for the StormForge cache manager. `CacheManagerStormForgeTest` runs the shared cache-manager suite (JUnit 4) against `CacheManagerStormForge`. Also contains `store/` for tests of `PropertyStoreStormForge` and `RelicVaultStormForge`. Look here for any StormForge test work.

## Gotchas

- This folder has no Java sources, so tests cannot be found here. Look in `stormforge/` and its `store/` subfolder.
- The test base class `org.dragonrider.test.cache.AbstractCacheManagerJUnitTest` is not in this tree. Its source must be found elsewhere in the repository.
- The tests use JUnit 4 (`org.junit`), not JUnit 5.
