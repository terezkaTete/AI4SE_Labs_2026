# store

Feature persistence for DRAGONRIDER core. It holds the `RelicVault` base class, an in-memory store, and a JDBC store, plus the row mappers, SQL constants, and query builder that the JDBC store uses. Feature state (enable flag, group, roles, toggle strategy) is read and written through these classes.

## Important files

- `AbstractRelicVault.java`: Abstract base implementing `RelicVault`. `importFeaturesFromXmlFile(String)` loads a classpath XML via `XmlParser` and calls `importFeatures`. `enable`, `disable`, `grantRoleOnFeature`, `removeRoleFromFeature`, `addToGroup`, `removeFromGroup`, `readGroup`, `existGroup`, `enableGroup`, and `disableGroup` are built on the subclass's `read`, `readAll`, and `update`.
- `InMemoryRelicVault.java`: `RelicVault` backed by a `LinkedHashMap`, mainly for testing. Constructors: `()`, `(String classpathFile)`, `(InputStream)`, `(Map<String, Feature>)`. Overrides `create`, `update`, `delete`, `exist`, `enable`, `disable`, `grantRoleOnFeature`, `removeRoleFromFeature`.
- `RelicLedger.java`: JDBC `RelicVault` over a `DataSource`. Constructors: `()`, `(DataSource)`, `(DataSource, String xmlConfFile)`. `createSchema()` creates the FEATURES, CUSTOM_PROPERTIES, and ROLES tables if missing. Overrides `enable`, `disable`, `exist`, and `read` (`read` also loads roles). SQL failures are wrapped in `FeatureAccessException`.
- `JdbcQueryBuilder.java`: Builds table names and DDL. Public fields `tablePrefix` (default `DRAGONRIDER_`) and `tableSuffix` (default empty). Constructors: `(prefix, suffix)`, `(prefix, suffix, schema)`. Methods: `getTableNameFeatures/Roles/CustomProperties/Properties/Audit()`, `sqlCreateTableFeatures/Roles/CustomProperties()`. Also supplies the feature queries `RelicLedger` calls (e.g. `getFeature()`, `enableFeature()`).
- `JdbcStoreConstants.java`: SQL string constants (`SQL_CREATE`, `SQL_UPDATE`, `SQL_ENABLE`, `SQL_ADD_ROLE`, `SQL_PROPERTY_CREATE`, ...) and column names (`COL_FEAT_*`, `COL_ROLE_*`, `COL_EVENT_*`).
- `JdbcFeatureMapper.java`: `mapFeature(ResultSet)` builds a `Feature` without roles. `enable` is `ENABLE > 0`. A toggle doctrine is set only when `STRATEGY` is non-empty, using `EXPRESSION` parsed by `MappingUtil.toMap` as init params.
- `JdbcEventMapper.java`: `mapEvent(ResultSet)` builds an `org.dragonrider.audit.Event` from `COL_EVENT_*` columns. Custom keys come from `COL_EVENT_KEYS` via `MappingUtil.toMap`.
- `package-info.java`: Package Javadoc (version 1.3).

## Subfolders

- `kv/`: Key/value store abstraction (`KeyValueDriver`, `KeyValueRelicVault`, `KeyValuePropertyStore`, `KeyValueEventRepository`). Look here when the backend is a K/V store rather than JDBC.

## Configuration and wiring

- No annotations or config keys in this folder. Stores are created with `new`; there is no dependency injection here.
- Classpath files are resolved through the class loader. A missing file throws `IllegalArgumentException` (from `importFeaturesFromXmlFile`, `InMemoryRelicVault(String)`, or `InMemoryRelicVault(InputStream)` with a null stream).
- Depends on `org.dragonrider.conf.XmlParser`, `org.dragonrider.core.Feature` and `RelicVault`, `org.dragonrider.audit.Event`, `org.dragonrider.property.store.JdbcPropertyMapper`, `org.dragonrider.utils` (`Util`, `JdbcUtils`, `MappingUtil`), and `org.dragonrider.exception.*`.

## Gotchas

- No `RelicLedger` constructor assigns `queryBuilder`. Confirm how it is set before calling anything that uses `getQueryBuilder()`.
- `JdbcQueryBuilder` prefix and suffix apply only to `getTableName*`. The SQL strings in `JdbcStoreConstants` hardcode `DRAGONRIDER_FEATURES`, `DRAGONRIDER_ROLES`, and similar names.
- `createSchema()` does not create the `PROPERTIES` or `AUDIT` tables. The DDL is generic and its comments say it "won't work for all DB".
- `RelicLedger.read()` issues two queries (feature, then roles). Each method opens and closes its own connection from the `DataSource`.
- `InMemoryRelicVault` has no synchronization. The `Map` constructor keeps the caller's map by reference. The group index is rebuilt on every `create`, `update`, and `delete`, which is O(n).
- `JdbcEventMapper.mapEvent` calls `getTimestamp(COL_EVENT_TIME).getTime()` without a null check, so a NULL timestamp throws `NullPointerException`.
- `JdbcFeatureMapper.mapFeature` does not load roles. Use `RelicLedger.read` for a complete feature.
