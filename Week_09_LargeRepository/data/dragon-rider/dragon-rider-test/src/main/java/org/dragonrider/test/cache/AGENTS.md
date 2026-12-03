# cache

Test-support base classes for exercising `DRAGONRIDERCacheManager` implementations with ad hoc (JUnit 4) tests. Concrete cache-manager test classes extend these to run the shared behavioural checks against their own implementation.

## Files

- `AbstractCacheManagerJUnitTest.java` - abstract JUnit 4 test class (`public abstract class`) that runs the shared cache-manager checks.
  - `protected abstract DRAGONRIDERCacheManager getCacheManager()` - subclasses supply the implementation under test.
  - `@Before initialize()` - assigns the field `cacheManager = getCacheManager()`.
  - `@After clean()` - calls `clearFeatures()` and `clearProperties()` on the manager.
  - `@Test` methods:
    - `testPutOK`, `testPutSeveral`, `testPutAvoidDoublon` - `putFeature` adds features and does not store duplicates by name.
    - `testEvictOK`, `testEvictFeatureNotExist` - `evictFeature(name)` removes a feature; evicting a missing name must not fail.
    - `testClear` - `clearFeatures()` empties `listCachedFeatureNames()`.
  - Uses `org.dragonrider.core.Feature` (constructor `Feature(name, enabled, description)`, `getUid()`) and `org.dragonrider.cache.DRAGONRIDERCacheManager` (from the core/cache modules).
- `package-info.java` - package Javadoc describing the folder as superclasses for AdHoc CacheManager tests.

## Gotchas

- This folder contains no concrete tests; the abstract class is not run by itself. Create a subclass in a sibling test package that implements `getCacheManager()`.
- The `clean()` hook runs only after each test, and only clears features and properties through the manager returned by `getCacheManager()`. Each call to `getCacheManager()` must return a manager backed by the same store, or the `@Before`/`@After` state will not line up with the test assertions. If the implementation returns a fresh instance each time, `initialize()` and the assertions may diverge.
- `testPutAvoidDoublon` and the other tests assume an empty cache at start (`isEmpty()` assertions), so the implementation must start clean.
- Feature identity is based on the name used in `listCachedFeatureNames()`; tests compare against `ff.getUid()` in one place and against the literal `"ff"` in others, so these match only when `getUid()` equals the name.
- The license header in `package-info.java` names module `dragonrider-core`, while the test class header names `dragonrider-test`. This is a copy/paste inconsistency in the source, not a runtime concern.
