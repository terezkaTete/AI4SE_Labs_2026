# java

Java source root of the `dragon-rider-security-spring` Maven module (`src/main/java`). It has no files of its own. All code is in the `org` package tree, and the Spring Security authorisation implementation lives under `org/dragonrider/`.

## Files directly in this folder

None.

## Subfolders

- `org/` - Root package folder (`org.dragonrider`) that contains no classes. Go to `org/dragonrider/security/` for `SpringSecurityAuthorisationManager`, the implementation of the authorisation API. See `org/AGENTS.md` and `org/dragonrider/AGENTS.md`.

## Gotchas

- Nothing in this folder is instantiated directly. The consuming application wires `SpringSecurityAuthorisationManager`, either as a Spring bean or with a manual `new`. It has no constructor or configuration keys.
- The implementation reads the thread-bound `SecurityContextHolder`. A thread without a populated security context causes a `NullPointerException`. Check this first when debugging calls made from new threads, async tasks or tests.
- There is no caching. Each check reads the current security context.
- Anonymous users (`AnonymousAuthenticationToken`) get an empty permission set and the user name `"anonymous"`.
