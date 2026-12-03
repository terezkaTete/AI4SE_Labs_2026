# rowmapper

Spring JDBC `RowMapper` implementations that convert a `ResultSet` row into POJOs for the willow ledger store. The package-level Javadoc describes these classes as marshalling `ResultSet` rows into POJOs.

## Files

- **CustomPropertyRowMapper.java**: `RowMapper<Property<?>>`, extends `JdbcPropertyMapper`. `mapRow` delegates to `super.map(rs)`. Its Javadoc refers to `EstateScroll`, but the code maps to `Property<?>`.
- **EventRowMapper.java**: `RowMapper<Event>`, extends `JdbcEventMapper`. `mapRow` delegates to `mapEvent(rs)`. Uses `org.dragonrider.audit.Event`.
- **FeatureRowMapper.java**: `RowMapper<Feature>`, no superclass. `mapRow` reads columns `COL_FEAT_UID`, `COL_FEAT_ENABLE` (enabled when `> 0`), `COL_FEAT_DESCRIPTION`, `COL_FEAT_GROUPNAME`, `COL_FEAT_STRATEGY`, and `COL_FEAT_EXPRESSION`. When `COL_FEAT_STRATEGY` is non-empty, it builds a `ToggleDoctrine` via `MappingUtil.instanceToggleDoctrine(uid, strategy, initParams)`, with init params from `MappingUtil.toMap(expression)`. Constants come from `org.dragonrider.store.JdbcStoreConstants`.
- **HitCountRowMapper.java**: `RowMapper<HitCountDto>`. Constructor `HitCountRowMapper(String col)` sets the column read as the key. `mapRow` returns `new HitCountDto(rs.getString(col), new MutableHitCount(rs.getInt("NB")))`. The count column name `NB` is hard-coded.
- **RoleRowMapper.java**: `RowMapper<Integer>` that accumulates state. `mapRow` groups `COL_ROLE_ROLENAME` values by `COL_ROLE_FEATID` into a map and returns `rowNum`. Read the result with `getRoles()`, which returns `Map<String, Set<String>>`.
- **package-info.java**: package Javadoc and `@version 1.3`.

## Gotchas

- **Stateful mapper**: `RoleRowMapper` keeps its `roles` map across calls. Reuse of one instance across queries accumulates data. Create a new instance per query, and read `getRoles()` after the query completes.
- **Not thread-safe**: `RoleRowMapper` uses a plain `HashMap` and `HashSet`. Do not share it across threads.
- **Feature strategy is optional**: `FeatureRowMapper` only sets a toggle doctrine when the strategy column is non-null and non-empty.
- **Hard-coded column**: `HitCountRowMapper` always reads `"NB"` for the count, regardless of the constructor argument.
- **Column name dependencies**: mappers depend on `JdbcStoreConstants` names and on the SQL aliases in the queries. A renamed column breaks mapping at runtime, not at compile time.
- **Inheritance-based mapping**: `CustomPropertyRowMapper`, `EventRowMapper`, and their parent classes (`JdbcPropertyMapper`, `JdbcEventMapper`) live outside this folder. Look there when debugging their mapping logic.
