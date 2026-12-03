# security

Contains the Spring Security-backed implementation of the dragon-rider authorisation API. It resolves the current user's name and granted authorities from Spring's `SecurityContextHolder`. Module: `dragonrider-security-spring`.

## Files

- `SpringSecurityAuthorisationManager.java` - Public class extending `AbstractAuthorizationManager` (not in this folder; it is the base class the implementation relies on). Implements the `AuthorizationsManager` contract.
  - `Set<String> getCurrentUserPermissions()` - Returns the `GrantedAuthority.getAuthority()` strings of the current `Authentication` as a `LinkedHashSet`. Returns an empty set for `AnonymousAuthenticationToken`.
  - `Set<String> listAllPermissions()` - Delegates to `getCurrentUserPermissions()`; it lists only the current user's permissions, not all permissions in the system.
  - `String getCurrentUserName()` - Returns `Authentication.getName()`, or `"anonymous"` for `AnonymousAuthenticationToken`.
  - Uses: `SecurityContextHolder` (Spring Security core), `AnonymousAuthenticationToken`.
- `package-info.java` - Package Javadoc only ("Implementation of AuthorisationManager using SpringSecutiry"). Declares no types, annotations, or config.

## Gotchas

- Methods read the thread-bound `SecurityContextHolder` (default ThreadLocal strategy). Calls from threads without a populated security context return an authentication of `null` and will throw a `NullPointerException`. The code does not guard against a `null` `Authentication`.
- The class has no constructor or configuration keys; it is not annotated. Instantiation and wiring depend on the consuming application (e.g. a Spring bean definition or manual `new`).
- No caching: every call reads the current security context.
- Anonymous users are detected by type (`AnonymousAuthenticationToken`), so their permissions are always an empty set.

## Subfolders

None.
