# dragonrider

Java package root (`org.dragonrider`) for the DragonRider web API module. This folder has no source files of its own; it only contains the `web/` subpackage, which holds the REST layer.

## Important files

- None directly in this folder.

## Subfolders

- `web/`: Web layer of DragonRider, served under `/dragonrider/...`. This folder has no source of its own, so look in `web/api/` and below for REST code. See `web/AGENTS.md`.

## Gotchas

- Keep the package name `org.dragonrider.web` intact. Runtime and Swagger scanning rely on `org.dragonrider.web.api.resources`, so renaming packages breaks scanning.
- Put REST behavior in `web/api/` or below, not in this folder.
- Lifecycle and configuration details, such as `DragonRiderJacksonMapper` being a runtime-managed `@Provider` and Swagger setup in a static initializer, are documented in `web/api/AGENTS.md`.
