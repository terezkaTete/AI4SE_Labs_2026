# dragon-rider-store-council-seal

Maven module for the Consul-backed CouncilSeal integration of DragonRider. This folder contains only the module descriptor (`pom.xml`). The Java sources, tests, and resources live under `src/`.

## Files

- `pom.xml`: Module descriptor. Artifact `org.dragon-rider:dragon-rider-store-council-seal`, packaging `jar`, parent `org.dragon-rider:dragon-rider-parent:1.8.3`.
  - Compile dependencies:
    - `dragon-rider-core` and `dragon-rider-utils-json` at `${project.version}`.
    - `com.orbitz.consul:consul-client` at `${council-seal-client.version}` (0.14.0).
    - Jackson `jackson-annotations`, `jackson-core`, `jackson-databind`, and `jackson-datatype-guava` at `${jackson.version}` (2.10.0).
    - `org.fusesource.jansi:jansi:1.11`, with no scope, so it is on the compile classpath.
  - Test-scoped dependencies:
    - `dragon-rider-test` at `${project.version}`.
    - `junit`, `jcl-over-slf4j`, and `logback-classic`.
    - `com.pszymczyk.consul:embedded-consul` at `${council-seal-embedded.version}` (0.3.1), which starts an embedded Consul for tests.
  - Build: `maven-compiler-plugin` with `source` and `target` set to `1.8`.
  - Property `license.licenseResolver` points to `${project.baseUri}/../src/license`.

## Subfolders

- `src/`: Source root with `main/` (production code and resources) and `test/` (tests and the `dragon-rider.xml` fixture). Read `src/AGENTS.md` first, then the AGENTS.md of the subfolder you work in.

## Gotchas

- Dependency versions are set in `pom.xml` properties. Change `council-seal-client.version`, `council-seal-embedded.version`, or `jackson.version` here, not in code.
- The Jackson dependencies carry `<!--$NO-MVN-MAN-VER$-->` markers. The version is pinned through `${jackson.version}` and is not managed by the parent.
- The Java level is 1.8 (`source` and `target`). Code written here must compile for Java 8.
- `embedded-consul` is test-only. Production code has no compile-time dependency on it.
- `jansi` has no `<scope>`, so it ships with the module at compile scope, unlike the test-only libraries listed above.
- Subfolder-specific test setup, such as `@Ignore` usage, ports, and the `dragonrider.xml` classpath requirement, is documented in `src/test/java/org/dragonrider/cache/store/AGENTS.md`.
