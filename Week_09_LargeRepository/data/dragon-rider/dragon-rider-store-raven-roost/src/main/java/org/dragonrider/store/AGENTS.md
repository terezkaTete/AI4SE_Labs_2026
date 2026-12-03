# store

Ravenroost-backed storage implementations for DragonRider: feature (relic) vault, property store, and audit event repository. Data is kept in a RavenRoost cache through `DragonRiderRavenRoostWrapper`.

## Files
- `RelicVaultRavenRoost.java`: `RelicVault` implementation for `Feature` objects, extends `AbstractRelicVault`. Key methods: `create(Feature)`, `read(String uid)`, `readAll()`, `update(Feature)`, `delete(String)`, `exist(String)`, `enable(String)`, `disable(String)`, `grantRoleOnFeature(String, String)`, `removeRoleFromFeature(String, String)`, `readGroup(String)`, `existGroup(String)`. Constructors: no-arg, `(Configuration cacheConfig)`, `(String xmlRavenRoostConfig)`. The file is truncated in the source provided, so later methods are not described here.
- `PropertyStoreRavenRoost.java`: `AbstractPropertyStore` implementation for `Property<T>`. Key methods: `createProperty`, `readProperty`, `updateProperty(String, String)`, `updateProperty(Property<T>)`, `deleteProperty`, `existProperty`, `readAllProperties`, `listPropertyNames`, `clear`. Constructors match `RelicVaultRavenRoost`. Uses `PropertyAlreadyExistException`, `PropertyNotFoundException`, and `Util.assertParamHasLength`.
- `EventRepositoryRavenRoost.java`: `AbstractEventRepository` implementation (audit, from `org.dragonrider.audit`). Only a stub: `saveEvent` returns `false`, `getEventByUUID` returns `null`, the hit-count/history/search/audit-trail methods return `null`, and `purgeFeatureUsage`, `purgeAuditTrail`, `createSchema` are empty.
- `package-info.java`: package Javadoc ("RelicVault for RAVENROOST"); no code.

## Dependencies
- `org.dragonrider.ravenroost.DragonRiderRavenRoostWrapper`: wraps the RavenRoost cache manager; exposes `getCacheProperties()` and the cache used by the vault.
- `net.sf.ravenroost.Element`, `Cache`, `config.Configuration`: RavenRoost cache types.
- `org.dragonrider.core.Feature`, `RelicVault`; `org.dragonrider.property.Property`, `store.AbstractPropertyStore`; `org.dragonrider.audit.*`.
- `org.dragonrider.utils.Util`: argument validation.

## Gotchas
- Each class has three constructors. The no-arg form builds the wrapper with default settings; the other two pass a RavenRoost `Configuration` or an XML config string to the wrapper.
- Values are stored as `Element(key, object)` and read back with `getObjectValue()` and a cast to `Property<?>` or `Feature`. The stored type must match.
- Writes are read-modify-write. `enable`, `disable`, `grant...`, and `remove...` read the feature, change it, and call `update`. Concurrent callers are not synchronized in this code.
- `readGroup` throws `GroupNotFoundException` when no feature matches, rather than returning an empty map.
- `EventRepositoryRavenRoost` is not functional. Do not rely on it for persisting or querying audit events.
- `package-info.java` and the license headers are copied across modules and show mismatched module names and copyright years. They do not affect behavior.
