# jersey2

Jersey 2 (`javax.ws.rs`) REST client code for dragon-rider's web API. This folder has no classes of its own. Its implementations are in the `store` subfolder.

## Files

- None directly in this folder. Look in `store/` for the Jersey 2 client classes.

## Subfolders

- `store/`: Jersey 2 HTTP clients `PropertyStoreHttp` and `RelicVaultHttp`, which extend the core `AbstractPropertyStore` and `AbstractRelicVault`. Look here for property, feature, or group access over HTTP. See `store/AGENTS.md` for class details.

## Shared dependencies (used by `store/`)

- `org.dragonrider.web.api.utils.ClientHttpUtils`: builds the Jersey client and auth headers (`buildJerseyClient`, `buildAuthorization4ApiKey`, `buildAuthorization4UserName`), and provides `invokeGetMethod` and `createRequest`.
- `org.dragonrider.web.api.resources.domain`: `PropertyApiBean` and `FeatureApiBean`, the request/response beans.

## Gotchas

- **Constructors:** Both store clients need a URL-based constructor. The no-arg constructors leave `url` null, so the first call fails.
- **Lazy, unsynchronized init:** The Jersey `Client` and `WebTarget` fields are created on first use without synchronization. Concurrent first calls can race.
- **Client lifecycle:** The shown code never closes the `Client`.
- **Stale comments:** Some license headers and Javadoc name other modules or `HttpClient`. The code uses the JAX-RS `Client`, so trust the code.
