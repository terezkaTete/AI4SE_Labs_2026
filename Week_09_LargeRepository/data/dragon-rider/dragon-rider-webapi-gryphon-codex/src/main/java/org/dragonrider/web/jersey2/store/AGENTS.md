# store

Jersey 2 (`javax.ws.rs`) REST client implementations of the dragon-rider property store and relic vault. Each class talks to a remote dragon-rider web API over HTTP and extends an abstract base class from the core modules.

## Files

- **PropertyStoreHttp.java**: `extends AbstractPropertyStore` (`org.dragonrider.property.store`). Client for the property store resource.
  - Constructors:
    - `()`: no URL; calls fail until the URL is set.
    - `(String rootApiUrl)`
    - `(String rootApiUrl, String apiKey)`: builds the auth header with `ClientHttpUtils.buildAuthorization4ApiKey`.
    - `(String rootApiUrl, String username, String password)`: builds the auth header with `ClientHttpUtils.buildAuthorization4UserName`.
  - `getJerseyClient()`: lazily builds the client with `ClientHttpUtils.buildJerseyClient()`.
  - `existProperty(name)`: GET on `{url}/{RESOURCE_PROPERTYSTORE}/{RESOURCE_PROPERTIES}/{name}`. Returns true on 200, false on 404, and throws `PropertyAccessException` otherwise.
  - `createProperty(Property<T>)`: throws `PropertyAlreadyExistException` if the property exists. Otherwise PUTs a `PropertyApiBean` and expects 201, or throws `FeatureAccessException`.
  - Imports `STORE_CLEAR` and `STORE_CREATESCHEMA` and uses `PropertyJsonParser`. The rest of the file was truncated, so those methods are not described here.
- **RelicVaultHttp.java**: `extends AbstractRelicVault` (`org.dragonrider.store`). Client for the features and groups resources.
  - Same four constructors and auth handling as `PropertyStoreHttp`, stored in `authorizationHeaderValue`.
  - `getStore()` targets `RESOURCE_STORE/RESOURCE_FEATURES`. `getGroups()` targets `RESOURCE_STORE/RESOURCE_GROUPS`.
  - `read(String uid)`: GET by uid. Throws `FeatureNotFoundException` on 404 and a generic error on other non-200 responses. It also logs the target URL at info level.
  - Imports `Feature`, `FeatureApiBean`, the static `FeatureJsonParser.parseFeature` and `parseFeatureArray`, and the `OPERATION_*` constants (ADDGROUP, DISABLE, ENABLE, GRANTROLE, REMOVEGROUP, REMOVEROLE). The remaining methods were truncated.
  - Uses `FeatureAlreadyExistException` and `GroupNotFoundException`.
- Shared helpers: `org.dragonrider.web.api.utils.ClientHttpUtils` (client building, auth headers, `invokeGetMethod`, `createRequest`) and `org.dragonrider.web.api.resources.domain` (`PropertyApiBean`, `FeatureApiBean`).

## Gotchas

- **Instantiation:** Use one of the three URL-based constructors. The no-arg constructors leave `url` null, and the first call fails with an assertion from `Util`.
- **Assertion mismatch:** `PropertyStoreHttp.getStore()` uses `Util.assertHasLength(url)`. `RelicVaultHttp.getStore()` and `getGroups()` use `Util.assertNotNull(url)`.
- **Lazy, unsynchronized state:** The Jersey client and the `WebTarget` fields are initialized on first use without synchronization. Concurrent first calls can race.
- **Client lifecycle:** The shown code never closes the `Client`.
- **Check-then-act:** `createProperty` calls `existProperty` before the PUT. This is not atomic. The upsert PUT is commented out in the source.
- **Exception types:** `createProperty` reports a failed create with `FeatureAccessException`, not a property-specific exception.
- **Stale headers:** The license headers name other modules (`dragonrider-webapi-jersey1x`, `dragonrider-web`). The `RelicVaultHttp` Javadoc mentions `HttpClient`, but the code uses the JAX-RS `Client`. Trust the code over these comments.
