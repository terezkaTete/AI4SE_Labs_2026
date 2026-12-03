# java

Root of the Java source tree for the `dragon-rider-webapi-gryphon-codex` module. This folder has no Java sources of its own. All code is in the `org/` package tree, which holds the DragonRider web layer (`org.dragonrider.web`).

## Files

- No Java files are directly in this folder.

## Subfolders

- `org/`: Top-level package directory containing the `org.dragonrider` tree. The web layer code (Jersey 2 REST API bootstrap and clients) is under `org/dragonrider/web/`. See `org/AGENTS.md`.

## Gotchas

- Package names must match directory paths. Classes live under `org/dragonrider/web/...` and use the package `org.dragonrider.web`.
- The resource package `org.dragonrider.web.api.resources` is hardcoded in `DragonRiderApiApplicationGryphonCodex.init()`. Renaming or moving it breaks resource discovery.
- `ApiConfig` (`org.dragonrider.web.ApiConfig`) is used by `DragonRiderApiApplicationGryphonCodex`. Its source file was not in the inputs for this folder, so confirm its location before editing.
- Read `org/dragonrider/web/api/AGENTS.md` and `org/dragonrider/web/jersey2/AGENTS.md` before changing code in those folders. They cover constructor and `init()` ordering, the static `ApiConfig` used in filters, unsynchronized lazy client creation, and client lifecycle.
- Some comments in `org/dragonrider/web/jersey2/` mention `HttpClient` or other modules. The code uses the JAX-RS `Client`, so trust the code over those comments.
