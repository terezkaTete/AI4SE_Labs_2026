# org

This folder is the top-level `org` package directory of the `dragon-rider-webapi-gryphon-codex` module. It has no Java source files of its own. All code lives in the `org.dragonrider` package tree below it, which is the DragonRider web layer.

## Files

- No Java files are directly in this folder.

## Subfolders

- `dragonrider/`: The `org.dragonrider` package root. It has no sources of its own; all code is under `dragonrider/web/` (the Jersey 2 REST API bootstrap and clients). See `dragonrider/AGENTS.md`.

## Shared dependencies and gotchas

- All code under this folder uses the package `org.dragonrider.web`. Look in `dragonrider/web/` for any class you need to change.
- The resource package `org.dragonrider.web.api.resources` is hardcoded in `DragonRiderApiApplicationGryphonCodex.init()`. Renaming or moving that package breaks resource discovery.
- `ApiConfig` (`org.dragonrider.web.ApiConfig`) is used by `DragonRiderApiApplicationGryphonCodex`. Its source file is not in this folder's inputs, so confirm its location before editing it.
- Subfolder-specific pitfalls are documented in `dragonrider/web/api/AGENTS.md` and `dragonrider/web/jersey2/AGENTS.md`. These cover constructor and `init()` ordering, the static `ApiConfig` in the filters, unsynchronized lazy client creation, and client lifecycle. Read them before changing code in those folders.
- Some comments in `dragonrider/web/jersey2/` mention `HttpClient` or other modules. The code uses the JAX-RS `Client`, so trust the code over the comments.
