# org

Root of the Java source tree for the DragonRider web API module (`dragon-rider-webapi/src/main/java`). This folder holds no source files of its own; all code sits in the `org.dragonrider` package below.

## Important files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Package root `org.dragonrider` for the web API module, containing the `web/` subpackage with the REST layer. Look here for any DragonRider code. See `dragonrider/AGENTS.md`.

## Gotchas

- Keep the package name `org.dragonrider.web` intact. Runtime and Swagger scanning rely on `org.dragonrider.web.api.resources`, so renaming packages under `org/dragonrider/` breaks scanning.
- REST behavior belongs in `org/dragonrider/web/api/` or below, not directly in `org/` or `org/dragonrider/`.
- Lifecycle and configuration details, such as `DragonRiderJacksonMapper` being a runtime-managed `@Provider` and Swagger setup in a static initializer, are documented in `dragonrider/web/api/AGENTS.md`.
