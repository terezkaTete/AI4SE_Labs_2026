# dragonrider

This folder is the root test-source package `org/dragonrider` of the `dragon-rider-store-raven-roost` module. It contains no test classes itself. Its subfolders hold the RavenRoost cache, store, and Terracotta tests.

## Files

- No files directly in this folder.

## Subfolders

- `cache/`: Unit tests for the RavenRoost feature/property cache provider (`FeatureCacheProviderRavenRoost`). Look here for cache-manager contract tests and cache update behaviour.
- `store/`: JUnit 4 tests for the RavenRoost `PropertyStore` and `RelicVault` implementations, plus their XML config resources. Look here for store constructor, import, and cleanup behaviour.
- `terracotta/`: Test package for Terracotta-backed storage. It contains no test classes directly; the integration test `RelicVaultTerracottaTestIT` lives in its `it/` subfolder and is `@Ignore`d by default. See `terracotta/AGENTS.md` for details.

## Gotchas

- Nothing in this folder itself needs configuring. Test support classes shared by the subfolders are in the `org.dragonrider.test` package, and the subfolder AGENTS.md files describe the details.
