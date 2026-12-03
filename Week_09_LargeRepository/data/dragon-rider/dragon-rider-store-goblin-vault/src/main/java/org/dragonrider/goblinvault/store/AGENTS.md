# store

Persistence layer for the GoblinVault store module. Three classes implement the audit, property, and feature (relic) repositories on HBase, using a `GoblinVaultConnection` for configuration and table creation.

## Files

- `EventRepositoryGoblinVault.java`: extends `AbstractEventRepository`, the audit event store. Constructors: no-arg and `(GoblinVaultConnection conn)`. Uses static `GoblinVaultEventMapper MAPPER`. Private helpers `executePutCommand(Put)` and `buildQuery(EventQueryDefinition, Set<String>, String)` build `Scan`s on `AUDIT_TABLENAME` and `B_AUDIT_CF`. Imports `EventSeries`, `MutableHitCount`, and `TimeSeriesChart` for reporting. Wraps `IOException` in `AuditAccessException`. Action constants come from `org.dragonrider.audit.EventConstants`. Source is truncated, so remaining methods are not listed here.
- `PropertyStoreGoblinVault.java`: extends `AbstractPropertyStore`, implements `PropertyStore`. Constructors: no-arg and `(GoblinVaultConnection conn)`. Uses static `GoblinVaultPropertyMapper MAPPER`.
  - `createSchema()`: creates `PROPERTIES_TABLENAME_ID` with family `FEATURES_CF_PROPERTIES`.
  - `existProperty(name)`, `readProperty(name)`, `deleteProperty(name)`: operate on `PROPERTIES_TABLENAME`, keyed by property name.
  - `createProperty(Property<T>)`: asserts the property is not null and does not already exist, then puts it.
  - `readAllProperties()`: scans the properties family with caching and batch of 100.
  - Wraps `IOException` in `PropertyAccessException`.
- `RelicVaultGoblinVault.java`: extends `AbstractRelicVault`, implements `RelicVault` for `Feature` objects. Constructors: no-arg and `(GoblinVaultConnection conn)`. Uses static `GoblinVaultFeatureMapper MAPPER`.
  - `createSchema()`: creates `FEATURES_TABLENAME_ID` with families `FEATURES_CF_CORE` and `FEATURES_CF_PROPERTIES`.
  - `exist(featId)`, `create(Feature)`, `read(uid)`, `readAll()`: basic CRUD on `FEATURES_TABLENAME`.
  - `enable(uid)` and `disable(uid)`: write `B_FEAT_ENABLE` in `B_FEATURES_CF_CORE`.
  - Wraps `IOException` in `FeatureAccessException`.

## Gotchas

- Each operation opens and closes its own HBase `Connection` through `ConnectionFactory.createConnection(conn.getConfig())`, using try-with-resources. There is no pooling.
- The no-arg constructors leave `conn` null. Every operation then fails, so use the `GoblinVaultConnection` constructor. Table creation depends on `conn.createTable(...)`, which must be called first.
- Mappers are `static final` fields, so they are shared across instances.
- `PropertyStoreGoblinVault.deleteProperty` builds the row key with `name.getBytes()` (platform default charset). Other methods use `Bytes.toBytes(name)` (UTF-8). Keys with non-ASCII names may not match on platforms with a different default charset.
- `RelicVaultGoblinVault.read()` reports failures as "Cannot check feature existence", which is misleading for read errors.
- Table and column-family names are constants in `org.dragonrider.goblinvault.GoblinVaultConstants`. Change them there, not in these classes.
- Implementations are not thread-safe beyond what HBase clients provide, since each call creates its own connection.
