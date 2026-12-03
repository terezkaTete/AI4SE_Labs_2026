# dragon-rider-strategy-oracle-brew

Maven jar module that adds the OracleBrew (Drools-based) strategy integration to dragon-rider. This folder holds only the build descriptor. The Java code, resources, and tests live under `src/`.

## Files

- `pom.xml`: Maven build for `org.dragon-rider:dragon-rider-strategy-oracle-brew`, packaging `jar`, with parent `org.dragon-rider:dragon-rider-parent:1.8.3`.
  - Properties: `oracle-brew.version` = `6.3.0.Final`; `license.licenseResolver` = `${project.baseUri}/../src/license`.
  - Compile dependencies: `org.dragon-rider:dragon-rider-core` (version `${project.version}`), `org.drools:drools-core` and `org.drools:drools-compiler` (both `${oracle-brew.version}`).
  - Test dependency: `junit:junit` (test scope; no version in this file).
  - Build: `maven-compiler-plugin` with `source` and `target` set to `1.8`.

## Subfolders

- `src/`: Source root for the module, split into `main/` (production code and resources) and `test/` (tests, XML feature configs, DRL rules, KIE descriptor). Read `src/AGENTS.md` first, then its child AGENTS.md files for the Java tree and test resources.

## Gotchas

- Code must compile at Java 1.8 (`source`/`target`). Newer language features will fail the build.
- Keep `drools-core` and `drools-compiler` on the same version. Both use the single `oracle-brew.version` property, so change it in one place.
- `dragon-rider-core` resolves to `${project.version}`. Build it from the same reactor or version before building this module.
- The license resolver path is relative to the module's base URI (`../src/license`). Moving this module changes where the license files are read from.
- The `junit` dependency has no version here. Its version is expected to come from the parent's dependency management.
- Runtime and configuration pitfalls, such as the OracleBrew singleton initialization order and test resource loading, are documented in `src/AGENTS.md` and its subfolders.
