# api

Jersey 2 (JAX-RS) bootstrap for the DragonRider GryphonCodex REST API. `DragonRiderApiApplicationGryphonCodex` is an abstract `ResourceConfig` that registers the `DragonRider` instance, event listeners, optional authentication and authorization filters, and optional Swagger documentation. Concrete applications supply the `ApiConfig`.

## Files

- `DragonRiderApiApplicationGryphonCodex.java`: abstract `ResourceConfig` subclass. The constructor calls `init()`.
  - `protected abstract ApiConfig getWebApiConfiguration()`: the only extension point. Subclasses implement it. The class is from `org.dragonrider.web.ApiConfig`.
  - `public void init()`: calls `packages(...)` for `org.dragonrider.web.api.resources`, registers `DragonRiderBinder`, `JerseyApplicationEventListener` and `JerseyRequestEventListener`, then reads `ApiConfig`.
  - `DragonRiderBinder` (inner, non-static `AbstractBinder`): binds `getWebApiConfiguration().getDragonRider()` to `org.dragonrider.DragonRider` as a singleton instance.
  - Authentication, from `ApiConfig`:
    - `isAutorize()` registers both `DragonRiderAuthenticationFilter` and `DragonRiderAuthorizationFilter`.
    - `isAuthenticate()` registers only the authentication filter.
    - Otherwise it logs "No authentication nor authorization".
  - Swagger, when `isDocumentation()` is true: builds a `BeanConfig` using `getVersion()`, `getHost()`, `getPort()` and `getWebContext()`. It then registers `io.swagger.jaxrs.listing.ApiListingResource` and `SwaggerSerializers`.
  - `log`: a `protected final` SLF4J `Logger` instance field.
- `package-info.java`: package Javadoc only.

## Gotchas

- The constructor calls `init()`, which calls the abstract `getWebApiConfiguration()`. Subclass fields are not yet initialised at that point.
- `getWebApiConfiguration()` is called twice: once in `init()` and again in `DragonRiderBinder.configure()`. Both calls must return a usable object.
- If `getWebApiConfiguration()` returns null, `init()` skips authentication and Swagger without logging a message. `DragonRiderBinder.configure()` then throws a `NullPointerException`.
- The Swagger scheme is hardcoded to `http`, and the resource package is hardcoded to `org.dragonrider.web.api.resources`. Neither comes from `ApiConfig`.
- Both filters store `ApiConfig` in a static field through `setApiConfig`. The most recently initialised application's configuration applies to both.
- `init()` is public and has no guard against repeated calls.
- `DragonRiderAuthorizationFilter` relies on the security context set by `DragonRiderAuthenticationFilter`. This class registers the authentication filter first.
- `ApiKeyValidatorFilter` in `filter/` is not registered here or in any other file shown.

## Subfolders

- `filter/`: API-key validation (`ApiKeyValidatorFilter`, `ApiKey`) and the application and request event logging listeners. Look here for header-based key checks or request lifecycle logging.
- `security/`: the authentication filter (API key or Basic), the authorization filter (`@RolesAllowed`, `@PermitAll`, `@DenyAll`) and the permission manager. Look here for login, roles, 401 or 403 behaviour.
- `utils/`: static helpers that build a Jersey `Client` and `Authorization` header values. Look here when writing code that calls this API.
