# web

Unit tests for the `org.dragonrider.web` package (ApiConfig and ApiConfigBuilder) in the dragonrider-core module. The folder holds no subfolders and only smoke-style tests that exercise the getters, setters and builder methods without asserting much behaviour.

## Important files

- `ApiConfigTest.java` - JUnit 4 test class (`@Test`, `org.junit.Assert`).
  - `testApiConfig()` - calls setters and getters on `ApiConfig`: `setVersion/getVersion`, `setAuthenticate`, `setAutorize`, `isAuthenticate`, `isAutorize`, `isDocumentation`, `isLog`, `setDragonRider/getDragonRider`, `setApiKeys/getApiKeys`, `setHost/getHost`, `setPort/getPort`, `setPermissions/getPermissions`, `setUsers/getUsers`, `setLog`, `getWebContext`, `getContextPath`, `createApiKey(key, bool, bool, Set<String>)`, `createUser(name, password, bool, bool, Set<String>)`. Also runs `new ApiConfigBuilder(apc1)`.
  - `tesApiConfigBuilder()` (note the typo in the method name) - chains `ApiConfigBuilder` methods: `addApiKey`, `addUser`, `authenticate`, `documentation`, `host`, `port`, `webContext`, `withAuthentication`, `withAutorization`, `withDocumentation`, `withoutAuthentication`, `withoutAutorization`, `withoutDocumentation`, then `build()`, and asserts the result is not null.
  - Uses `org.dragonrider.DragonRider` and `org.dragonrider.utils.Util.set(...)` as helpers.
- `package-info.java` - empty package Javadoc placeholder ("Class to TODO") with license header; no code.

## Gotchas

- The tests only verify non-null results; they do not check configuration values, permissions or user/key state after building.
- Setter-name spelling is `setAutorize`/`isAutorize`/`withAutorization` (sic); use the exact names when writing new tests.
- `new ApiConfigBuilder(DragonRider)` and `new ApiConfigBuilder(ApiConfig)` constructors are exercised here, so tests depend on `DragonRider` being constructible without a running server.
- Tests run under the dragonrider-core module's Maven test phase (JUnit 4 dependency required); the license header is the standard Apache 2.0 `#L%` block, keep it in new files.
- Test method names and class names follow no strict convention (`tesApiConfigBuilder`); do not rely on them when filtering tests.
