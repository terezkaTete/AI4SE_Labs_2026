# main

Main source root for the `dragon-rider-webapi-gryphon-codex` module. This folder holds no Java files directly. Its only content is the `java/` source tree, which contains the DragonRider Jersey 2 web layer.

## Files

- No files directly in this folder.

## Subfolders

- `java/`: Root of the Java source tree. All code is under `org/`, in package `org.dragonrider.web`. Look here for REST API bootstrap, resources, and Jersey 2 clients. See `java/AGENTS.md`.

## Gotchas

- Package names must match directory paths. Classes under `java/org/dragonrider/web/...` use package `org.dragonrider.web`.
- `DragonRiderApiApplicationGryphonCodex.init()` hardcodes the resource package `org.dragonrider.web.api.resources`. Renaming or moving that package breaks resource discovery.
- `ApiConfig` (`org.dragonrider.web.ApiConfig`) is used by `DragonRiderApiApplicationGryphonCodex`. Its source file was not provided, so confirm its location before editing it.
- Before changing code in `java/org/dragonrider/web/api/` or `java/org/dragonrider/web/jersey2/`, read the AGENTS.md in that folder. They cover constructor and `init()` ordering, the static `ApiConfig` used in filters, unsynchronized lazy client creation, and client lifecycle.
- Some comments in `org/dragonrider/web/jersey2/` mention `HttpClient` or other modules. The code uses the JAX-RS `Client`, so trust the code over those comments.
