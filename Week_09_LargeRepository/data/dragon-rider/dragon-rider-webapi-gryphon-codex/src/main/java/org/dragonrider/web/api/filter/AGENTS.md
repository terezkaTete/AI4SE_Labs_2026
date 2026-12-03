# filter

Jersey (JAX-RS) components for the GryphonCodex web API: an API-key request filter, the `ApiKey` POJO it validates against, and two logging listeners for application and request lifecycle events. Registration of these classes is not defined in this folder.

## Files

- **`ApiKey.java`**: POJO with `userId`, `value`, and `expirationTime` (`java.util.Date`). Constructors: `ApiKey()` and `ApiKey(String userId, String value)`. Standard getters and setters. Contains no authentication logic.
- **`ApiKeyValidatorFilter.java`**: `ContainerRequestFilter` that validates the `X-DRAGONRIDER-APIKEY` header (constant `HEADER_APIKEY`).
  - Constructors: `ApiKeyValidatorFilter()` (no-arg, for introspection) and `ApiKeyValidatorFilter(Map<String, ApiKey> apiKeys)`, which sets the static map.
  - `filter(ContainerRequestContext)`: throws `WebApplicationException` with `401 UNAUTHORIZED` in three cases: header missing, key not in the map, or `expirationTime` before now.
  - `static getValidApiKeysMap()` / `static setValidApiKeysMap(Map)`: access the shared static map, keyed by the API key value.
  - Uses SLF4J `logger` (protected instance field).
- **`JerseyApplicationEventListener.java`**: `@Provider` `ApplicationEventListener`. `onEvent` logs at INFO for `INITIALIZATION_START`, `INITIALIZATION_FINISHED`, and `INITIALIZATION_APP_FINISHED`. `onRequest` returns a new `JerseyRequestEventListener` per request.
- **`JerseyRequestEventListener.java`**: `@Provider` `RequestEventListener`. `onEvent` logs `ON_EXCEPTION` events at ERROR (URI, exception class, message) and all other events at DEBUG (URI and type).

## Gotchas

- **Static state:** `validApiKeysMap` is a `static` field shared by all instances. The map is stored by reference, not copied.
- **Null map:** Using the no-arg constructor without calling `setValidApiKeysMap` (or the map constructor) leaves the map `null`. Then `filter` throws `NullPointerException` on any request that includes the header.
- **Null expiration:** `filter` calls `currentKey.getExpirationTime().before(...)`, so an `ApiKey` with a null `expirationTime` causes a `NullPointerException`.
- **Instantiation:** Jersey creates the filter through introspection, which is why the no-arg constructor exists. Populate the map through the static setter before requests arrive.
- **Authentication scope:** The filter only checks presence, existence, and expiry of the key. There is no authentication or authorization, as stated in the `ApiKey` Javadoc.
- **Header lookup:** Uses `getFirst`, so only the first value of a repeated header is checked.

## Subfolders

None.
