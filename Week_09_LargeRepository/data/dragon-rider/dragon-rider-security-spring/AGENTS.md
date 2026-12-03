# dragon-rider-security-spring

Maven module `org.dragon-rider:dragon-rider-security-spring` (jar) that provides Spring Security authorisation for Dragon Rider. This folder contains only the build descriptor. All Java sources are under `src/`.

## Important files

- `pom.xml`: Module build descriptor. Inherits from `org.dragon-rider:dragon-rider-parent:1.8.3`. Depends on `dragon-rider-core` at `${project.version}`. Sets the property `license.licenseResolver` to `${project.baseUri}/../src/license`.
- Compile dependencies: `dragon-rider-core`, `spring-context`, `spring-security-core`, `spring-security-web`, `spring-security-config`. The Spring entries sit under a `<!-- JDBC -->` comment, but no JDBC artifact is declared.
- Test-scope dependencies: `junit`, `jcl-over-slf4j`, `logback-classic`, `spring-test`. None of the Spring or test entries declares a version, so their versions must come from the parent POM.

## Subfolders

- `src/`: Source root. Holds `main/` (production code, including `SpringSecurityAuthorisationManager` in `org.dragonrider.security`) and `test/` (tests, fixtures, Spring XML context, Logback config). Look here for any code change. See `src/AGENTS.md`.

## Gotchas

- Do not add Java sources or resources to this folder. Production code goes under `src/main/java/`, and tests go under `src/test/java/` or `src/test/resources/`.
- The parent version is pinned to `1.8.3`. Core follows `${project.version}`, so a version bump here also changes the core dependency.
- Test dependencies are declared with `<scope>test</scope>` and are not on the runtime classpath of consumers.
- This module does not instantiate `SpringSecurityAuthorisationManager`. The consuming application wires it, either as a Spring bean or with `new`.
- Authorisation checks read the thread-bound `SecurityContextHolder`. A call on a thread without a populated security context throws a `NullPointerException`. Check this first when a test or async task fails.
