# main

This folder is the `src/main` tree of the `dragon-rider-store-spring-sky-charter` module. It holds the production Java source and the runtime resources. It has no files of its own, so work happens in the subfolders.

## Files

None directly in this folder.

## Subfolders

- **java/**: Java source root (`src/main/java`) for the module. All code lives under `org/dragonrider/`, in the `org.dragonrider` package. Look here for any Java class. See `java/AGENTS.md`.
- **resources/**: Classpath root for the module. Holds `application.properties` and the `META-INF/` Spring metadata, which are read at runtime. Look here for configuration or Spring registration. See `resources/AGENTS.md`.

## Gotchas

- To find code, read the AGENTS.md files on the path to it, in order: `java/org/AGENTS.md`, then `java/org/dragonrider/AGENTS.md`, then `java/org/dragonrider/spring/AGENTS.md`, then `java/org/dragonrider/spring/skycharter/AGENTS.md`.
- Known pitfalls are documented in the deeper folders:
  - `DragonRiderEnvironmentRepository.findOne` currently returns `null`.
  - `DragonRiderPropertyStoreSpringConfig` rejects all writes with `UnsupportedOperationException`.
- Maven copies `resources/` to `target/classes`. Edits there have no effect on a running application until the module is rebuilt and restarted.
- `application.properties` must stay directly in `resources/` to be picked up by default.
- Before editing `resources/META-INF/spring.factories`, confirm its encoding and that each listed class exists on the runtime classpath.
