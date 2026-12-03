# main

Source root of the `dragon-rider-webapi` Maven module (`src/main`). This folder holds no files of its own. All production code lives under `java/`.

## Important files

- None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java`) for the module. Contains the `org.dragonrider` package tree, including the REST layer. Look here for any Java code change. See `java/AGENTS.md`.

## Gotchas

- Do not add Java sources directly in `src/main`. Place them under `java/org/dragonrider/`.
- Keep the package name `org.dragonrider.web` intact. Runtime and Swagger scanning rely on `org.dragonrider.web.api.resources`, so renaming packages under `org/dragonrider/` breaks scanning.
- REST behavior belongs in `java/org/dragonrider/web/api/` or below, not directly in `java/org/` or `java/org/dragonrider/`.
- Lifecycle and configuration details, such as `DragonRiderJacksonMapper` being a runtime-managed `@Provider` and Swagger setup in a static initializer, are documented in `java/org/dragonrider/web/api/AGENTS.md`.
