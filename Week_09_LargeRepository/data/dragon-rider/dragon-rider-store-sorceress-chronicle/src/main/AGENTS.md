# main

This folder is the `src/main` root of the `dragon-rider-store-sorceress-chronicle` Maven module. It holds no files of its own; the production Java sources and the Cassandra schema script live in the subfolders listed below.

## Files

None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java`) with all packages for this module. Look here for any Java class. Package names follow the directory path below `java/`. Read `java/AGENTS.md` next.
- `resources/`: Holds `ddl-create.-cql.sql`, the Cassandra CQL script that creates the `dragon-rider` keyspace, the `features`, `properties`, and `audit` tables, and sample `audit` rows. Look here for the database schema. Read `resources/AGENTS.md` next.
