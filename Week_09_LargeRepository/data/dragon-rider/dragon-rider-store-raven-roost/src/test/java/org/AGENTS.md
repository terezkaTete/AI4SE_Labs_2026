# org

This folder is the root of the test-source tree for the `dragon-rider-store-raven-roost` module under `org/`. It contains no test classes or resources itself; all tests sit in the package below.

## Files

- No files directly in this folder.

## Subfolders

- `dragonrider/`: The `org.dragonrider` test package, with RavenRoost cache, store, and Terracotta tests. Look here for any test under `org/`. See `dragonrider/AGENTS.md` for its subfolders.
  - `cache/`: Tests for `FeatureCacheProviderRavenRoost` (feature/property cache). Look here for cache-manager contract and cache update behaviour.
  - `store/`: JUnit 4 tests for the RavenRoost `PropertyStore` and `RelicVault` implementations, plus XML config resources. Look here for constructor, import, and cleanup behaviour.
  - `terracotta/`: Terracotta-backed storage tests. No test classes directly; the `@Ignore`d integration test `RelicVaultTerracottaTestIT` is in its `it/` subfolder.

## Gotchas

- Do not add test classes directly under `org/`. Put them in the matching subfolder of `dragonrider/`.
- Shared test support classes are in the `org.dragonrider.test` package, not in this folder.
