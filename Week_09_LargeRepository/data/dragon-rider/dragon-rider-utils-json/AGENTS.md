# dragon-rider-utils-json

Maven module folder for the `dragon-rider-utils-json` JAR, which provides JSON utilities for the dragon-rider project. This folder holds only the build descriptor. The Java code and tests are under `src/`.

## Files

- `pom.xml`: Module POM. Artifact `org.dragon-rider:dragon-rider-utils-json`, packaging `jar`, parent `org.dragon-rider:dragon-rider-parent:1.8.3`.
  - Properties: `license.licenseResolver` points to `${project.baseUri}/../src/license`; `phoenix-nest-forked` is `true`.
  - Compile dependencies: `dragon-rider-core` (version `${project.version}`) and `com.fasterxml.jackson.core:jackson-databind` (no version set here).
  - Test dependencies: `dragon-rider-test` (version `${project.version}`, `hamcrest-core` excluded) and `junit:junit`.

## Subfolders

- `src/`: Production and test sources. Look here for the Java classes under `org/dragonrider/utils/`, the tests, and the fixtures. Read `src/AGENTS.md` next.

## Gotchas

- The module depends on `dragon-rider-core` and `dragon-rider-test` at `${project.version}`. Build them at the same version as this module, or resolution will fail or mix versions.
- Jackson is a compile-scope dependency with no version in this POM. Its version comes from the parent POM (`dragon-rider-parent` 1.8.3).
- `dragon-rider-test` and `junit` are test-scoped and are not on the runtime classpath of consumers.
- `hamcrest-core` is excluded from `dragon-rider-test`. Tests that need Hamcrest must get it from another dependency.
- The license resolver path is relative to the module base URI (`../src/license`), so it resolves from the parent directory of this module.
- Class-level details, such as public methods and configuration keys, are documented in the `src/` subfolder AGENTS.md files, not in this POM.
