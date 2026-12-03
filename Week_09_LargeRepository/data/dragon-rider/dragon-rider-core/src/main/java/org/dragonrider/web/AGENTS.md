# web

Web API configuration for DragonRider: holds security, documentation, and connection settings for the REST API, and provides a fluent builder to create them. Classes here are plain Java beans; they do not start a server.

## Important files

- `ApiConfig.java` - Configuration bean for the WebAPI. Implements `RuneProvider`.
  - Fields and defaults: `authenticate=false`, `autorize=false`, `log=false`, `documentation=true`, `host="localhost"`, `port=8282`, `webContext="dragonrider-demo"`, `version` (from package implementation version).
  - Constructors: `ApiConfig()`, `ApiConfig(DragonRider)`.
  - Key methods: `createUser(userName, password, read, write, Set<String>)` and `createApiKey(apiKey, read, write, Set<String>)` (both return `this`; roles `READ`/`WRITE` are added when flags are true), `getDragonRider()`, `getContextPath()` (returns `http://{host}:{port}/{webContext}/api`), plus getters/setters for `users`, `apiKeys`, `permissions`, `dragonrider`.
  - Uses `DragonRider` from `org.dragonrider`.
- `ApiConfigBuilder.java` - Fluent builder that wraps an `ApiConfig`.
  - Constructors: no-arg, `(DragonRider)`, `(ApiConfig)`. `build()` returns the wrapped config.
  - Toggles: `withDocumentation()`/`withoutDocumentation()`, `withAuthentication()`/`withoutAuthentication()`, `withAutorization()`/`withoutAutorization()`.
  - Setters: `host(String)`, `port(int)`, `webContext(String)`, `addUser(name, password)` and `addApiKey(key)` (both grant READ and WRITE).
- `DragonRiderWebConstants.java` - Static constants only (private constructor). Includes:
  - Paths: `RESOURCE_FEATURES`, `RESOURCE_PROPERTIES`, `RESOURCE_GROUPS`, `RESOURCE_STORE`, `RESOURCE_PROPERTYSTORE`, `RESOURCE_MONITORING`, `RESOURCE_SECURITY`, `RESOURCE_CACHE`, `RESOURCE_DRAGONRIDER`, `RESOURCE_PIE`, `RESOURCE_BAR`.
  - Operations: `OPERATION_ENABLE`, `OPERATION_DISABLE`, `OPERATION_CHECK`, `OPERATION_GRANTROLE`, `OPERATION_REMOVEROLE`, `OPERATION_ADDGROUP`, `OPERATION_REMOVEGROUP`, `OPERATION_UPDATE`.
  - Roles: `ROLE_READ="READ"`, `ROLE_WRITE="WRITE"`.
  - Auth: `PARAM_AUTHKEY="apiKey"` (HTTP parameter), `HEADER_AUTHORIZATION="Authorization"`.
  - Other: `LOCATION`, `MANIFEST_FILE="/META-INF/MANIFEST.MF"`, `MANIFEST_VERSION="Specification-Version"`.
- `RuneProvider.java` - Interface with one method, `DragonRider getDragonRider()`. Implemented by `ApiConfig`. Its Javadoc describes it as a loader for the embedded administration console.
- `package-info.java` - Package Javadoc only ("Provides bean definitions to work with web (API)"), version 1.1.

## Gotchas

- `ApiConfig` is a bean, so it is typically configured through its setters or the no-arg constructor plus setters, not through the builder alone. `ApiConfigBuilder(ApiConfig)` mutates the given instance rather than copying it.
- `version` is read from `getClass().getPackage().getImplementationVersion()`, which returns `null` when the JAR manifest has no `Implementation-Version` entry.
- `createUser` and `createApiKey` replace the permission set for that name (`permissions.put`). Calling them again for the same user or key overwrites earlier roles.
- `ApiConfig` uses plain `HashMap`/`HashSet` with no synchronization. Configure it before sharing it across threads.
- Authentication and authorization flags (`authenticate`, `autorize`) are stored only; enforcement happens in code outside this folder.
- The `autorize` spelling is intentional in the existing API; use `setAutorize`/`withAutorization`.
- Passwords are stored in plain text in the `users` map.
- Default `webContext` is `dragonrider-demo`, so production deployments must override it or the context path will include the demo name.
