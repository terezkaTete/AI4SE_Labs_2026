# test

Test tree for the `dragon-rider-security-spring` module. This folder has no files of its own. Test Java sources live under `java/`, and test fixtures and configuration live under `resources/`. Together they wire `DragonRider` with in-memory storage and Spring Security authorisation.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Test source root with no test classes of its own. Test classes sit in the `org` package tree beneath it (`java/org/`). Read `java/AGENTS.md` before adding or moving test sources.
- `resources/`: Spring XML context (`applicationContext-dragon-rider-security.xml`), Logback config (`logback.xml`), and a sample features descriptor (`test-dragon-rider-security-spring.xml`). Look here when changing test wiring, logging, or fixtures. See `resources/AGENTS.md`.

## Gotchas

- Put new test classes in a subpackage that matches the production package, for example `java/org/dragonrider/security/` for `org.dragonrider.security`. Do not place them directly in `java/`.
- Before changing security test setup, read `java/org/AGENTS.md` and `java/org/dragonrider/AGENTS.md`, which list the setup pitfalls.
- The bean id `dragon-rider` in `applicationContext-dragon-rider-security.xml` contains a hyphen. Look it up with that exact id.
- The XML class names use hyphens in package segments (`org.dragon-rider...`). Java packages cannot contain hyphens, so these classes fail to load unless the compiled packages match. Verify the names against the test classpath when wiring fails.
- The bean is wired by setter injection, so `DragonRider` must expose `setStore` and `setAuthorizationsManager`.
- `logback.xml` sets the root logger to `WARN`. Changing it to `DEBUG` greatly increases test output.
- `test-dragon-rider-security-spring.xml` is a fixture whose file name does not match the `features` root element naming used elsewhere. Confirm which loader reads it before editing.
