# security

Holds the security primitives for the DragonRider web API: a thread-local holder for the current JAX-RS `SecurityContext` and a default `SecurityContext` implementation that carries the authenticated username, authentication scheme and user roles.

## Important files

- `DRAGONRIDERSecurityContextHolder.java` — `public final class` with a private constructor (not instantiable). Stores a `SecurityContext` in a static `ThreadLocal`.
  - `static void save(SecurityContext)`: sets the context for the current thread. Intended for use by the AuthenticationProvider.
  - `static SecurityContext getSecurityContext()`: returns the context for the current thread, or `null` if none was saved.
- `DragonRiderSecurityContext.java` — default `SecurityContext` implementation (`implements SecurityContext, Serializable`, `serialVersionUID` set).
  - Constants: `AUTH_SCHEME_BASIC = "BASIC"`, `AUTH_SCHEME_APIKEY = "APIKEY"`.
  - Constructor `DragonRiderSecurityContext(String userName, String authScheme, Set<String> perm)`.
  - `getUserPrincipal()`: returns an anonymous `Principal` whose `getName()` is the username.
  - `isUserInRole(String)`: true if the role is in the role set. Logs at INFO level on every call.
  - `isSecure()`: always `true`.
  - `getAuthenticationScheme()`: returns the scheme passed to the constructor.
  - Getters/setters: `getUserRoles()`, `setUserRoles(Set<String>)`, `getUserName()`.
- `package-info.java` — package Javadoc only ("Work with security.").

## Gotchas

- Instances are created by the caller (e.g., an authentication filter); nothing here is injected or configured through config keys or annotations.
- `DRAGONRIDERSecurityContextHolder` uses a `ThreadLocal`, so the context is visible only on the thread that called `save`. It is never cleared by this class; callers should call `save` on each request and avoid leaking values across pooled threads.
- `DragonRiderSecurityContext` is not thread-safe for role changes: `userRoles` is a mutable `HashSet` exposed through `setUserRoles`. The `userName` and `authScheme` fields are set once at construction (`userName` is `final`; `authScheme` has no setter).
- The constructor stores the passed `Set` by reference, so later changes to the caller's set affect `isUserInRole`.
- `isUserInRole` and `getUserPrincipal` log at INFO on every call, including the role being tested and the full role set. Expect noisy logs and be aware that role names are written to the log.
- License headers in the files reference different module names (`dragonrider-webapi`, `dragonrider-web`, `dragonrider-core`) and years; these are not functional.

## Subfolders

None.
