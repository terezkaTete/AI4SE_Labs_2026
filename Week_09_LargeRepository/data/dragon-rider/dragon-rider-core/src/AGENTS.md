# src

Source root of `dragon-rider-core`, split into production code (`main/`) and tests (`test/`). This folder holds no files of its own. All code and resources are in the subfolders.

## Subfolders

- `main/`: Production code. `java/` has the `org.dragonrider` packages and the `DragonRider` entry point. `resources/` has the XSD schemas for the `dragon-rider` XML config and the SQL DDL and drop scripts. Read `main/AGENTS.md` first.
- `test/`: Test code and resources. `java/` has the test classes and helpers such as `AbstractDragonRiderTest` and `AssertDragonRider`. `resources/` has the Spring context, `logback.xml`, XML and property fixtures, and SQL scripts. Read `test/AGENTS.md` first.

## Gotchas

- Put production Java under `main/java/` and production resources under `main/resources/`. Put test Java under `test/java/org/dragonrider/`, not directly under `test/java/org/`.
- Test fixtures and SQL scripts belong in `test/resources/`, not `test/java/`. Tests match fixture and script names, so renaming a file can break them.
- Fixtures named `*-ko*` or `invalid*` are intentionally malformed negative inputs. Do not "fix" them to make tests pass.
- A config XML must match the XSD version it declares. Versions 1.2.0 and 1.3.0 use the `features` root element. Versions 1.4.0 and later use `dragon-rider`.
- `schema-ddl.sql` and `schema-ddl-db2.sql` are not interchangeable. Choose the one that matches the target database and table naming. Table-name prefixes and schemas in the test SQL scripts also differ, so use the script that matches the tables a test expects.
- `schema-drop.sql` drops only the `DRAGONRIDER_*` tables. It does not drop the DB2 `CONFIGURATION.*` tables.
- Keep the XSD namespace `http://www.dragon-rider.org/schema/dragon-rider` and all table and column names exact wherever code or config references them.
