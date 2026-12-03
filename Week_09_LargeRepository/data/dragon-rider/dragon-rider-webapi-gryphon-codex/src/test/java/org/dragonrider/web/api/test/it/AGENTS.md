# it

Integration tests (`*TestIT`) for the DragonRider web API resources. Each test extends `AbstractWebResourceTestIT`, which boots an in-process Jersey test container against `SampleDragonRiderJersey2Application` and exercises the REST endpoints under `/dragonrider/store/...`.

## Files
- `AbstractWebResourceTestIT.java`: abstract base class extending `JerseyTest`.
  - `configure()` enables `TestProperties.LOG_TRAFFIC` and `DUMP_ENTITY`, sets `ClientHttpUtils.buildJerseyClient()`, and returns `new SampleDragonRiderJersey2Application(dragonrider)`.
  - `setUp()` (`@Before`) creates a static `AssertDragonRider` once.
  - `@BeforeClass initDRAGONRIDER()` builds a new `DragonRider(TEST_FEATURES_FILE)`.
  - `toJson(Object)` serializes with `DragonRiderJacksonMapper`.
  - Helpers `resourcedragonridergonrider()`, `resourceStore()`, `resourceFeatures()`, `resourceGroups()` return `WebTarget`s.
- `DRAGONRIDERResource2TestIT.java`: tests `/dragonrider` root (`testGet`) and `/check/{uid}` (`testPostIsFlipped*`, `testPostIsNotFlipped*`, invalid-parameter cases). Uses `ClientFilterStrategy` and `OPERATION_CHECK`.
- `FeatureResource2GetTestIT.java`: `GET features/{uid}` returning `FeatureApiBean`, plus 404 case.
- `FeatureResource2PostTestIT.java`: `POST features/{uid}/{enable|disable|grantRole|removeRole}` expecting 204 or 404.
- `FeatureResource2DeleteTestIT.java`: `DELETE features/{uid}` expecting 204 or 404.
- `FeatureResource2PutCreateTestIT.java`: `PUT features/{uid}` creating a new feature (201 with `Location`).
- `FeatureResource2PutUpdateAuth1TestIT.java`, `...Auth2...`: `PUT` updating permissions (add/remove role), expecting 204.
- `FeatureResource2PutUpdateGroup1TestIT.java`, `...Group2...`: `PUT` changing a feature's group, expecting 204.
- `FeaturesResource2TestIT.java`: `GET features` returns a non-empty list.
- `GroupsResourceGetTestIT.java`: `GET groups` returns 2 `GroupDescApiBean`s.
- `GroupResourceTestIT.java`: `GET groups/{G1}` returns 2 features. Other methods (`getGroupNotFound`, `testPost*Group*`) are empty `TODO` stubs that only log.
- `RelicVaultResource2TestIT.java`: `GET store` returns a body containing `InMemoryRelicVault`.
- `SecuredDRAGONRIDERResourceTestIT.java`: API-key and credential security tests. Extends the base class but declares its own `dragonrider`, `assertDRAGONRIDER`, `APIPATH`, `toJson`, and resource helpers, which shadow the base class members. Overrides `configure()` to use `SecuredJersey2Application` and `getTestContainerFactory()` to use `GrizzlyTestContainerFactory`. `setUp()` calls `setAuthorizationsManager(new DRAGONRIDERSecurityContextAuthenticationManager())`.
- `SecuredJersey2Application.java`: subclass of `DragonRiderApiApplicationGryphonCodex`. `getWebApiConfiguration()` builds an `ApiConfig` with `withAuthentication()` and `withAutorization()`, creates API keys `123` and `456`, and creates users `user` and `admin`.

## Gotchas
- Tests share a static `DragonRider` built from `TEST_FEATURES_FILE`. State mutated by one test (enable/disable, roles, groups, create/delete) persists into later tests. Test order is not controlled.
- Tests assert on error messages containing the substring `"not exist"`.
- `SecuredDRAGONRIDERResourceTestIT` hides base-class fields and methods. Do not rely on the base-class `configure()` for it.
- Test-name conventions are inconsistent (`testGet_read`, `testPost_enable`, `getGroups`). Some classes have `TODO` stubs that always pass.
