# store

Test classes and mock implementations for the `org.dragonrider.test.store` package. They exercise the `PropertyStore`, `RelicVault` and `DRAGONRIDERCacheManager` implementations against shared test support base classes.

## Files

- `AbstractCacheManagerTest.java`: JUnit test that runs `AbstractCacheManagerJUnitTest` steps (`testClear`, `testPutOK`, `testPutSeveral`, `testEvictOK`, `testPutAvoidDoublon`, `testEvictFeatureNotExist`) against an anonymous subclass returning a static `InMemoryCacheManager`. Also runs `PropertyStoreTestSupport` against `MockPropertyStore` and `RelicVaultTestSupport` against `MockRelicVault`, mainly for coverage. `testError` expects an `AssertionError` from `testUpdateEditPropertyValue`.
- `InMemoryCacheManager` usage: `InMemoryFeatureCache.java` extends `AbstractCacheManagerJUnitTest` and overrides `getCacheManager()` with a new `InMemoryCacheManager` per instance.
- `InMemoryEventStoreTest.java`: extends `EventRepositoryTestSupport`; `initRepository()` returns `new InMemoryEventRepository(60)`.
- `InMemoryPropertyStoreTest.java`: extends `PropertyStoreTestSupport`; `initPropertyStore()` returns `new InMemoryPropertyStore("test-dragonrider-features.xml")`. Overrides `existfilled` and `valueFixed` (expects `"a"` to exist with value `"AMER"`). Other tests cover constructors, `importPropertiesFromXmlFile`, `toJson`, `isEmpty`, `setProperties`, `listPropertyNames`, and `IllegalArgumentException` on null/empty/invalid input.
- `InMemoryRelicVaultTest.java`: extends `RelicVaultTestSupport`; `initStore()` returns `new InMemoryRelicVault("test-dragonrider-features.xml")`. Expects `IllegalArgumentException` for a missing or null file name.
- `MockPropertyStore.java`: implements `PropertyStore` with canned data. `existProperty` is true only for `"log"` and `"a"`; `readProperty("a")` returns `EstateScroll("a", "AMER")`; `readAllProperties` returns one entry unless `clear()` was called; other writes only log via SLF4J.
- `MockRelicVault.java`: implements `RelicVault` with canned data. `exist` is true only for `"first"`; `existGroup` is true only for `"GRP1"`; `readAll` returns one feature `"a"` unless `clear()` was called; other writes only log.

## Gotchas

- Test support classes (`PropertyStoreTestSupport`, `RelicVaultTestSupport`, `AbstractCacheManagerJUnitTest`, `EventRepositoryTestSupport`) live in other packages of `dragonrider-test`; the test logic is inherited, not defined here.
- `InMemoryPropertyStoreTest` and `InMemoryRelicVaultTest` load `test-dragonrider-features.xml` from the classpath. `invalid.xml` must not exist for the negative tests.
- `AbstractCacheManagerTest` shares a static `cacheManager` field across its test methods, so test order can affect state.
- `InMemoryPropertyStoreTest.testProperty` has no `@Test` annotation and does not run under JUnit.
- `InMemoryFeatureCache` has no `Test` suffix and may not be picked up by surefire's default includes.
- `MockPropertyStore` and `MockRelicVault` are mocks: `isEmpty()` always returns `false` in `MockPropertyStore`, so do not rely on it.
