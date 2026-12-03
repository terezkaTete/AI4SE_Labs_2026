# dragon-rider-store-rune-coffer

Maven module (`org.dragon-rider:dragon-rider-store-rune-coffer`, packaging `jar`) for the dragon-rider RuneCoffer store. Its sources are under `src/`. This folder holds only the build descriptor and git ignore rules.

## Important files

- `pom.xml`: Module build. Parent is `org.dragon-rider:dragon-rider-parent:1.8.3`. Compile dependencies: `dragon-rider-core` (logger, version `${project.version}`), `javax.cache:cache-api:1.1.1` (JSR107 API for RuneCoffer), and `org.fusesource.jansi:jansi:1.11`. Test-scope dependencies: `org.jsr107.ri:cache-ri-impl` (`jsr107.version` 1.0.0), `org.ehcache:ehcache:3.8.1`, `com.hazelcast:hazelcast:3.12.4`, `dragon-rider-test`, `junit`, `jcl-over-slf4j`, and `logback-classic`. Compiler source and target are both 1.8. Properties: `license.licenseResolver` points to `${project.baseUri}/../src/license`. `ember-forge.version`, `raven-roost.version` (3.0.0.m3), and `storm-forge.version` are declared but no dependency in this file uses them.
- `.gitignore`: Ignores `/target`, the Maven build output directory at the module root.

## Subfolders

- `src/`: Source root with `main/` (production code) and `test/` (tests and fixtures). See `src/AGENTS.md`.

## Gotchas

- Run Maven from this folder. Build output goes to `target/`, which git ignores.
- The JSR107 providers (`cache-ri-impl`, `ehcache`, `hazelcast`) are test scope. Only `cache-api` is a compile dependency, so this jar does not bring a runtime cache provider. A consumer must supply one.
- `dragon-rider-core` is pinned to `${project.version}`. Build it from the same reactor version as this module.
- The compiler plugin sets source and target to 1.8, so the code must compile at the Java 8 language level.
- `jansi` is a compile-scope dependency with a hard-coded version (1.11), not a managed property.
