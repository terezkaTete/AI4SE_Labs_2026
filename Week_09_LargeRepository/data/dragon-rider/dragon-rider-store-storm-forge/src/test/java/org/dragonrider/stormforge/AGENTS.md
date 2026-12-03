# stormforge

Test sources for the StormForge cache manager in the `dragonrider-store-storm-forge` module. The folder holds one JUnit 4 test that runs the shared cache-manager test suite against `CacheManagerStormForge`.

## Files

- `CacheManagerStormForgeTest.java`: extends `AbstractCacheManagerJUnitTest` (`org.dragonrider.test.cache`). `@BeforeClass public static setupStormForge()` creates `new CacheManagerStormForge()`. It overrides `protected DRAGONRIDERCacheManager getCacheManager()` (`org.dragonrider.cache`) to return that instance. All test cases are inherited from the base class.

## Dependencies

- `CacheManagerStormForge`: used without an import, so it must be in package `org.dragonrider.stormforge` in the module's main sources. Its source is not in this folder.
- `org.dragonrider.test.cache.AbstractCacheManagerJUnitTest`: shared test support that supplies the test cases.
- `org.dragonrider.cache.DRAGONRIDERCacheManager` and `javax.cache.CacheManager` (JSR-107 API, referenced in Javadoc).
- JUnit 4 (`org.junit.BeforeClass`).

## Gotchas

- The fixture is created once per class in `@BeforeClass`, so state is shared across the inherited tests.
- No config keys or init parameters are used. `CacheManagerStormForge` is instantiated through its no-arg constructor.
- The license header names module `dragonrider-store-runecoffer`, not this module. It looks copied from another module, so don't use it to identify this module.
- The class Javadoc contains the typo "feautres", and the `@author` tag has a stray `</a>`.
- Tests use JUnit 4 (`org.junit`), not JUnit 5.

## Subfolders

- `store/`: test classes for the StormForge property store and relic vault (`PropertyStoreStormForge`, `RelicVaultStormForge`). Look there when working on those stores' tests.
