# dragonrider

Parent folder for the `org.dragonrider` package in the `dragonrider-security-spring` module. It contains no classes of its own. The Spring Security authorisation implementation lives in the `security` subpackage.

## Files directly in this folder

None.

## Subfolders

- `security/` - Spring Security-backed implementation of the dragon-rider authorisation API. Contains `SpringSecurityAuthorisationManager` (`getCurrentUserPermissions()`, `listAllPermissions()`, `getCurrentUserName()`) and `package-info.java`. Look here for current-user permissions, user names, or anything that reads `SecurityContextHolder`.

## Gotchas

- Nothing in this folder is instantiated directly. Wiring of `SpringSecurityAuthorisationManager` depends on the consuming application (for example, a Spring bean definition or a manual `new`). The class has no constructor or configuration keys.
- The implementation reads the thread-bound `SecurityContextHolder` (default ThreadLocal strategy). Calls from a thread without a populated security context get a `null` `Authentication`, and the code does not guard against this, so it throws a `NullPointerException`.
- There is no caching. Every call reads the current security context.
- Anonymous users (detected by `AnonymousAuthenticationToken`) always get an empty permission set, and `getCurrentUserName()` returns `"anonymous"`.
- `SpringSecurityAuthorisationManager` extends `AbstractAuthorizationManager`, which is not in this folder.
