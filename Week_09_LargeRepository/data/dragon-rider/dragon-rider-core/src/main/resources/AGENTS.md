# resources

Classpath resources for DragonRider: XML configuration schemas (XSD) for the `dragon-rider` config file and SQL DDL scripts for the JDBC-backed configuration and audit store. Use these files when writing or validating XML configuration, or when creating and dropping the database tables.

## Files

- `dragon-rider-1.2.0.xsd`: Schema for the legacy `features` root element (no `properties`, no `custom-properties`). Targets namespace `http://www.dragon-rider.org/schema/dragon-rider`.
- `dragon-rider-1.3.0.xsd`: Adds `custom-properties` and a top-level `property` element (`propertyType`: attributes `name`, `value`, optional `type`, optional `fixedValues` child). Still uses `features` as root.
- `dragon-rider-1.4.0.xsd`: Introduces the `dragon-rider` root element containing `features` and/or `properties`. Adds optional `description` on `property`. Declares `vc:minVersion="1.1"`.
- `dragon-rider-1.5.xsd`: Same structure as 1.4.0 (`dragon-rider` root, `features`, `properties`). Removes the top-level `property` declaration from the 1.4.0 `properties` ref. Check the file before relying on the difference.
- `dragon-rider-1.6.xsd`: Same structure as 1.5. Feature attributes: `uid` (required), `enable` (required boolean), `description` (optional). Feature children: `security/role@name`, `flipstrategy` (`class` required, `param@name`/`@value`), `custom-properties`.
- `schema-ddl.sql`: Current DDL. Tables `DRAGONRIDER_FEATURES` (PK `FEAT_UID`), `DRAGONRIDER_ROLES` (FK to features, PK `FEAT_UID`+`ROLE_NAME`), `DRAGONRIDER_CUSTOM_PROPERTIES` (FK to features, PK `PROPERTY_ID`+`FEAT_UID`), `DRAGONRIDER_PROPERTIES` (general properties, PK `PROPERTY_ID`), `DRAGONRIDER_AUDIT` (PK `EVT_UUID`+`EVT_TIME`).
- `schema-ddl-db2.sql`: DB2 variant of the DDL under schema `CONFIGURATION`. Differs from `schema-ddl.sql`: table names have no `DRAGONRIDER_` prefix, `ENABLE` is `INTEGER` and `FEATURES`/`PROPERTIES` are the table names, `PROPERTIES` and `CUSTOM_PROPERTIES` have `FEAT_UID` FK columns, and `ROLES` is keyed the same way. Its `EVT_TYPE` is `VARCHAR(100)`, while `schema-ddl.sql` uses `VARCHAR(30)`.
- `schema-drop.sql`: Drops the five `DRAGONRIDER_*` tables from `schema-ddl.sql` in dependency order (AUDIT, PROPERTIES, CUSTOM_PROPERTIES, ROLES, FEATURES). It does not drop the DB2 `CONFIGURATION.*` tables.

## Gotchas

- Schema versions are separate files; a config document must match the XSD version it declares. The 1.2.0 and 1.3.0 schemas use `features` as the root, while 1.4.0 and later use `dragon-rider`.
- `schema-ddl.sql` and `schema-ddl-db2.sql` are not interchangeable. Choose the script that matches the target database and table naming.
- `schema-drop.sql` covers only the non-DB2 tables. Running it does not clean up `CONFIGURATION.*` tables.
- Keep the XSD namespace and table/column names exact when code or configs reference them.
