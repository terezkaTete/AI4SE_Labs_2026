# test

Parent folder for the JUnit test sources of the `org.dragonrider.test` package in the dragon-rider Maven project. It contains no test classes directly and groups the `security` and `store` test packages.

## Files

- None directly in this folder.

## Subfolders

- `security/`: Unit tests for the authorisation manager (`DefaultAuthorisationManager`) and the `AssertDragonRider` assertion helpers. Look here for permission or feature-assertion tests.
- `store/`: Tests and mock implementations for the `PropertyStore`, `RelicVault` and `DRAGONRIDERCacheManager` implementations, plus the in-memory event repository test. Look here for store or cache tests.

## Dependencies

- `AssertDragonRider`, `TestsDragonRiderConstants` and the test support base classes (`PropertyStoreTestSupport`, `RelicVaultTestSupport`, `AbstractCacheManagerJUnitTest`, `EventRepositoryTestSupport`) are in the `dragonrider-test` module, not in this folder.

## Gotchas

- Both subfolders load `test-dragonrider-features.xml` from the classpath. Their assertions depend on its fixed contents, so changing that file breaks tests in `security/` and `store/`.
- `store/InMemoryFeatureCache.java` has no `Test` suffix and may not be picked up by surefire's default includes.
- `store/InMemoryPropertyStoreTest.testProperty` has no `@Test` annotation and does not run under JUnit.
