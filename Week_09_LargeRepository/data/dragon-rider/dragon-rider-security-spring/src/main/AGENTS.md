# main

Main source tree of the `dragon-rider-security-spring` Maven module (`src/main`). It holds no files of its own. All production code sits under `java/`, which contains the Spring Security authorisation implementation.

## Files directly in this folder

None.

## Subfolders

- `java/` - Java source root (`src/main/java`) with the `org.dragonrider` package tree. Look here for `SpringSecurityAuthorisationManager` in `java/org/dragonrider/security/`. See `java/AGENTS.md` for its details.

## Gotchas

- This folder is only a container. Make code changes under `java/`, not here.
- `SpringSecurityAuthorisationManager` is not instantiated by this module. The consuming application wires it, either as a Spring bean or with a manual `new`.
- Checks read the thread-bound `SecurityContextHolder`. If the calling thread has no populated security context, a `NullPointerException` is thrown. Check this first when debugging calls from new threads, async tasks or tests.
- Nothing is cached. Every check reads the current security context.
- Anonymous users (`AnonymousAuthenticationToken`) get an empty permission set and the user name `"anonymous"`.
