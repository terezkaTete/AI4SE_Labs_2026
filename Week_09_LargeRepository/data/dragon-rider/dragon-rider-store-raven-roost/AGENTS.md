# dragon-rider-store-raven-roost

Maven module (`jar`, artifact `dragon-rider-store-raven-roost`) that implements the DRAGONRIDER cache and store APIs on the RavenRoost cache library. This folder holds the build descriptor, the ignore rules, and the module's `src/` tree, where all Java code, tests, and fixtures live.

## Important files

- `pom.xml`: Module build with parent `org.dragon-rider:dragon-rider-parent:1.8.3`.
  - Compile dependencies: `dragon-rider-core` and `dragon-rider-utils-json` (both at `${project.version}`), and `net.sf.ehcache:ehcache:2.10.6`.
  - Test-scope only: `terracotta-toolkit-runtime` 4.3.1, `terracotta-toolkit-api` 2.7, `terracotta-toolkit-api-internal` 1.17, `dragon-rider-test`, JUnit, `jcl-over-slf4j`, and `logback-classic`.
  - Build plugins: `properties-maven-plugin` sets the system property `tc.config` to `${basedir}/src/test/resources/tc-config.xml` in the `pre-integration-test` phase. `maven-failsafe-plugin` runs the `integration-test` and `verify` goals with `surefire-junit47`.
  - The `tc-maven-plugin` block is commented out, so Maven does not start Terracotta itself.
  - Repositories: Terracotta snapshot and release repositories on terracotta.org.
  - Property `license.licenseResolver` points to `${project.baseUri}/../src/license`.
- `.gitignore`: ignores `/target` (Maven build output).

## Subfolders

- `src/`: All module content. Production code is under `src/main/java/org/dragonrider/`, tests under `src/test/java/`, and XML fixtures under `src/test/resources/`. Look here for any code, test, or fixture change. Read `src/AGENTS.md` next.

## Gotchas

- Terracotta libraries are test-scoped. Production code does not depend on them at compile time.
- `tc.config` is set only at `pre-integration-test`, so it is not set for phases that run before it.
- Failsafe runs the integration tests. The Terracotta ports in `src/test/resources/tc-config.xml` are fixed (9510, 9520, 9540), so parallel builds on one machine can conflict.
- Cache-name constants are duplicated in `DRAGONRIDERRavenRoostConstants` and `DragonRiderRavenRoostWrapper`. Keep them in sync.
- Cache state is in-memory and per node. For the full list of runtime pitfalls, see `src/AGENTS.md`.
