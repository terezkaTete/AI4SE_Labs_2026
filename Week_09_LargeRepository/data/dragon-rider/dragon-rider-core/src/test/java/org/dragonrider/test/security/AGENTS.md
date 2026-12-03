# security

Contains JUnit 4 tests for `AuthorizationsManager` integration with `DragonRider` in the `dragonrider-core` module. The test checks feature access for the current user, including behavior when no authorization manager is set.

## Files

- `AuthorizationManagementTest.java`: JUnit 4 test class extending `AbstractDragonRiderTest`, which is the shared base for the DragonRider test suite.
  - `initDragonRider()` (`@Override`): builds a `DragonRider` and calls `setAuthorizationsManager(mockAuthManager)`. `mockAuthManager` and `assertDragonRider` are inherited from the base class, not defined in this file.
  - `testAllowed()`: creates a `Feature` ("ok", true, "Full1", "GRP1", roles `ROLEA`) with `createFeature`, then asserts `assertThatCurrentUserIsAllowedOnFeature(uid)`.
  - `testNotAllowed()`: creates a `Feature` ("ko", roles `ROLEC`) and asserts `assertThatCurrentUserIsNotAllowedOnFeature(uid)`.
  - `testAllowedNoManager()`: creates a feature with `createFeature("new", true)`, calls `setAuthorizationsManager(null)`, and asserts the user is allowed.
  - `testToJson()`: asserts `getAuthorizationsManager().toJson()` returns a non-null string.
- Related production classes (not in this folder): `org.dragonrider.DragonRider`, `org.dragonrider.core.Feature`, `org.dragonrider.security.AuthorizationsManager`.

## Subfolders

None.

## Gotchas

- Test fixtures come from `AbstractDragonRiderTest`. To find `mockAuthManager`, `dragonrider`, or `assertDragonRider`, read that class in the parent test package.
- `testAllowedNoManager` expects a feature to be allowed when no `AuthorizationsManager` is set. Changing that default breaks this test.
- `testToJson` requires a non-null manager, so it fails if the `initDragonRider()` setup changes.
- Tests use the JUnit 4 API (`org.junit.Test`, `org.junit.Assert`), not JUnit 5.
- The file carries an Apache License 2.0 header from the DragonRider project. Keep it when editing.
