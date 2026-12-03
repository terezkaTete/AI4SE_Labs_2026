# dragon-rider-store-guild-charter

Maven module for the Dragon Rider Store Guild Charter, a Java library built on Apache Commons Configuration 1.x. This folder holds only the module's `pom.xml`. All Java source lives under `src/`.

## Files

- `pom.xml`: Module build descriptor. Artifact `org.dragon-rider:dragon-rider-store-guild-charter` (packaging `jar`), parent `org.dragon-rider:dragon-rider-parent:1.8.3`.
  - Properties:
    - `guild-charter.version` = `1.10`, used for the Commons Configuration dependency.
    - `license.licenseResolver` = `${project.baseUri}/../src/license`.
  - Compile dependencies:
    - `org.dragon-rider:dragon-rider-core` at `${project.version}`, the logger dependency.
    - `commons-configuration:commons-configuration` at `${guild-charter.version}`.
  - Test-scope dependencies:
    - `junit:junit`
    - `org.dragon-rider:dragon-rider-test` at `${project.version}`
    - `org.slf4j:jcl-over-slf4j`
    - `ch.qos.logback:logback-classic`
    - `org.springframework:spring-test`
  - Versions for the test dependencies are not set in this POM, so they must come from the parent.

## Subfolders

- `src/`: Source root with no files of its own. Contains `main/` (production code, package `org.dragonrider`, plus the Commons Configuration 1.x bridge in `org.dragonrider.commonsconf`) and `test/` (JUnit 4 tests and sample config files in `test/resources/`). Read `src/AGENTS.md` first, then the AGENTS.md in `main/` or `test/` for the area you are changing.

## Gotchas

- Put code changes in `src/main/` or `src/test/`, not here. Only `pom.xml` belongs in this folder.
- Changing `guild-charter.version` changes the Commons Configuration version used by the module. Check the `org.dragonrider.commonsconf` bridge in `src/main/` for compatibility before bumping it.
- `dragon-rider-core` is a compile dependency, so its classes are on the module's compile classpath. `dragon-rider-test`, `junit`, `spring-test`, `jcl-over-slf4j` and `logback-classic` are test-only and are not packaged with the jar.
- `license.licenseResolver` points to `../src/license`, a path outside this module's `src/` folder. Verify it resolves correctly before changing the license setup.
- Known pitfalls in the Java code (null backing fields in `PropertyStoreGuildCharter` and `DragonCharter`, prefix matching in `getKeys`/`getProperties`, copy semantics of `DragonCharter.subset`) are documented in `src/AGENTS.md` and its subfolders.
