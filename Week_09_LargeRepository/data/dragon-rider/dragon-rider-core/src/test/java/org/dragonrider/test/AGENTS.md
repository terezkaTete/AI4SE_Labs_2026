# test

Root JUnit 4 test sources for `dragonrider-core` (package `org.dragonrider.test`). It holds the shared abstract test bases (`AbstractDragonRiderTest`, `CoreRelicVaultTestSupport` lives in `store/`), the `AssertDragonRider` assertion helper, the `TestConstantsDragonRider` dataset constants, and the top-level `DragonRider` and `Feature` tests.

## Important files

- `AbstractDragonRiderTest.java` - Abstract base implementing `TestConstantsDragonRider`. `@Before setUp()` creates static Mockito mocks `mockAuthManager` (`AuthorizationsManager`, returns `ROLEA` as current permissions) and `mockFlipStrategy` (`ToggleDoctrine`, `evaluate` returns `true`), then sets `dragonrider = initDragonRider()` and `assertDragonRider = new AssertDragonRider(dragonrider)`. Subclasses implement `public abstract DragonRider initDragonRider()`. Contains a `testMock()` test.
- `AssertDragonRider.java` - Assertion helper wrapping a `DragonRider`. Public final fluent methods: `assertThatFeatureExist`, `assertThatFeatureDoesNotExist`, `assertThatPropertyExist`, `assertThatPropertyDoesNotExist`, `assertThatFeatureFlipped`, `assertThatFeatureNotFlipped`, `assertThatCurrentUserIsAllowedOnFeature`, `assertThatCurrentUserIsNotAllowedOnFeature`, `assertThatStoreHasSize`, `assertThatStoreHasNumberOfGroups`, `assertThatFeatureHasRole`. Each call sleeps briefly through `waitSomeSeconds()`.
- `TestConstantsDragonRider.java` - Interface of shared fixtures: `EXPECTED_FEATURES_NUMBERS = 5`, feature names `F1`..`F4` (`"first"`..`"forth"`), groups `G0`/`G1`, negative names `F_DOESNOTEXIST`/`G_DOESNOTEXIST`, `FEATURE_NEW`, and roles `ROLE_USER`, `ROLE_ADMIN`, `ROLE_TEST`, `ROLE_NEW`. These values must match `dragonrider.xml`.
- `DefinedPermissionSecurityManager.java` - `AbstractAuthorizationManager` stub returning a fixed `Set<String>` from `getCurrentUserPermissions()` and `listAllPermissions()`. Constructors take `(Set<String>)` or `(String user, Set<String>)`.
- `DragonRiderInitializationTest.java` - Checks the `new DragonRider()` constructor path and `autoCreate`/`setAutocreate`. Each initialized instance must have an `InMemoryRelicVault` and `check("new")` must be false.
- `DragonRiderTest.java` - Extends `AbstractDragonRiderTest`; `initDragonRider()` returns `new DragonRider("dragonrider.xml")`. Covers delete, disable with audit, property create/delete, audit monitoring, group enable/disable, and metadata getters. Includes `readFeatureNotFound` (expects `FeatureNotFoundException`).
- `DragonRider_autocreate_multithreaded_Test.java` - Extends `AbstractDragonRiderTest`. Runs `check`, `enable` and `disable` on an auto-created feature from two threads in a fixed pool of 2. Uses `DelayingRelicVault`, a static nested `InMemoryRelicVault` subclass that sleeps 100 ms plus an increasing delay in `create(Feature)`.
- `FeatureTest.java` - Plain JUnit test (does not extend the base). Covers `Feature` constructors and validation (null or empty name throws `IllegalArgumentException`), copy constructor, `toggle()`, `getProperty` (missing throws `PropertyNotFoundException`), and `ToggleContext` typed getters and their error cases. The file is truncated in the source.

## Subfolders

- `audit/`: Tests for `org.dragonrider.audit` (event repositories, publisher, audit proxies). Read it when changing audit or event code.
- `cache/`: Tests for `DragonRiderCacheProxy`, `InMemoryCacheManager` and `Store2CachePollingScheduler`. Read it when changing caching or polling.
- `parser/`: Tests for the XML config parser in `org.dragonrider.conf`. Read it when changing XML loading or export.
- `property/`: Tests for property stores (`AbstractPropertyStoreJunitTest` and concrete subclasses) and property types. Read it when changing property storage or types.
- `security/`: Tests for `AuthorizationsManager` integration with `DragonRider`. Read it when changing feature authorization.
- `store/`: Tests for relic vault implementations, sharing `CoreRelicVaultTestSupport`. Read it when changing feature storage.
- `strategy/`: Tests for toggle strategies, including the `el/` subfolder. Read it when changing flip logic.
- `utils/`: Tests and helpers for `org.dragonrider.utils`, including `JdbcTestHelper` and `SqlScriptRunner`. Read it when changing utilities.
- `web/`: Smoke tests for `ApiConfig` and `ApiConfigBuilder`. Read it when changing web configuration.

## Gotchas

- `dragonrider.xml` must be on the test classpath (`src/test/resources`). Most tests load it by name.
- `mockAuthManager` and `mockFlipStrategy` are `static` fields reassigned in every `setUp()`. Do not rely on them persisting between tests.
- `AbstractDragonRiderTest` is the base for `DragonRiderTest`, `DragonRider_autocreate_multithreaded_Test`, and `security/AuthorizationManagementTest`. Changes to `setUp()` affect all three.
- The multithreaded test depends on timing (100 ms+ sleeps) and can be flaky on loaded machines.
- `FeatureTest` and `DragonRiderInitializationTest` do not extend the base class.
- Use the JUnit 4 API (`org.junit.Test`, `org.junit.Assert`). Do not mix in JUnit 5.
