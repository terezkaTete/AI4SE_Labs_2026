# src

Source root of the `dragon-rider-security-spring` Maven module. It holds no files of its own. Production code is under `main/`, and test sources, fixtures and configuration are under `test/`.

## Files directly in this folder

None.

## Subfolders

- `main/`: Production code. The `java/` tree holds `SpringSecurityAuthorisationManager` in `org.dragonrider.security`. Look here for any authorisation implementation change. See `main/AGENTS.md`.
- `test/`: Test sources (`java/`) and test resources (`resources/`), including the Spring XML context, Logback config and features fixture that wire `DragonRider` with in-memory storage and Spring Security authorisation. Look here for test wiring or new tests. See `test/AGENTS.md`.

## Gotchas

- Make production changes under `main/java/`, not in `main/` or `src/` directly. Make test changes under `test/java/` or `test/resources/`.
- Test classes belong in a package that matches the production package, for example `test/java/org/dragonrider/security/` for `org.dragonrider.security`.
- `SpringSecurityAuthorisationManager` is not instantiated by this module. The consuming application wires it, either as a Spring bean or with a manual `new`.
- Authorisation checks read the thread-bound `SecurityContextHolder`. A call from a thread without a populated security context throws a `NullPointerException`. Check this first when a test or async task fails.
- Nothing is cached. Every check reads the current security context.
- Anonymous users (`AnonymousAuthenticationToken`) get an empty permission set and the user name `"anonymous"`.
- The XML bean id `dragon-rider` contains a hyphen and must be looked up with that exact id. Class names in the XML use hyphenated package segments, which Java cannot load, so check them against the compiled packages when wiring fails.
- `DragonRider` must expose `setStore` and `setAuthorizationsManager`, because the test bean is wired by setter injection.
