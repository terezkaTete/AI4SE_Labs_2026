# src

This folder is the source root of the `dragon-rider-store-spring-sky-charter` module. It has no files of its own, so all production code and resources are in `main/`.

## Files

None directly in this folder.

## Subfolders

- **main/**: Production tree (`src/main`) with the Java source in `java/` and runtime resources in `resources/`. Look here for any class, configuration, or Spring registration. See `main/AGENTS.md`.

## Gotchas

- To find a class, read the AGENTS.md files on the path to it, in order: `main/java/org/AGENTS.md`, `main/java/org/dragonrider/AGENTS.md`, `main/java/org/dragonrider/spring/AGENTS.md`, then `main/java/org/dragonrider/spring/skycharter/AGENTS.md`.
- Known pitfalls are documented in the deeper folders:
  - `DragonRiderEnvironmentRepository.findOne` currently returns `null`.
  - `DragonRiderPropertyStoreSpringConfig` rejects all writes with `UnsupportedOperationException`.
- Maven copies `main/resources/` to `target/classes`. Edits there have no effect on a running application until the module is rebuilt and restarted.
- `application.properties` must stay directly in `main/resources/` to be picked up by default.
- Before editing `main/resources/META-INF/spring.factories`, confirm its encoding and that each listed class exists on the runtime classpath.
