# test

Test sources for the TitanVault store module: JUnit test classes that run the shared store test suites from `dragonrider-test` against the TitanVault-backed `PropertyStore` and `RelicVault` implementations. Both classes are annotated `@Ignore`, so they do not run as-is and need a live TitanVault server.

## Important files

- `PropertyStoreTitanVaultTest.java`: extends `PropertyStoreTestSupport`. Overrides `initPropertyStore()` to build a shared static `TitanVaultConnection` (node `127.0.0.1`, user `Administrator`, password `password`, property bucket `dragonriderProperties`), create a `PropertyStoreTitanVault`, call `clear()`, and import `test-dragonrider-features.xml` via `importPropertiesFromXmlFile(...)`. Uses `org.dragonrider.property.store.PropertyStore`.
- `RelicVaultTitanVaultTest.java`: extends `RelicVaultTestSupport`. Overrides `initStore()` to build a shared static `TitanVaultConnection` (node `127.0.0.1`, user `Administrator`, password `password`, feature bucket `dragonriderFeatures`), create a `RelicVaultTitanVault`, call `clear()`, and import `dragonrider.xml` via `importFeaturesFromXmlFile(...)`. Returns a `org.dragonrider.core.RelicVault`.

## Collaborating classes

- `org.dragonrider.titanvault.TitanVaultConnection`: fluent builder with `addNode(...)`, `userName(...)`, `password(...)`, `propertyBucketName(...)`, `featureBucketName(...)`.
- `org.dragonrider.titanvault.store.PropertyStoreTitanVault` and `org.dragonrider.titanvault.store.RelicVaultTitanVault`: the implementations under test (main sources).
- `org.dragonrider.test.propertystore.PropertyStoreTestSupport` and `org.dragonrider.test.store.RelicVaultTestSupport`: abstract base classes from the shared test module that define the test cases.

## Gotchas

- Both classes are `@Ignore`d. Remove the annotation or run them through a suite that includes them only when a TitanVault instance is reachable.
- Connection settings (host `127.0.0.1`, credentials `Administrator`/`password`, bucket names) are hardcoded in each `initX()` method. Change them there, not in a config file.
- The connection is cached in a `private static` field, so it is shared across tests in the same JVM. Only the first call creates it; later calls reuse it.
- `initPropertyStore()` and `initStore()` run `clear()` before every import, so the target buckets are wiped. Do not point these tests at data you need to keep.
- The seed files `test-dragonrider-features.xml` and `dragonrider.xml` are loaded by relative name. They must be on the classpath, or the import fails.
