# security

Unit tests for the DragonRider security layer: the authorisation manager and the `AssertDragonRider` assertion helpers. Tests run against an in-memory relic vault and property store loaded from `test-dragonrider-features.xml`.

## Files

- `AssertTest.java`: JUnit 4 test class for `AssertDragonRider`. `@Before initDRAGONRIDER()` builds a `DragonRider` with `setRelicVault(new InMemoryRelicVault("test-dragonrider-features.xml"))`, `setPropertiesStore(new InMemoryPropertyStore("test-dragonrider-features.xml"))`, and `setAuthorizationsManager(new DefaultAuthorisationManager(...))`, then wraps it in `AssertDragonRider`. Test methods call `assertThatCurrentUserIsNotAllowedOnFeature`, `assertThatCurrentUserIsAllowedOnFeature`, `assertThatPropertyExist`, `assertThatPropertyDoesNotExist`, `assertThatPropertyStoreHasSize`, `assertThatFeatureNotFlipped`, `assertThatFeatureDoesNotHaveProperties`, and `assertThatFeatureNotInGroup`. `eventConstant()` reflectively calls the private no-arg constructor of `TestsDragonRiderConstants`.
- `DefaultAuthorisationTest.java`: JUnit 4 tests for `DefaultAuthorisationManager`. Covers the no-arg constructor with `setAllPermissions` and `setCurrentUserPermissions`, and the two-arg constructor. Checks `getCurrentUserPermissions()`, `listAllPermissions()`, and `toJson()` for non-null results.

## Dependencies

- `org.dragonrider.DragonRider` (main entry point, configured via setters)
- `org.dragonrider.store.InMemoryRelicVault`, `org.dragonrider.property.store.InMemoryPropertyStore` (take a resource name)
- `org.dragonrider.test.AssertDragonRider`, `org.dragonrider.test.TestsDragonRiderConstants` (in `dragonrider-test`)
- `org.dragonrider.utils.Util.set(...)` for building permission sets
- `DefaultAuthorisationManager` is used unqualified from this package, but its source is not in this folder.

## Gotchas

- Test data is fixed by `test-dragonrider-features.xml`. The assertions depend on its contents: property `c` exists, `toto` does not, the property store has size 12, feature `first` is not allowed for the current user, `AwesomeFeature` is allowed and has no properties and is not in `GRP1`, and `second` is not flipped. Changing that XML breaks these tests.
- The `if (assertDragonRider == null)` guard in `initDRAGONRIDER()` only matters within one test instance. JUnit creates a new instance per test method, so the setup runs before each test.
- Permission sets in `AssertTest` are `PERM1, PERM2` for the current user and `PERM1, PERM2, PERM3` for all permissions. `testUserNotAllowed` and `testUserAllowed` depend on these values.
- `AssertTest.eventConstant()` exists only to cover the private constructor of `TestsDragonRiderConstants`. It is not a behavioural test.
- Each test builds its own in-memory stores, so there is no shared state across methods.
