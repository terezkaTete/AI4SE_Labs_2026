# dragonrider

This folder is the `org.dragonrider` package root in the `dragon-rider-webapi-gryphon-codex` module. It has no source files of its own. All code here sits under the `web/` subfolder, the web layer with the Jersey 2 (JAX-RS) API bootstrap and its HTTP clients.

## Files

- No Java files are directly in this folder.

## Subfolders

- `web/`: Web layer of DragonRider. It holds the Jersey 2 REST API bootstrap (`api/`) and the Jersey 2 REST clients (`jersey2/`). Look here for anything under `org.dragonrider.web`. See `web/AGENTS.md`.

## Shared dependencies across subfolders

- Everything in this folder lives under the package `org.dragonrider.web`, so `web/` is the only package root that matters for code in this folder.
- The resource package `org.dragonrider.web.api.resources` is hardcoded in `DragonRiderApiApplicationGryphonCodex.init()`. Renaming or moving it breaks resource discovery.
- `ApiConfig` (`org.dragonrider.web.ApiConfig`) is used by `DragonRiderApiApplicationGryphonCodex`. Its source file is not among the inputs for this folder, so confirm where it lives before editing it.

## Gotchas

- Subfolder-specific pitfalls (constructor and `init()` ordering, the static `ApiConfig` in the filters, unsynchronized lazy client creation, client lifecycle) are documented in `web/api/AGENTS.md` and `web/jersey2/AGENTS.md`. Read them before changing code in those folders.
- Some comments in `web/jersey2/` name `HttpClient` or other modules. The code uses the JAX-RS `Client`, so trust the code over the comments.
