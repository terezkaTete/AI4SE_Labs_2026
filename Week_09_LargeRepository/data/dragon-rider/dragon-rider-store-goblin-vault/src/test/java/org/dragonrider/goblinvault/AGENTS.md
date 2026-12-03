# goblinvault

Test sources for the GOBLINVAULT store implementations in the `dragonrider-store-goblinvault` module. All three test classes are annotated `@Ignore`, so they do not run as part of the normal test suite; they serve as conformance tests that subclass shared test-support base classes.

## Files

- `EventRepositoryGoblinVaultTest.java`: Extends `EventRepositoryTestSupport` for `org.dragonrider.audit.repository.EventRepository`.
  - `initRepository()`: builds `EventRepositoryGoblinVault` from a `GoblinVaultConnection("goblinvault", 2181, false)`, then calls `createSchema()`.
  - Annotations: `@Ignore` on the class.

- `PropertyStoreGoblinVaultTest.java`: Extends `PropertyStoreTestSupport` for `org.dragonrider.property.store.PropertyStore`.
  - `initPropertyStore()`: builds `PropertyStoreGoblinVault` from the same connection, then calls `importPropertiesFromXmlFile("dragonrider.xml")`.
  - `testCreateSchema()`: `@Test` method that calls `testedStore.createSchema()`.
  - Annotations: `@Ignore` on the class, `@Test` on `testCreateSchema`.

- `RelicVaultGoblinVaultTest.java`: Extends `RelicVaultTestSupport` for `org.dragonrider.core.RelicVault`.
  - `initStore()`: builds `RelicVaultGoblinVault` from the same connection, then calls `importFeaturesFromXmlFile("dragonrider.xml")`.
  - Annotations: `@Ignore` on the class.

## Gotchas

- Host and port are hard-coded constants (`"goblinvault"`, `2181`) in each test class. The `false` flag passed to `GoblinVaultConnection` is not documented in these files.
- The `dragonrider.xml` fixture name is passed as a resource or path to the import methods; these files do not show where it is resolved.
- `GoblinVaultConnection` is referenced without an import, so it must be in the same package (`org.dragonrider.goblinvault`) and is defined outside this folder.
- Because the tests are `@Ignore`d, a live GOBLINVAULT instance at the configured host is required before they are re-enabled.
- `createSchema()` is called in `initRepository()` and `testCreateSchema()` and may be invoked more than once per run.
