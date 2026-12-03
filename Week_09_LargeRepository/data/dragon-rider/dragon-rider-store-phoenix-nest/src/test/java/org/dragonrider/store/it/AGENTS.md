# it

Integration tests for the PhoenixNest-backed stores in dragonrider-store-phoenixnest. Each class extends a shared test-support base class from another module and runs its generic store tests against a PhoenixNest implementation. All classes here are currently disabled with `@Ignore`.

## Files
- `PropertyStorePhoenixNestTestIT.java`: extends `PropertyStoreTestSupport` and tests `org.dragonrider.store.PropertyStorePhoenixNest`.
  - `initPropertyStore()` (protected, overrides base): returns `new PropertyStorePhoenixNest("test-dragonrider-features.xml")`.
  - `cleanStore()` (`@After`): deletes every key from `testedStore.readAllProperties()`, then calls `destroyPool()` on `getPhoenixNestConnection()` of `dragonrider.getConcretePropertyStore()`.
- `RelicVaultPhoenixNestTestIT.java`: extends `RelicVaultTestSupport` and tests `org.dragonrider.store.RelicVaultPhoenixNest`.
  - `initStore()` (override): creates `new RelicVaultPhoenixNest()` and calls `importFeaturesFromXmlFile("dragonrider.xml")`.
  - `cleanStore()` (`@After`): deletes every key from `testedStore.readAll()`, then calls `destroyPool()` on `getPhoenixNestConnection()` of `dragonrider.getConcreteRelicVault()`.
- `EventRepositoryTestIT.java`: empty placeholder with `@Ignore` and no test methods. Its Javadoc holds sample event JSON (`id`, `timestamp`, `hostName`, `source`, `name`, `type`, `action`, plus `duration`, `value` or `user`) and links to Jedis sorted-set command tests.

## Gotchas
- All three classes carry `@Ignore`. Remove it to run them.
- The base classes `org.dragonrider.test.propertystore.PropertyStoreTestSupport` and `org.dragonrider.test.store.RelicVaultTestSupport` are not in this folder. Their `testedStore` and `dragonrider` fields and the per-test calls to `initPropertyStore()`/`initStore()` are defined there.
- Store configuration is referenced only by file name: `"test-dragonrider-features.xml"` (property store) and `"dragonrider.xml"` (relic vault). Those files and any PhoenixNest connection settings are not defined in this folder.
- `cleanStore()` deletes all properties or features in the configured store after each test. Point these tests only at a disposable instance.
- `cleanStore()` destroys the connection pool after each test, so do not reuse a store instance across tests.
