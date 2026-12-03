# main

Main source tree of `dragon-rider-core`: Java production code and the classpath resources it loads. This folder holds no source or config files itself. Its content lives in the `java/` and `resources/` subfolders.

## Important files

None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java`) with the `org/dragonrider/` package tree and the public entry point `DragonRider`. Read `java/AGENTS.md` first, then the AGENTS.md files down the package tree.
- `resources/`: XSD schemas for the `dragon-rider` XML config (versions 1.2.0 to 1.6) and SQL scripts for the configuration and audit store (`schema-ddl.sql`, `schema-ddl-db2.sql`, `schema-drop.sql`). Look here when writing or validating XML config or creating or dropping tables. Read `resources/AGENTS.md` first.

## Gotchas

- Put Java sources under `java/` and classpath resources under `resources/`. This folder is only the parent of those two source roots.
- Business logic is in the `org.dragonrider` sub-packages (`audit`, `cache`, `conf`, `core`, `store`, `strategy`, `web`, and others), not in this folder. `DragonRider` is under `java/org/dragonrider/`.
- A config XML must match the XSD version it declares. Versions 1.2.0 and 1.3.0 use the `features` root element. Versions 1.4.0 and later use the `dragon-rider` root element.
- `dragon-rider-1.5.xsd` differs from 1.4.0 in its `properties` reference. Check the file before relying on that difference.
- `schema-ddl.sql` and `schema-ddl-db2.sql` are not interchangeable. Pick the one that matches the target database and its table naming.
- `schema-drop.sql` drops only the `DRAGONRIDER_*` tables. It does not drop the DB2 `CONFIGURATION.*` tables.
- Keep the XSD namespace `http://www.dragon-rider.org/schema/dragon-rider` and all table and column names exact wherever code or configs reference them.
