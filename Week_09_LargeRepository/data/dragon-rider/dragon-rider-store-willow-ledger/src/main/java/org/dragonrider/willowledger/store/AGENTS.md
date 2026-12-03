# store

JDBC persistence layer for the willow-ledger module. It implements the audit (`EventRepository`), property (`PropertyStore`), and feature (`RelicVault`) APIs on top of a `DataSource`. Start with `CustodyLedger` for properties, `TreasuryLedger` for features, and `AuditLedger` for events.

## Files

- **AuditLedger.java**: extends `AbstractEventRepository`. Stores and reports audit events. No Spring stereotype annotation is visible.
  - Constructors: `AuditLedger()` and `AuditLedger(DataSource ds)`.
  - `createSchema()` creates the audit table when `JdbcUtils.isTableExist` reports it missing.
  - `saveEvent(Event)`, `getEventByUUID(String, Long)`, `getFeatureUsageHitCount`, `getHostHitCount`, `getUserHitCount`, `getSourceHitCount`, and `getFeatureUsageHistory(EventQueryDefinition, TimeUnit)` returning a `TimeSeriesChart`.
  - Uses `JdbcQueryBuilder`, `EventRowMapper`, `HitCountRowMapper`, and `JdbcStoreConstants` column names.
- **CustodyLedger.java**: `@Repository`, extends `AbstractPropertyStore`, implements `PropertyStore`.
  - Methods: `existProperty`, `createProperty(Property<T>)`, `readProperty`, `updateProperty(String, String)`, `updateProperty(Property<T>)`, `deleteProperty`, `readAllProperties`, `listPropertyNames`, `clear`.
  - Throws `PropertyAlreadyExistException` and `PropertyNotFoundException`.
  - `@Required setDataSource(DataSource)`. `getJdbcTemplate()` throws `IllegalStateException` if no DataSource is set.
  - Reads rows with `CustomPropertyRowMapper`.
- **TreasuryLedger.java**: `@Repository`, extends `AbstractRelicVault`, implements `RelicVault`.
  - Methods: `create(Feature)` (`@Transactional`), `read(String)`, `exist`, `enable`, `disable`.
  - Throws `FeatureAlreadyExistException` on create and `FeatureNotFoundException` when a feature is missing. `read` converts `EmptyResultDataAccessException` into `FeatureNotFoundException`.
  - Reads feature rows with `FeatureRowMapper`, properties with `CustomPropertyRowMapper`, and roles with `SingleColumnRowMapper`.
  - Public constants: `FEATURE_IDENTIFIER_CANNOT_BE_NULL_NOR_EMPTY` and `GROUPNAME_CANNOT_BE_NULL_NOR_EMPTY`.
- **package-info.java**: package Javadoc describing the JDBC implementation of `RelicVault`, with `@version 1.3`.

## Subfolders

- **dto/**: `HitCountDto`, a mutable bean that pairs a column name with a `MutableHitCount`. Look here when changing hit-count results.
- **rowmapper/**: Spring `RowMapper` classes that convert `ResultSet` rows into events, properties, features, hit counts, and roles. Look here when query results map incorrectly.

## Configuration and instantiation

- This folder defines no configuration keys, init parameters, or property files.
- `CustodyLedger` and `TreasuryLedger` are `@Repository` beans and need component scanning. Both have a `DataSource` constructor. `CustodyLedger` also has a `@Required` `setDataSource` setter.
- `AuditLedger` has no annotation in the visible code. Wire it explicitly, through its constructor or a bean definition.

## Gotchas

- `AuditLedger.getEventByUUID(String uuid, Long timestamp)` does not pass `timestamp` to the query. Only the UUID is bound.
- `CustodyLedger.updateProperty(Property<T>)` runs `deleteProperty` and then `createProperty` as separate statements. The visible code has no `@Transactional` on this method, although `Transactional` is imported.
- Most `CustodyLedger` and `TreasuryLedger` operations call `exist`/`existProperty` first, which adds a query per call.
- `TreasuryLedger.create` is `@Transactional`, so the core feature row, permissions, and properties are written together.
- A feature's toggle strategy is stored as its class name plus init params. `FeatureRowMapper` rebuilds it only when the strategy column is non-empty.
- Mappers depend on `JdbcStoreConstants` names and on SQL aliases. A mismatch fails at runtime, not at compile time.
