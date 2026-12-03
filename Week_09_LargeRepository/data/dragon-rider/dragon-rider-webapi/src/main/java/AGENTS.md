# java

Java source root for the `dragon-rider-webapi` Maven module (`src/main/java`). This folder has no source files of its own. All code is under `org/`, in the `org.dragonrider` package tree.

## Important files

- None directly in this folder.

## Subfolders

- `org/`: Package root for the module. It contains the `org.dragonrider` tree, including the REST layer under `org/dragonrider/web/api/`. See `org/AGENTS.md`.

## Gotchas

- Keep the package name `org.dragonrider.web` intact. Runtime and Swagger scanning rely on `org.dragonrider.web.api.resources`, so renaming packages under `org/dragonrider/` breaks scanning.
- REST behavior belongs in `org/dragonrider/web/api/` or below, not directly in `org/` or `org/dragonrider/`.
- Lifecycle and configuration details, such as `DragonRiderJacksonMapper` being a runtime-managed `@Provider` and Swagger setup in a static initializer, are documented in `org/dragonrider/web/api/AGENTS.md`.
