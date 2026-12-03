# utils

Static HTTP helpers for the DragonRider web API client code. They build a Jersey `Client`, add authentication headers to requests, and build `Authorization` header values. All methods are static; the class has a private constructor and cannot be instantiated.

## Files

- **ClientHttpUtils.java**: Shared HTTP plumbing for calling the DragonRider REST API.
  - `buildJerseyClient()`: Returns a new `javax.ws.rs.client.Client` built from a `ClientConfig` that registers `io.swagger.jaxrs.json.JacksonJsonProvider` and `org.dragonrider.web.api.DragonRiderJacksonMapper`. Each call creates a new client.
  - `createRequest(WebTarget, String auth, MediaType)`: Calls `Util.assertNotNull(webTarget)`. Uses `webTarget.request()` if `mediaType` is null, otherwise `webTarget.request(mediaType)`. Adds the `HEADER_AUTHORIZATION` header only when `Util.hasLength(auth)` is true.
  - `invokeGetMethod(WebTarget, String auth)`: GET with `APPLICATION_JSON` accept type.
  - `invokeDeleteMethod(WebTarget, String auth)`: DELETE with no media type set.
  - `invokePostMethod(WebTarget, String auth)`: POST with `APPLICATION_JSON` accept type and an empty `Entity.text("")` body.
  - `buildAuthorization4ApiKey(String apiKey)`: Returns `PARAM_AUTHKEY + "=" + apiKey`.
  - `buildAuthorization4UserName(String username, String password)`: Returns `" Basic "` plus the Base64 encoding of `username:password`.
  - Constants come from `org.dragonrider.web.DragonRiderWebConstants` (`HEADER_AUTHORIZATION`, `PARAM_AUTHKEY`). `Util` comes from `org.dragonrider.utils`.

## Gotchas

- **Client lifecycle:** `buildJerseyClient()` does not cache. Callers that create clients repeatedly should cache or close them. Nothing in this class closes a client.
- **Auth header selection:** `createRequest` sends the `auth` value unchanged as the `Authorization` header. Pass the output of `buildAuthorization4ApiKey` or `buildAuthorization4UserName`. Passing null or an empty string skips the header silently.
- **Basic auth format:** `buildAuthorization4UserName` returns a value with a leading space (`" Basic ..."`). It encodes with `String.getBytes()` and no explicit charset, so non-ASCII credentials depend on the platform default encoding.
- **Null media type:** `invokeDeleteMethod` passes null, so no accept type is set. The other two invoke methods request JSON.
- **Null target:** `createRequest` fails through `Util.assertNotNull` if `webTarget` is null.
- **Javadoc:** Several `@return` tags are empty. Check the method bodies before relying on the docs.
