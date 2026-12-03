# test

Root test folder for `org.dragonrider.web.api.test` in the `dragonrider-webapi-gryphoncodex` module. It holds small JUnit 4 tests for the `ApiKey` bean, Basic-auth Base64 encoding, and Jackson marshalling, plus the sample JAX-RS application that the subfolder tests start.

## Files

- `ApiKeyBeanTest.java`: `ApiKeyinit()` checks that `setUserId`/`getUserId`, `setValue`/`getValue`, and `setExpirationTime`/`getExpirationTime` round-trip on `ApiKey` (package `org.dragonrider.web.api.filter`).
- `Base64EncodingTest.java`: `testProduceHTTBasicHeader()` checks that `java.util.Base64` encodes `login:pwd` to `bG9naW46cHdk`. It does not call project code.
- `JacksonMarshallingTest.java`: `@BeforeClass init()` builds a static `ObjectMapper` with `new DragonRiderJacksonMapper().getContext(JacksonMarshallingTest.class)`. `testMarshall()` runs `writeValueAsString` on a `DragonRiderStatusApiBean` and asserts only that no exception is thrown.
- `SampleDragonRiderJersey2Application.java`: test-only subclass of `DragonRiderApiApplicationGryphonCodex`. Its constructor takes a `DragonRider`. `getWebApiConfiguration()` returns an `ApiConfig` with `setDocumentation(true)`, `setPort(3388)`, `setHost("localhost")`, and `setWebContext("webapi")`. The `embedded` and `it` tests use it.

## Subfolders

- `embedded/`: Embedded Grizzly server and JAX-RS client base class (`AbstractEmbeddedGrizzlyIntegrationTest`). Look here for in-process HTTP tests.
- `filter/`: Mockito-based unit tests for the API key and security JAX-RS filters. Look here for authentication and authorization behavior.
- `it/`: `*TestIT` integration tests built on the Jersey test framework, covering store, feature, and group resources, plus a secured application. Look here for REST endpoint tests.

## Gotchas

- `SampleDragonRiderJersey2Application` has no no-arg constructor. The field initializer `new DragonRider()` is overwritten by the constructor argument.
- Port `3388` and host `localhost` are hardcoded here and in `embedded/`. Parallel test runs on one host will collide.
- `ApiKeyBeanTest` and `Base64EncodingTest` test only the bean and the JDK encoder. Neither exercises `ApiKeyValidatorFilter` or `DragonRiderAuthenticationFilter`.
- `JacksonMarshallingTest` depends on `DragonRiderJacksonMapper` in `org.dragonrider.web.api`, which is outside this folder.
- Test files carry an Apache License 2.0 `#%L` header. Keep it in new files.
