# resources

JAX-RS resource classes for the DragonRider REST API under `/dragonrider/...`: status, security, the feature store, groups, properties, cache, and monitoring, plus the exception-to-HTTP mapping. Request and response bodies are the beans in `domain/`.

## Files

- `AbstractResource`: Base class with `@Context` fields `dragonrider`, `uriInfo`, `request`, `securityContext`. Lazy getters `getRelicVault()`, `getRepo()` (EventRepository), `getPropertyStore()`; plus `setPropertyStore(PropertyStore)`.
- `DragonRiderResource`: `@Path("/dragonrider")`, class-level `@RolesAllowed(ROLE_READ)`. `getStatus()` (GET), `getSecurityStatus()` (GET `RESOURCE_SECURITY`, 404 when no AuthorizationsManager), `check` (GET) and `checkPOST` (form body) on `OPERATION_CHECK/{uid}`. Saves the context via `DRAGONRIDERSecurityContextHolder.save(securityContext)`.
- `RelicVaultResource`: `@Path("/dragonrider/store")`, ROLE_READ. `get()`, `readFeatures()`, `readGroups()`, and POST `clearFeatures()` / `createSchema()` on `STORE_CLEAR` / `STORE_CREATESCHEMA`. Also has a cache sub-resource.
- `PropertyStoreResource`: `@Path("/dragonrider/propertyStore")`, ROLE_READ. `get()`, `readProperties()`, POST `clearProperties()` / `createSchema()`, and GET `getStatus()` / POST `clear()` on `RESOURCE_CACHE`.
- `FeatureResource`: `@Path("/dragonrider/store/features/{uid}")`, class-level ROLE_WRITE. `read` (GET, ROLE_READ). `upsertFeature` (PUT) returns 201 on create, 204 on update, 400 on id mismatch or toggle-strategy instantiation failure. Uses `MappingUtil.instanceToggleDoctrine(...)`.
- `GroupResource`: `@Path("/dragonrider/store/groups/{groupName}")`, ROLE_READ. `read` (GET). `operationEnable` / `operationDisableGroup` (POST `OPERATION_ENABLE` / `OPERATION_DISABLE`, ROLE_WRITE). Serializes with `FeatureJsonParser.featureArrayToJson`.
- `PropertyResource`: `@Path("/dragonrider/propertyStore/properties/{name}")`, class-level ROLE_WRITE. `read` (GET), `upsertProperty` (PUT, 201/204/400), `deleteProperty` (DELETE, 204/400/404), and a POST `OPERATION_UPDATE` method (not fully reviewed).
- `MonitoringResource`: `@Path("/dragonrider/monitoring")`, `@JsonIgnoreType`. `getMonitoringStatus` (GET, 404 when `getRepo()` is null) and `getFeatureMonitoring` (GET `/{uid}`, 404 for unknown feature). Query params `PARAM_START` / `PARAM_END` (epoch millis).
- `RuntimeExceptionMapper`: `@Provider ExceptionMapper<RuntimeException>`. `toResponse` returns the message as `text/plain`. `getStatus` maps NotFound to 404, AlreadyExist to 409, Access to 503, `WebApplicationException` to its own status, and everything else to 500.
- `package-info.java`: Package Javadoc only.

Collaborators: `DragonRiderWebConstants` (`ROLE_*`, `OPERATION_*`, `RESOURCE_*`, `STORE_*`, `PARAM_*`, `LOCATION`), the beans in `domain/`, `DragonRiderCacheProxy`, `org.dragonrider.core.Feature`, and Swagger `@Api` / `@ApiOperation` / `@ApiResponses`.

## Subfolders

- `domain/`: Jackson/Swagger DTOs (`FeatureApiBean`, `PropertyApiBean`, `RelicVaultApiBean`, and others) that these resources return and accept. Look there when a JSON shape changes. See `domain/AGENTS.md`.

## Gotchas

- Resources are created by the JAX-RS runtime, which injects the `@Context` fields. Do not instantiate them manually and expect those fields to be set.
- `AbstractResource` getters cache the looked-up object in a field with no synchronization. `setPropertyStore` overrides the cached value.
- In the visible code, `clearFeatures`, `createSchema` (RelicVaultResource), `clearProperties`, `createSchema`, and `clear` (PropertyStoreResource) are POST operations that change the store but have no method-level `@RolesAllowed`. They inherit the class-level ROLE_READ.
- `MonitoringResource` has no `@RolesAllowed` in the visible code.
- `GroupResource.read` documents a 404 response, but the method has no 404 branch.
- `PropertyResource.deleteProperty` returns a `FeatureNotFoundException` message when the property is missing.
- `getFeatureMonitoring` defaults the window to today 00:00 through tomorrow 00:00. `getMonitoringStatus` passes null `start`/`end` straight through to `EventRepositoryApiBean`.
- Feature upsert with a toggle strategy fails with 400 if the strategy class has no default constructor (per the error message in `upsertFeature`).
