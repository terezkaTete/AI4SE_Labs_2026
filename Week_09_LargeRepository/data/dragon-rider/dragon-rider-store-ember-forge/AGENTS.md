# dragon-rider-store-ember-forge

Maven module that packages the EmberForge-backed store implementations for dragon-rider. It depends on `dragon-rider-store-rune-coffer` and Apache Ignite core (EmberForge). This folder holds only the build descriptor; all code lives under `src/`.

## Important files

- `pom.xml`: Module build descriptor. Artifact `dragon-rider-store-ember-forge`, packaging `jar`, parent `org.dragon-rider:dragon-rider-parent:1.8.3`.
  - Properties: `license.licenseResolver` (points to `${project.baseUri}/../src/license`), `jsr107.version` (1.0.0), `ember-forge.version` (1.9.0).
  - Compile dependencies: `dragon-rider-store-rune-coffer` (version `${project.version}`), `org.apache.ignite:ignite-core` (no version set here), `org.fusesource.jansi:jansi` 1.11.
  - Test-scope dependencies: `dragon-rider-test` (`${project.version}`), `junit:junit`, `org.slf4j:jcl-over-slf4j`, `ch.qos.logback:logback-classic`.
  - Build: `maven-compiler-plugin` with source and target `1.8`.

## Subfolders

- `src/`: Source root with production code (`src/main/`) and tests (`src/test/`). Go there for any code change. See `src/AGENTS.md`.

## Gotchas

- `ember-forge.version` and `jsr107.version` are declared as properties, but this `pom.xml` does not reference them. Check the parent POM or other modules before changing them.
- `ignite-core`, `junit`, and `jcl-over-slf4j` have no `<version>` in this file, so their versions come from elsewhere (the parent's dependency management).
- The compiler targets Java 1.8. Do not use newer language features in `src/`.
- `dragon-rider-test` and the logging and JUnit libraries are test-only. Keep test helpers out of `src/main/`.
- The license resolver path is relative to `${project.baseUri}`. Moving this module breaks it unless the path is updated.
