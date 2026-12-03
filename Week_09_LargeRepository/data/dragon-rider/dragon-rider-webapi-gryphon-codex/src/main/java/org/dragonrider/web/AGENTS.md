# web

Web layer of the DragonRider project: the Jersey 2 (JAX-RS) REST API bootstrap and the Jersey 2 HTTP clients that call it. This folder has no source files of its own. The code lives in the `api/` and `jersey2/` subfolders.

## Files

- No Java files are directly in this folder.
- `ApiConfig` (`org.dragonrider.web.ApiConfig`) is required by `api/DragonRiderApiApplicationGryphonCodex`, which uses `getDragonRider()`, `isAutorize()`, `isAuthenticate()`, `isDocumentation()`, `getVersion()`, `getHost()`, `getPort()` and `getWebContext()`. Its source is not listed in this folder's inputs, so check whether it lives here or in another module before editing it.

## Subfolders

- `api/`: Jersey 2 bootstrap for the GryphonCodex REST API (`DragonRiderApiApplicationGryphonCodex`), plus the `filter/`, `security/` and `utils/` helpers. Look here for server startup, registration, authentication, authorization or Swagger setup. See `api/AGENTS.md`.
- `jersey2/`: Jersey 2 REST client code. It has no classes of its own; its implementations are in `jersey2/store/` (`PropertyStoreHttp`, `RelicVaultHttp`). Look here for client-side calls to the API. See `jersey2/AGENTS.md`.

## Shared dependencies across subfolders

- `api/utils/ClientHttpUtils` (`org.dragonrider.web.api.utils`) builds the Jersey `Client` and `Authorization` header values. `jersey2/store/` depends on it.
- `org.dragonrider.web.api.resources.domain` holds `PropertyApiBean` and `FeatureApiBean`, the request and response beans shared by the server and the `jersey2` clients.
- The resource package `org.dragonrider.web.api.resources` is hardcoded in `DragonRiderApiApplicationGryphonCodex.init()`. Renaming or moving it breaks resource discovery.

## Gotchas

- Subfolder-specific pitfalls (constructor and `init()` ordering, the static `ApiConfig` in the filters, unsynchronized lazy client creation, and client lifecycle) are documented in `api/AGENTS.md` and `jersey2/AGENTS.md`. Read them before changing code in those folders.
- Some comments in `jersey2/` name `HttpClient` or other modules. The code uses the JAX-RS `Client`, so trust the code over the comments.
