# store

Persistence layer for the Sorceress Chronicle backend. Implements the audit (event), property and relic/feature-vault stores on top of a SorceressChronicle (Cassandra-compatible, DataStax driver) connection. Package: `org.dragonrider.sorceresschronicle.store`.

## Files
- `EventRepositorySorceressChronicle.java` - extends `AbstractEventRepository` (module `dragonrider-audit`). Writes and queries audit events.
  - Constructors: no-arg (default) and `(SorceressChronicleConnection conn)`.
  - Key methods: `createSchema()` (creates `COLUMN_FAMILY_AUDIT` if missing), `saveEvent(Event)` (calls `Util.assertEvent`, returns `true`), `getEventByUUID(String, Long)`, `getFeatureUsageHitCount(EventQueryDefinition)`, `getUserHitCount(EventQueryDefinition)`.
  - Uses `SorceressChronicleQueryBuilder` for CQL, `SorceressChronicleMapper.mapEvent`, and `COL_EVENT_*` / `ACTION_*` constants.
  - Field `ttl` defaults to `-1` (no expiry); a positive value (seconds) is passed to `cqlCreateEvent(ttl)`.
- `PropertyStoreSorceressChronicle.java` - extends `AbstractPropertyStore` (module `dragonrider-property`). Stores properties (roles and custom properties share one column family, `COLUMN_FAMILY_PROPERTIES`).
  - Constructors: no-arg and `(SorceressChronicleConnection conn)`; also `getConn()`, `setConn(...)`, `getBuilder()`.
  - Key methods: `createSchema()`, `existProperty(String)`, `createProperty(Property<T>)`, `readProperty(String)`, `readAllProperties()`, `listPropertyNames()`, `deleteProperty(String)`, `clear()` (truncates).
  - `createProperty` and `deleteProperty`/`readProperty` assert existence/non-existence and throw if the rule is violated.
- `RelicVaultSorceressChronicle.java` - extends `AbstractRelicVault` (module `dragonrider-store`). Stores `Feature` objects (feature toggles).
  - Constructors: no-arg and `(SorceressChronicleConnection conn)`.
  - Key methods: `createSchema()` (creates `COLUMN_FAMILY_FEATURES` and secondary index on `COL_FEAT_GROUPNAME`), `exist(String uid)`, `create(Feature)`, `read(String uid)`, `enable(String)`, `disable(String)`, `delete(String)`.
  - `create` serializes custom properties to JSON strings and the toggle doctrine via `JsonUtils.toggledoctrineAsJson`.

## Gotchas
- Stores are created with either the no-arg constructor (then `conn` must be set via `setConn`, and `getBuilder()` lazily creates the builder from `conn`) or with a connection argument. Calling methods with `conn == null` fails with a NullPointerException.
- `createSchema()` must run before use; it checks `isColumnFamilyExist` and only creates missing tables.
- Mutating methods assert preconditions (`assertFeatureExist`, `assertPropertyNotExist`, etc.) and throw when violated; check these before debugging write failures.
- `getEventByUUID` ignores its `timestamp` argument and returns `null` if no row matches `rs.one()`.
- Hit-count methods aggregate in Java from `rs.all()`, so large query results load fully into memory.
- Stores hold a shared `SorceressChronicleConnection`; no synchronization is present in these classes.
- Logging uses SLF4J; `saveEvent` logs the full event JSON at DEBUG.
