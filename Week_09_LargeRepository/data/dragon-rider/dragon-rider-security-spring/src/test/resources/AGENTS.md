# resources

Test resources for the `dragon-rider-security-spring` module. Holds a Spring XML context used to wire a `DragonRider` instance with in-memory storage and Spring Security authorisation, a Logback logging configuration, and a sample features/security XML descriptor for tests.

## Important files

- `applicationContext-dragon-rider-security.xml` - Spring bean definitions, bean id `dragon-rider`, class `org.dragon-rider.DragonRider`.
  - Property `store` set to an inline bean of `org.dragon-rider.store.InMemoryRelicVault`.
  - Property `authorizationsManager` set to an inline bean of `org.dragon-rider.security.SpringSecurityAuthorisationManager`.
  - Uses Spring beans and context 3.0 schemas; the `context` namespace is declared but no context components are used.
- `logback.xml` - Logback configuration with a single `STDOUT` `ConsoleAppender`.
  - Pattern: `%d{HH:mm:ss.SSS} %-5level %class{0} - %msg%n`.
  - `org.springframework` logger at `WARN`; root logger at `WARN`, attached to `STDOUT`.
- `test-dragon-rider-security-spring.xml` - Sample `<features>` descriptor (root element `features`).
  - Feature `uid="first"`, `enable="true"`, with description; requires role `ROLE_USER`.
  - Feature `uid="third"`, `enable="true"`; requires roles `X` and `Y`.
  - Attributes and elements are used as test fixtures; no Java parser for this format is referenced in this folder.

## Gotchas

- The bean id `dragon-rider` contains a hyphen; it is a valid XML id but must be looked up exactly as `dragon-rider`.
- The class names in the XML use hyphens in package segments (`org.dragon-rider...`). Java package names cannot contain hyphens, so these classes will not load unless the actual compiled packages match exactly. Verify the names against the classes on the test classpath before debugging wiring failures.
- The bean is wired by setter injection (`<property>`), so `DragonRider` must expose `setStore` and `setAuthorizationsManager` methods.
- `logback.xml` is picked up from the classpath by Logback; changing the root level to `DEBUG` will increase test output substantially.
- The `test-dragon-rider-security-spring.xml` file is a fixture; its file name does not match the `features` root element naming used elsewhere, so confirm which loader reads it before editing.

## Subfolders

None.
