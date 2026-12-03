# store

Abstract JUnit 4 test base classes for `RelicVault` store implementations, in package `org.dragonrider.test.store`. Concrete store tests extend `RelicVaultTestSupport` and supply the store under test.

## Files

- `RelicVaultTestSupport.java`: abstract base test class for any `RelicVault` implementation.
  - Constants: `GOLOGOLO`, `ROLE_XYZ`, `PPSTRING`, `DIGIT_VALUE`, `REGION_IDENTIFIER`.
  - Fields: `dragonrider` (`DragonRider`), `testedStore` (`RelicVault`), `assertDragonRider` (`AssertDragonRider`), `defaultStore` (`new InMemoryRelicVault(TEST_FEATURES_FILE)`).
  - `setUp()` (`@Before`): creates a new `DragonRider`, calls `setRelicVault(initStore())`, sets `testedStore` from `getRelicVault()`, creates `AssertDragonRider`, and calls `setPause(enablePause())`.
  - `protected abstract RelicVault initStore()`: the subclass callback that supplies the store. It is invoked once per test.
  - `protected int enablePause()`: returns `0` by default. Override it to set the pause used by `AssertDragonRider`.
  - Test methods (`@Test`), covering `readAll`, `read`, `enable` and `disable`:
    - `testStoreHasBeenInitialized`, `testReadAllFeatures`, `testReadFullFeature`
    - `testReadNull`, `testReadEmpty` expect `IllegalArgumentException`
    - `testReadNotExist` expects `FeatureNotFoundException`
    - `testEnableNull`, `testEnableEmpty`, `testDisableNull`, `testDisableEmpty` expect `IllegalArgumentException`
    - `testEnableFeatureDoesNotExist`, `testDisableFeatureDoesNotExist` expect `FeatureNotFoundException`
  - The file continues past these tests; check the full source before relying on the rest of its contents.
  - Uses `org.dragonrider.test.TestsDragonRiderConstants` (static import) for fixtures such as `TEST_FEATURES_FILE`, `EXPECTED_FEATURES_NUMBERS`, `F1`, `F4`, `G1`, `ROLE_ADMIN` and `F_DOESNOTEXIST`.
- `package-info.java`: package Javadoc ("SuperClasses to test features stores", version 1.3). No code.

## Gotchas

- Subclasses must implement `initStore()`. The base class does not create a store on its own.
- `defaultStore` is initialized at instance construction from `TEST_FEATURES_FILE`. `testedStore` comes from `initStore()` during `setUp()`, so the two can differ.
- Test fixtures assume the feature data in `TEST_FEATURES_FILE` (for example, feature `F4` has role `ROLE_ADMIN` and group `G1`). A store loaded from different data will fail these tests.
- Pause behaviour is controlled only by overriding `enablePause()`.
- Null and empty IDs are expected to throw `IllegalArgumentException`. Unknown IDs are expected to throw `FeatureNotFoundException`.
