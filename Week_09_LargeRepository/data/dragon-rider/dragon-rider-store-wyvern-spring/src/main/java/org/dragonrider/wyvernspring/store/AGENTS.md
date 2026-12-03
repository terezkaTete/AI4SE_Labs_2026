# store

Purpose: Elasticsearch-backed (WyvernSpringSearch) implementations of the DragonRider audit-event repository, property store, and relic (feature flag) vault. Each class wraps a `WyvernSpringConnection` and builds queries through `WyvernSpringQueryBuilder`.

## Important files

- `EventRepositoryWyvernSpring.java`: extends `AbstractEventRepository`. Saves and queries audit events.
  - `saveEvent(Event)`: calls `Util.assertEvent`, then executes `queryCreateEvent`; returns `true` if the Jest result succeeded.
  - `getEventByUUID(String uuid, Long timestamp)`: fetches one event by id; the timestamp argument is unused.
  - `searchFeatureUsageEvents(EventQueryDefinition)`, `getFeatureUsageHitCount`, `getFeatureUsageHistory` (builds a `TimeSeriesChart`), `getHostHitCount`, `getUserHitCount`, `getSourceHitCount`: all query `ACTION_CHECK_OK` events via `queryGetEventQueryDefinition`.
  - `purgeFeatureUsage(EventQueryDefinition)`: delegates to `purgeAuditTrail`.
  - Uses `EventConstants` actions (`ACTION_CREATE`, `ACTION_UPDATE`, `ACTION_DELETE`, `ACTION_TOGGLE_ON/OFF`, `ACTION_CLEAR`, `ACTION_DISCONNECT`).
- `PropertyStoreWyvernSpring.java`: extends `AbstractPropertyStore`. Stores `Property<T>` objects.
  - Constructors: `(WyvernSpringConnection)` and `(WyvernSpringConnection, String xmlFile)`; the second imports properties from the XML file via `importPropertiesFromXmlFile`.
  - `createProperty`, `readProperty`, `deleteProperty`, `existProperty`, `readAllProperties`, `listPropertyNames`, `clear`, `createSchema` (flushes the index).
  - `getConnection()` / `setConnection(...)`; `getBuilder()` lazily creates a `WyvernSpringQueryBuilder`.
- `RelicVaultWyvernSpring.java`: extends `AbstractRelicVault`. Stores `Feature` objects (feature flags).
  - Constructors: no-arg (connection left null, so it must be set before use), `(WyvernSpringConnection)`, and `(WyvernSpringConnection, String xmlFile)`. The XML constructor imports features and then flushes the index.
  - `create`, `read`, `readAll`, `update`, `delete`, `exist`, `enable`, `disable`.
  - `grantRoleOnFeature` / `removeRoleFromFeature` modify `Feature.getPermissions()`.
  - `enableGroup` / `disableGroup` iterate over `getBuilder().getFeatureTechIdByGroup(...)`.

## Dependencies

- `org.dragonrider.wyvernspring.WyvernSpringConnection` and `WyvernSpringQueryBuilder` (sibling package, same module family).
- `org.dragonrider.audit.*` and `org.dragonrider.audit.repository.AbstractEventRepository`.
- `org.dragonrider.property.store.AbstractPropertyStore`, `org.dragonrider.store.AbstractRelicVault`, `org.dragonrider.core.Feature` / `RelicVault`.
- `org.dragonrider.utils.Util` for argument assertions.
- Jest client (`io.searchbox.*`): `JestResult`, `SearchResult`, `SearchResult.Hit`.

## Gotchas

- Connection is injected only via constructors; the no-arg `RelicVaultWyvernSpring()` requires `setConnection` or a later init, otherwise calls will NPE.
- `EventRepositoryWyvernSpring` has no builder getter shown here and its `builder` field is not lazily initialized in the visible code; verify it is set before use.
- Reads use `getFirstHit(...).source` or `getSourceAsObject(...)` without null checks in some paths (`getEventByUUID`, `read`, `readProperty`); a missing document can throw.
- `readAll` / `readAllProperties` run two searches: one to count (`getTotal`) and one sized to that total. Large counts load everything into memory.
- `getTotal()` is unboxed via `Long.valueOf(...).intValue()`, so it fails if the total is null.
- The `xmlFile` constructors perform side effects (import, and for the relic vault, an index flush) at construction time.
- `createSchema()` in the property store and the XML constructor of the relic vault both flush the index, which deletes stored data.
- `clear()` in the property store runs `queryClear()`, which removes all properties.
- Javadoc and comments mention "Elasticsearch"; the implementation is WyvernSpringSearch via Jest.

## Subfolders

None.
