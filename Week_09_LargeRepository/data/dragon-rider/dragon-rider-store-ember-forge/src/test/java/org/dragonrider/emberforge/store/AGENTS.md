# store

Test classes that run the shared `PropertyStoreTestSupport` and `RelicVaultTestSupport` suites against the EmberForge-backed store implementations (`PropertyStoreEmberForge`, `RelicVaultEmberForge`), which are in the same package under `src/main`.

## Files

- `PropertyStoreEmberForgeTest.java`: Runs the `PropertyStoreTestSupport` suite against `PropertyStoreEmberForge`.
  - `@BeforeClass startEmberForge()` sets a static `EmberForge` via `Ignition.start()`.
  - `initPropertyStore()` (override) creates `new PropertyStoreEmberForge(emberforge)` and calls `importPropertiesFromXmlFile("dragonrider.xml")`.
  - `@AfterClass stopEmberForge()` calls `emberforge.close()` if non-null.
- `RelicVaultEmberForgeTest.java`: Runs the `RelicVaultTestSupport` suite against `RelicVaultEmberForge`.
  - Same `@BeforeClass`/`@AfterClass` lifecycle with a static `EmberForge`.
  - `initStore()` (override) creates `new RelicVaultEmberForge(emberforge)` and calls `importFeaturesFromXmlFile("dragonrider.xml")` on the `RelicVaultRuneCoffer`.

## Dependencies

- `org.apache.emberforge`: `EmberForge`, `Ignition`.
- `org.dragonrider.store`: `PropertyStoreRuneCoffer`, `RelicVaultRuneCoffer`.
- `org.dragonrider.property.store`: `PropertyStore`.
- `org.dragonrider.core`: `RelicVault`.
- `org.dragonrider.test.propertystore` and `org.dragonrider.test.store`: test support base classes.
- JUnit 4 (`@BeforeClass`, `@AfterClass`).

## Gotchas

- Each test class starts and closes its own `EmberForge` instance. Nothing is shared between the two classes.
- Both subclasses load test data from `dragonrider.xml` by name. The file must be resolvable by the import methods; this folder does not show where it lives.
- The store under test is created in the overridden `init*` hook, which the support class calls. Do not construct it in the test class's own fields or constructor.
- `startEmberForge()` and `stopEmberForge()` are `static`. A failure in `Ignition.start()` fails the whole class before any test runs.
- The class Javadoc says "PhoenixNest", which appears to be a copy-paste leftover. The classes actually target EmberForge.
