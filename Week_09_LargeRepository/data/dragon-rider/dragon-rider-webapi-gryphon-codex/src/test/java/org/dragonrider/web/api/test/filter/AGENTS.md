# filter

Unit tests for the JAX-RS API security filters in `org.dragonrider.web.api.filter` and `org.dragonrider.web.api.security`. The tests use JUnit 4 and Mockito to mock `ContainerRequestContext`, `UriInfo` and `ResourceInfo`. They run without a container.

## Files

- `ApiKeyValidatorFilterTest.java`: tests `ApiKeyValidatorFilter`.
  - Covers a valid key, a missing header, an unknown key and an expired key. Each failure case expects `WebApplicationException`.
  - Uses `ApiKey` (`setUserId`, `setValue`, `setExpirationTime`), the constructor `ApiKeyValidatorFilter(Map<String, ApiKey>)`, the static `getValidApiKeysMap()` and `setValidApiKeysMap(Map)`, and the constant `HEADER_APIKEY`.
- `MockResourceClass.java`: sample resource with a class-level `@RolesAllowed("USER")`. Its methods are `denyAll()` (`@DenyAll`), `permitAll()` (`@PermitAll`), `user()` (`@RolesAllowed("USER")`) and `nothing()` (no annotation). Used as the target of `ResourceInfo` in the authorization tests.
- `SecurityAuthenticationFilterTest.java`: tests `DragonRiderAuthenticationFilter`.
  - Reads the `Authorization` header via `getHeaderString("Authorization")`. The expected format is `apiKey=<value>`.
  - Configures the filter with the static `DragonRiderAuthenticationFilter.setApiConfig(ApiConfig)`, using `new ApiConfig().createApiKey(key, bool, bool, Set<String> roles)`.
  - A `GET` to `application.wadl` passes without a header.
  - Missing, malformed or unconfigured keys expect `WebApplicationException`.
  - Also tests `DRAGONRIDERSecurityContextAuthenticationManager` (`listAllPermissions`, `getCurrentUserPermissions`).
- `SecurityAuthorizationFilterTest.java`: tests `DragonRiderAuthorizationFilter`.
  - Supplies the resource method through `setInfo(ResourceInfo)`, which the filter reads via `getResourceMethod()`.
  - Uses `DragonRiderSecurityContext("user", "", Util.set("USER"))` as the request's security context.
  - `denyAll` and role-mismatch cases expect `WebApplicationException`. `permitAll`, role-allowed and unannotated methods pass.

## Gotchas

- `ApiKeyValidatorFilter` and `DragonRiderAuthenticationFilter` keep configuration in static state (`setValidApiKeysMap`, `setApiConfig`). Tests that set this state affect later tests in the same JVM, so test order can matter. Tests that throw before resetting the state may leave it changed.
- The tests create filters with `new`. In a running container, JAX-RS instantiates and injects these filters, so the tests do not show the production wiring.
- Authorization decisions come from the `ResourceInfo` method and class annotations, so `MockResourceClass` must keep its annotations for the tests to be meaningful.
- Each file carries the Apache License 2.0 header (Copyright 2013–2016 DRAGONRIDER) inside a `#%L` block. Keep it when adding files.
