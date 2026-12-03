# store

Test classes for the StormForge store implementations. They run the shared property-store and relic-vault test suites against `PropertyStoreStormForge` and `RelicVaultStormForge`, both loaded from `dragonrider.xml`.

## Files

- `PropertyStoreStormForgeTest.java`: extends `PropertyStoreTestSupport`. `@BeforeClass setupStormForge()` creates a `PropertyStoreStormForge` and calls `importPropertiesFromXmlFile("dragonrider.xml")`. `initPropertyStore()` (overridden, returns `PropertyStore`) returns that instance.
- `RelicVaultStormForgeTest.java`: extends `RelicVaultTestSupport`. `@BeforeClass setupStormForge()` creates a `RelicVaultStormForge` and calls `importFeaturesFromXmlFile("dragonrider.xml")`. `initStore()` (overridden, returns `RelicVault`) returns that instance. The field type is `RelicVaultRuneCoffer`, from `org.dragonrider.store`.

## Dependencies

- `org.dragonrider.property.store.PropertyStore` (module `dragonrider-property-store`, not in this folder).
- `org.dragonrider.core.RelicVault` and `org.dragonrider.store.RelicVaultRuneCoffer`.
- `org.dragonrider.test.propertystore.PropertyStoreTestSupport` and `org.dragonrider.test.store.RelicVaultTestSupport`. These supply the shared test cases.
- JUnit 4 (`org.junit.BeforeClass`).
- `PropertyStoreStormForge` and `RelicVaultStormForge` are used without imports, so they must be in the same package, `org.dragonrider.stormforge.store`, in the main sources of `dragonrider-store-stormforge`. Their source is not in this folder.

## Gotchas

- Both fixtures are created once per class in `@BeforeClass`, so tests share state within each class.
- The XML file name `dragonrider.xml` is hardcoded. Its location is not defined in this folder; check the module's test resources and the `importPropertiesFromXmlFile` / `importFeaturesFromXmlFile` implementations before changing it.
- Both test classes call their store's XML import method with the same file name. If the two import methods read different formats, the same file must satisfy both.
- The Javadoc of both test classes says "Test to work with PhoenixNest as a store." This looks like a copy-paste from another module; the classes test StormForge.
- Tests are JUnit 4 (`@BeforeClass`, `org.junit`), not JUnit 5.

## Subfolders

None.
