# test

Test-support package for the dragon-rider core module. It holds shared assertion helpers, test constants, and the base classes that the `audit`, `cache`, `propertystore`, `security`, and `store` subfolders build on. Concrete store, cache, and repository tests extend these classes.

## Files

- `AssertDragonRider.java`: fluent assertion helper wrapping a `DragonRider` instance. Constructor `AssertDragonRider(DragonRider)`. Methods all return `this` and call `waitSomeSeconds()` after each check:
  - Features: `assertThatFeatureExist`, `assertThatFeatureDoesNotExist`, `assertThatFeatureFlipped`, `assertThatFeatureNotFlipped`, `assertThatFeatureHasRole`
  - Users: `assertThatCurrentUserIsAllowedOnFeature`, `assertThatCurrentUserIsNotAllowedOnFeature`
  - Properties: `assertThatPropertyExist`, `assertThatPropertyDoesNotExist`, `assertThatPropertyStoreHasSize`
  - Store size: `assertThatStoreHasSize(int)`, `assertThatStoreHasNumberOfGroups(int)`
  - `setPause(int)` sets the delay used by `waitSomeSeconds()`. The default is `0`.
  - Uses `org.dragonrider.DragonRider`, `org.dragonrider.property.Property`, and JUnit 4 `Assert`.
- `TestsDragonRiderConstants.java`: shared fixture constants for the test dataset. Includes `EXPECTED_FEATURES_NUMBERS` (5), feature names `F1`-`F4` and `AWESOME`, groups `G0` and `G1`, roles `ROLE_USER`, `ROLE_ADMIN`, `ROLE_TEST`, `ROLE_NEW`, invalid IDs `F_DOESNOTEXIST` and `G_DOESNOTEXIST`, and `TEST_FEATURES_FILE` (`test-dragonrider-features.xml`). Private constructor, not instantiable.
- `package-info.java`: package Javadoc only.

## Subfolders

- `audit/`: `EventRepositoryTestSupport`, the abstract base for `EventRepository` tests. Look here for audit or event-history tests.
- `cache/`: `AbstractCacheManagerJUnitTest`, the abstract base for `DRAGONRIDERCacheManager` tests. Look here for cache behaviour tests.
- `propertystore/`: `PropertyStoreTestSupport`, the abstract base for `PropertyStore` tests. Look here for property store tests.
- `security/`: `DefaultAuthorisationManager`, an in-memory `AuthorizationsManager` for permission tests.
- `store/`: `RelicVaultTestSupport`, the abstract base for `RelicVault` (feature store) tests. Look here for feature store tests.

## Gotchas

- `AssertDragonRider` has no no-arg constructor. Pass in an existing `DragonRider` instance.
- Every assertion calls `waitSomeSeconds()`, so `setPause` changes test timing for all checks on that instance.
- The abstract base classes in subfolders are not runnable on their own. Concrete subclasses must implement their hook method (`initStore()`, `initRepository()`, `initPropertyStore()`, or `getCacheManager()`).
- The fixtures in `TestsDragonRiderConstants` assume the data in `test-dragonrider-features.xml`. Stores loaded from other data will fail the shared tests.
- The license headers name `dragonrider-core` in some files and `dragonrider-test` in others. This is a source inconsistency and does not affect runtime behaviour.
