# web

Web layer of DragonRider, the package root for the REST API. This folder has no source files of its own; all REST code lives in the `api/` subfolder, served under `/dragonrider/...`.

## Important files

- None directly in this folder.

## Subfolders

- `api/`: Jersey (JAX-RS) API implementation: the Jackson `ContextResolver` provider, the Swagger configuration, and the package entry point. Look here for anything about how the API is wired or configured. See `api/AGENTS.md`.
- `api/resources/`: JAX-RS resource classes for `/dragonrider/...` endpoints and exception-to-HTTP mapping. Look here when adding or changing an endpoint or status code. See `api/resources/AGENTS.md`.
- `api/resources/domain/`: request and response beans (Jackson/Swagger DTOs) used by the resources. Look here when a JSON shape changes. See `api/resources/domain/AGENTS.md`.
- `api/security/`: thread-local holder for the JAX-RS `SecurityContext` and its default implementation. Look here for authentication or role checks. See `api/security/AGENTS.md`.

## Gotchas

- Code in this folder is organized only through subpackages. Changes to REST behavior almost always belong in `api/` or below, not here.
- Package `org.dragonrider.web` is the root for the REST layer. The runtime and Swagger scanning rely on the `org.dragonrider.web.api.resources` package name, so renaming packages breaks scanning.
- Config and lifecycle details (such as `DragonRiderJacksonMapper` being a runtime-managed `@Provider` and Swagger setup in a static initializer) are documented in `api/AGENTS.md`.
