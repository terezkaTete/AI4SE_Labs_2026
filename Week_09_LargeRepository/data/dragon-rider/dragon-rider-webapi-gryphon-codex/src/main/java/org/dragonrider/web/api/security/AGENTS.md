# security

Jersey (JAX-RS) security for the DragonRider web API: HTTP authentication filters (HTTP Basic and API key), annotation-based authorization, and a permissions manager that exposes the current user's name and roles.

## Files

- `DragonRiderAuthenticationFilter.java`: `ContainerRequestFilter` that authenticates the `Authorization` header. Accepts `PARAM_AUTHKEY=<key>` (API key) or `Basic <base64 user:password>`. On success it calls `containerRequest.setSecurityContext(new DragonRiderSecurityContext(name, scheme, perms))`. Failures throw `WebApplicationException` with 401. Public static `getApiConfig()` / `setApiConfig(ApiConfig)`. Lets `GET application.wadl` and `application.wadl/xsd0.xsd` through without credentials.
- `DragonRiderAuthorizationFilter.java`: `ContainerRequestFilter` that reads `@DenyAll`, `@PermitAll`, and `@RolesAllowed` from the resource method, and `@RolesAllowed` from the resource class. Injects `@Context ResourceInfo info`. Returns 403 on deny or role mismatch. Public static `getApiConfig()` / `setApiConfig(ApiConfig)`, plus instance `getInfo()` / `setInfo(ResourceInfo)`.
- `DRAGONRIDERSecurityContextAuthenticationManager.java`: extends `AbstractAuthorizationManager`. Implements `getCurrentUserName()` and `getCurrentUserPermissions()`, which unwrap `DRAGONRIDERSecurityContextHolder.getSecurityContext()` as a `ContainerRequest` and then read the `DragonRiderSecurityContext`. Also implements `listAllPermissions()`.

## Collaborators (not in this folder)

- `DragonRiderSecurityContext` (constants `AUTH_SCHEME_APIKEY`, `AUTH_SCHEME_BASIC`; methods `getUserName()`, `getUserRoles()`).
- `DRAGONRIDERSecurityContextHolder`, `org.dragonrider.security.AbstractAuthorizationManager`.
- `org.dragonrider.web.ApiConfig` (`getApiKeys()`, `getUsers()`, `getPermissions()`).
- `org.dragonrider.web.DragonRiderWebConstants` (`HEADER_AUTHORIZATION`, `PARAM_AUTHKEY`).
- Filter registration is not in this folder.

## Gotchas

- Both filters keep `ApiConfig` in a static field. `setApiConfig` must run before requests arrive. If it is null, the authentication filter throws a `NullPointerException` on API-key or Basic requests.
- The authentication filter checks for an API key (`PARAM_AUTHKEY`) before Basic. The Basic check is case-insensitive (`toUpperCase().contains("BASIC")`).
- Basic auth with a user that has no entry in `getPermissions()` gives `perms == null`, which causes a NPE at `Arrays.toString(perms.toArray())`.
- Malformed Base64 in a Basic header throws `IllegalArgumentException` from the decoder, not a 401.
- The WADL bypass compares the exact path strings `application.wadl` and `application.wadl/xsd0.xsd`.
- The authorization filter only enforces `@RolesAllowed` when the context is a `DragonRiderSecurityContext`. Otherwise the request passes through.
- `@DenyAll` is checked only on the resource method, not the class.
- Roles from class-level and method-level `@RolesAllowed` are unioned. Any match grants access. `@PermitAll` on the method short-circuits the role check.
- The authorization filter relies on the security context set by the authentication filter, so the authentication filter must run first.
- `DRAGONRIDERSecurityContextAuthenticationManager.listAllPermissions()` always returns an empty set. It adds values to the config's own permission sets (`perms.get(key).addAll(...)`), not to the returned `vars`, so it also mutates `ApiConfig` state.
