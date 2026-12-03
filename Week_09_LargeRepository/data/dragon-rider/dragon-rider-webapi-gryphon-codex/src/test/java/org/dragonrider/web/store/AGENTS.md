# store

Tests for the HTTP-backed `RelicVault` store in `org.dragonrider.web.store`. They run the shared store contract tests against `RelicVaultHttp` on an embedded Jersey/Grizzly server.

## Files

- `RelicVaultHttpTest.java`: JUnit 4 test class extending `org.dragonrider.test.store.RelicVaultTestSupport`.
  - `@BeforeClass initializingInMemory()`: creates `RelicVaultHttpTestIT` and calls `setUp()` on its `JerseyTest` instance.
  - `@AfterClass shutDownInMemeoryServer()`: calls `tearDown()` on that instance.
  - `initStore()`: returns `new RelicVaultHttp("http://localhost:9998/dragonrider")`, which becomes `testedStore`.
  - Overrides (annotated `@Test @Override`):
    - `testGrantRoleToFeatureRoleDoesNotExist()`: calls `grantRoleOnFeature(F1, ROLE_NEW)` and checks the role is present.
    - `testStoreHasBeenInitialized()`: checks store size equals `EXPECTED_FEATURES_NUMBERS` and that `F1` is flipped.
    - `testUpdateFlipLessAutorisation()`: calls `update(new Feature(F1, false, null))` and checks `F1` has no permissions.
  - Uses `assertDragonRider` helpers and constants from `org.dragonrider.test.TestsDragonRiderConstants` (`F1`, `ROLE_NEW`, `ROLE_USER`, `EXPECTED_FEATURES_NUMBERS`).
- `RelicVaultHttpTestIT.java`: empty class extending `org.dragonrider.web.api.test.it.AbstractWebResourceTestIT`. It supplies the Jersey test container setup used by `initializingInMemory()`.

## Gotchas

- The base URL and port (`localhost:9998`, context `/dragonrider`) are hardcoded in `initStore()`. Changing the server port in `AbstractWebResourceTestIT` or the test support requires updating this value too.
- The server is started in `@BeforeClass` and stopped in `@AfterClass`. Nothing else in this folder starts it, so the tests fail if port 9998 is already in use.
- Several tests write to the shared store (`grantRoleOnFeature`, `update`). Isolation between tests depends on `RelicVaultTestSupport`, which is not in this folder, so test order may matter.
- The class name ends in `Test`, but it depends on the `*IT` helper class, which is named for integration tests. Check the Maven surefire/failsafe configuration before assuming which phase runs it.
- Javadoc on the overridden methods says "TDD" and does not describe behavior. Read the test bodies for the actual expectations.
