# org

Root Java package folder (`src/main/java/org`) of the `dragon-rider-security-spring` Maven module. It contains no classes itself. All code sits in the `org.dragonrider` package under `dragonrider/`.

## Files directly in this folder

None.

## Subfolders

- `dragonrider/` - Parent of the `org.dragonrider` package, which contains no classes of its own. Holds `security/`, the Spring Security implementation of the authorisation API (`SpringSecurityAuthorisationManager`). Look there for current-user permissions, user names, or anything that reads `SecurityContextHolder`. See `dragonrider/AGENTS.md`.

## Gotchas

- Nothing under `org/` is instantiated directly. `SpringSecurityAuthorisationManager` is wired by the consuming application, either as a Spring bean or with a manual `new`. It has no constructor or configuration keys.
- Runtime behaviour is documented in `dragonrider/AGENTS.md`. Key points: the implementation reads the thread-bound `SecurityContextHolder`, so a thread without a populated security context causes a `NullPointerException`. There is no caching, and anonymous users (`AnonymousAuthenticationToken`) get an empty permission set with the user name `"anonymous"`.
