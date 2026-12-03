# src

Source root of the `dragon-rider-webapi` Maven module. This folder holds no files of its own. Its only direct subfolder is `main/`, which contains the production code.

## Important files

- None directly in this folder.

## Subfolders

- `main/`: Source root for production code (`src/main`). It holds no files itself and contains the `java/` source tree with the `org.dragonrider` package, including the REST layer. Look here for any main-code change. See `main/AGENTS.md`.

## Gotchas

- Do not add Java sources directly in `src/` or in `src/main/`. Production Java goes under `src/main/java/org/dragonrider/`.
- Keep the package `org.dragonrider.web` intact. Runtime and Swagger scanning rely on `org.dragonrider.web.api.resources`, so renaming packages under `org/dragonrider/` breaks scanning.
- REST behavior belongs in `src/main/java/org/dragonrider/web/api/` or below, not directly in `src/main/java/org/` or `src/main/java/org/dragonrider/`.
- Lifecycle and configuration details, such as `DragonRiderJacksonMapper` being a runtime-managed `@Provider` and Swagger setup in a static initializer, are documented in `main/java/org/dragonrider/web/api/AGENTS.md`.
