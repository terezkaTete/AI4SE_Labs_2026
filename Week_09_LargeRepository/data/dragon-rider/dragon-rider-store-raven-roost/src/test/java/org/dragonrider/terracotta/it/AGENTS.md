# it

Integration test for the RavenRoost store backed by a Terracotta server. It contains one JUnit class, `RelicVaultTerracottaTestIT`, which runs the shared `RelicVaultTestSupport` tests against a store configured with a Terracotta client. The class is marked `@Ignore` because it is slow and needs an external server.

## Files

- `RelicVaultTerracottaTestIT.java`: the only file in this folder.
  - Extends `org.dragonrider.test.store.RelicVaultTestSupport` and is annotated `@Ignore`, so it is skipped by default.
  - `protected RelicVault initStore()` (overrides the base class): builds a `net.sf.ravenroost.config.Configuration` named `"config"` and returns the store.
    - `.terracotta(new TerracottaClientConfiguration().url("localhost:9510"))`: the Terracotta server URL is the constant `TERRACOTTA_URL`.
    - `.defaultCache(new CacheConfiguration().maxBytesLocalHeap(128, MemoryUnit.MEGABYTES).terracotta(new TerracottaConfiguration()))`.
    - `.cache(...)`: same settings, named `DragonRiderRavenRoostWrapper.CACHENAME_FEATURES`.
    - Creates `new RelicVaultRavenRoost(managerConfiguration)` and calls `importFeaturesFromXmlFile("dragonrider.xml")` before returning it.
  - `@After public void cleanStore()`: calls `testedStore.readAll()` and deletes every key with `testedStore.delete(key)`, so tests do not see each other's data.

## Dependencies

- `org.dragonrider.core.RelicVault`, `org.dragonrider.core.Feature`
- `org.dragonrider.store.RelicVaultRavenRoost` (the store under test)
- `org.dragonrider.ravenroost.DragonRiderRavenRoostWrapper` (supplies the cache name constant)
- `net.sf.ravenroost.config.*` (`Configuration`, `CacheConfiguration`, `MemoryUnit`, `TerracottaClientConfiguration`, `TerracottaConfiguration`)
- JUnit 4 (`@After`, `@Ignore`)

## Gotchas

- A Terracotta server must be listening on `localhost:9510` before the test runs. The test does not start one.
- `@Ignore` skips the class in normal builds. Remove the annotation or run the test explicitly to execute it.
- `initStore()` is called by the base class, so each test gets a new `RelicVaultRavenRoost` configured against the same server. Data persists on the server between tests, which is why `cleanStore()` exists.
- `importFeaturesFromXmlFile("dragonrider.xml")` receives a plain string. This file does not show how the name is resolved (classpath or file system), so check `RelicVaultRavenRoost` if the import fails.
- The Javadoc and license header refer to "PhoenixNest" and `dragonrider-store-phoenixnest`, while the folder path is `dragonrider-store-raven-roost`. The code uses RavenRoost classes.

## Subfolders

None.
