# sorceresschronicle

Package `org.dragonrider.sorceresschronicle` provides the connection setup, constants, CQL statement building and row-to-bean mapping for the SorceressChronicle (DataStax driver) backend. The persistence classes that use these live in `store/`.

## Files
- `SorceressChronicleConnection.java` - Holds the DataStax `Cluster` and `Session`.
  - Constructors: `()`, `(userName, password)`, `(host, port)`, `(host, port, userName, password)`, `(Cluster)` (throws `IllegalArgumentException` on null).
  - Methods: `initSession()` (builds a `Cluster` from `hostName`/`port` if none was supplied, adds credentials only when `Util.hasLength(userName)`, then connects), `createKeySpace()` and `createKeySpace(String name, int replicationFactor)` (SimpleStrategy), `dropSchema()` (drops the audit, features and properties tables), `getKeySpace()`, `getSession()`.
  - Defaults: host `127.0.0.1`, port `9042`, keyspace `dragonrider`, replication factor `3`.
- `SorceressChronicleConstants.java` - Public static constants with a private constructor.
  - Ports, `DEFAULT_HOST`, `DEFAULT_KEYSPACE`, `DEFAULT_REPLICATION_FACTOR`, `CQL_CREATEKEYSPACE`.
  - Table names: `COLUMN_FAMILY_AUDIT` ("audit"), `COLUMN_FAMILY_FEATURES` ("features"), `COLUMN_FAMILY_PROPERTIES" ("properties").
  - Column names: `COL_EVENT_*`, `COL_FEAT_*`, `COL_PROPERTY_*`.
- `SorceressChronicleQueryBuilder.java` - Builds CQL strings for a connection's keyspace.
  - `public static SDF_TIMESTAMP` (pattern `yyyy-MM-dd HH:mm:ss.SSS`).
  - Methods: `cqlDropAudit()`, `cqlDropFeatures()`, `cqlDropProperties()`, `cqlCreateColumnFamilyFeature()`, `cqlCreateIndexGroupName()` (index on `GROUPNAME`), `cqlCreateFeature()`, plus the other statement builders used by the stores.
- `SorceressChronicleMapper.java` - Private constructor and static row-to-bean mappers.
  - `mapFeature(Row)`: reads `ENABLE` as an int (`1` = enabled), parses custom properties via `PropertyJsonParser` and the toggle strategy via `FeatureJsonParser.parseFlipStrategyAsJson`.
  - `mapFeaturePermissions(Row)`: reads the `ROLES` set.
  - `mapProperty(Row)`: calls `PropertyFactory.createProperty`.
  - `mapEvent(Row)`: builds an `Event`.

## Collaborators
- DataStax driver (`com.datastax.driver.core`): `Cluster`, `Session`, `Row`, `QueryBuilder`.
- dragonrider packages: `org.dragonrider.utils` (`Util`, `json.FeatureJsonParser`, `json.PropertyJsonParser`), `org.dragonrider.audit` (`Event`, `EventConstants`, `EventQueryDefinition`), `org.dragonrider.core` (`Feature`), `org.dragonrider.property` (`Property`, `PropertyFactory`).

## Subfolders
- `store/` - Audit, property and feature persistence (`EventRepositorySorceressChronicle`, `PropertyStoreSorceressChronicle`, `RelicVaultSorceressChronicle`). Look there for read/write behaviour; they use this package's connection, builder and mapper.

## Gotchas
- `session` is null until `initSession()` runs, and `createKeySpace` and `dropSchema` depend on `getSession()`.
- The `(Cluster)` constructor ignores credentials. They are applied only when the connection builds its own `Cluster`.
- The `(userName, password)` constructor leaves host and port at their defaults (`127.0.0.1:9042`).
- `createKeySpace(name, rf)` overwrites the instance's `keySpace` and `replicationFactor`.
- `dropSchema()` runs `DROP TABLE IF EXISTS` on all three tables. It is destructive.
- `SDF_TIMESTAMP` is a shared static `SimpleDateFormat`, which is not thread-safe.
- The query builder concatenates keyspace and table names into CQL strings. It does not use bound parameters.
- The `KEYSPACE` constant (`DRAGONRIDER`) differs from `DEFAULT_KEYSPACE` (`dragonrider`). Check which one a caller uses.
