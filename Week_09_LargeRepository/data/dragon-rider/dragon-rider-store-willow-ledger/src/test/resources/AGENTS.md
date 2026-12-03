# resources

Test resources for the `dragon-rider-store-willow-ledger` module. It holds a Spring XML test context that wires an embedded HSQL datasource to `TreasuryLedger`, plus SQL scripts that create and seed feature-flag and property tables.

## Files

- `applicationContext-jdbc-test.xml`: Spring test context.
  - Bean `dragon-rider` (`org.dragon-rider.DragonRider`) sets property `relic-vault` to `dbStore`.
  - Bean `dbStore` (`org.dragon-rider.willow-ledger.store.TreasuryLedger`) gets `dataSource` from `ff.jdbc.datasource`.
  - `<tx:annotation-driven transaction-manager="transactionManager"/>` enables `@Transactional`.
  - `transactionManager` is a `DataSourceTransactionManager` on `ff.jdbc.datasource`.
  - `<jdbc:embedded-database id="ff.jdbc.datasource" type="HSQL">` runs `classpath:schema-ddl.sql`, then `classpath:ff-store.sql`.
- `ddl-prefix-schema.sql`: `CREATE TABLE` script for the `_01`-suffixed tables.
  - `T_DRAGONRIDER_FEATURES_01` (PK `FEAT_UID`; `ENABLE`, `STRATEGY`, `EXPRESSION`, `GROUPNAME`, and others).
  - `T_DRAGONRIDER_ROLES_01` (PK `FEAT_UID`, `ROLE_NAME`; FK to features).
  - `T_DRAGONRIDER_CUSTOM_PROPERTIES_01` (PK `PROPERTY_ID`, `FEAT_UID`; FK to features).
  - `T_DRAGONRIDER_PROPERTIES_01` (PK `PROPERTY_ID`).
  - `T_DRAGONRIDER_AUDIT_01` (audit events; comment refers to `SettlementLedger`).
- `ddl-prefix-data.sql`: seed `INSERT`s for the `_01` tables. Features `AwesomeFeature`, `first`, `second`, `third`, `forth`. General properties `a`, `b`, `c`, `d`, `e`, `g`.
- `ff-store.sql`: the same seed data for unprefixed tables (`DRAGONRIDER_FEATURES`, `DRAGONRIDER_ROLES`, `DRAGONRIDER_CUSTOM_PROPERTIES`, `DRAGONRIDER_PROPERTIES`). Loaded by `applicationContext-jdbc-test.xml`.
- `schemanamed-ff-store.sql`: same seed data with a `DRAGONRIDER.` schema qualifier. Not referenced by the XML in this folder.

## Gotchas

- The XML runs `schema-ddl.sql` before `ff-store.sql`. That file is not in this folder, and nothing here creates the unprefixed `DRAGONRIDER_*` tables that `ff-store.sql` inserts into. The `_01` DDL in this folder does not match those names, so the script must come from elsewhere on the classpath.
- `ff-store.sql` and `schemanamed-ff-store.sql` seed the same rows. Use only one, and only against a schema that matches it.
- `ddl-prefix-data.sql` and `ddl-prefix-schema.sql` are not referenced by the XML in this folder. They are only loaded if another config or test uses them.
- Seed data has test-only values, such as feature `forth` with `STRATEGY` `org.dragon-rider.strategy.el.ExpressionFlipStrategy` and `EXPRESSION` `expression=third|second`.
- Several scripts end statements with `;;`. Some JDBC script runners may reject this.
- Property values are stored as strings in `CURRENTVALUE`, and `FIXEDVALUES` is a comma-separated list. `CLAZZ` holds the property implementation class name.
