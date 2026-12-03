# dragon-rider-store-storm-forge

Maven module that provides a Hazelcast-backed JCache (JSR-107) provider for the dragon-rider cache layer. Its production classes live under `src/main/java/org/dragonrider/stormforge/`, and it builds on `dragon-rider-store-rune-coffer`.

## Files

- `pom.xml`: Maven build for the `jar` artifact `org.dragon-rider:dragon-rider-store-storm-forge`, parent `dragon-rider-parent` 1.8.3.
  - Properties: `storm-forge.version` = 3.5.3 (Hazelcast version), `jsr107.version` = 1.0.0 (declared, but no dependency in this pom uses it), `license.licenseResolver` = `${project.baseUri}/../src/license`.
  - Compile dependencies: `dragon-rider-store-rune-coffer` (`${project.version}`), `com.hazelcast:hazelcast` 3.5.3, `org.fusesource.jansi:jansi` 1.11.
  - Test-scope dependencies: `dragon-rider-test`, `junit:junit`, `org.slf4j:jcl-over-slf4j`, `ch.qos.logback:logback-classic`.
  - Build: `maven-compiler-plugin` with source and target `1.8`.

## Subfolders

- `src/`: Source root with `main/` (production code) and `test/` (JUnit 4 tests and resources). Look here for any code or test change. See `src/AGENTS.md`.

## Gotchas

- Production classes are in `src/main/java/org/dragonrider/stormforge/`. `CacheManagerStormForge` is a Hazelcast-backed JCache `CachingProvider` and extends `DragonRiderRuneCofferManager` from `org.dragonrider.cache` in the `dragon-rider-store-rune-coffer` module.
- Hazelcast is pinned through `storm-forge.version`. Change the version there, not in the dependency block.
- The compiler targets Java 1.8, so do not use newer language features.
- `jsr107.version` is declared but unused in this pom. Do not assume a JSR-107 API dependency comes from this module; check the parent or the rune-coffer module.
- Thread-safety and cache lifecycle come from `DragonRiderRuneCofferManager` and Hazelcast, not from this folder.
- `jansi` is a compile-scope dependency, so it ships with the jar.
- Tests need the `dragon-rider-test` artifact and the logback and jcl-over-slf4j test dependencies.
