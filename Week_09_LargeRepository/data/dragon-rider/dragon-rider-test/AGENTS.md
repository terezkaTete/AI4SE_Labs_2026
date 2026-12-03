# dragon-rider-test

Maven module folder for the `dragon-rider-test` jar, the test module of the dragon-rider project. It holds the module's `pom.xml`, a `.gitignore`, and the `src/` tree with the module's sources and tests. This folder contains no Java code itself.

## Files

- `pom.xml`: Maven descriptor for `org.dragon-rider:dragon-rider-test` (packaging `jar`). Inherits from `org.dragon-rider:dragon-rider-parent:1.8.3`. Sets the property `license.licenseResolver` to `${project.baseUri}/../src/license`.
- `.gitignore`: ignores `/bin` in this folder.

## Dependencies (pom.xml)

- No scope set: `dragon-rider-core` (version `${project.version}`), `jcl-over-slf4j`, `logback-classic`, `junit`. Versions and scopes for the last three come from the parent.
- `test` scope: `hsqldb`, `mockito-all`, `spring-jdbc`.

## Subfolders

- `src/`: Source root with `main/` (production code and resources) and `test/` (JUnit tests). Look here for any code or test. See `src/AGENTS.md`.

## Gotchas

- `dragon-rider-core` is resolved from `${project.version}`, so it must be built or installed at the same version as this module (inherited 1.8.3) before this module compiles on its own.
- `hsqldb`, `mockito-all` and `spring-jdbc` are test-scoped. Code under `src/main` cannot rely on them at runtime.
- `pom.xml` does not declare a dependency on the `dragonrider-test` module, which holds the shared test helpers listed in `src/AGENTS.md`. If tests need those helpers, check whether the parent provides the dependency before adding it.
- `license.licenseResolver` points outside this folder, to `src/license` next to this module. Changing the module directory layout breaks this path.
- Adding a second `dragon-rider-test` build output or new artifacts under `/bin` is ignored by git, so do not commit files from there.
