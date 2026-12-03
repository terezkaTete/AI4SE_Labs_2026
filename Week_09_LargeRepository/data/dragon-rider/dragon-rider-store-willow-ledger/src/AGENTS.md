# src

Source root of the `dragon-rider-store-willow-ledger` module. It splits production code (`main/`) from test code and test resources (`test/`). Read the AGENTS.md in the subfolder that matches your task.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Maven `src/main` tree. Contains only the `java/` source root with the `org.dragonrider.willowledger` code. Read `main/AGENTS.md` and `main/java/AGENTS.md` when changing production code.
- `test/`: Maven `src/test` tree. Contains the `java/` test sources and `resources/` test configuration and SQL fixtures. Read `test/AGENTS.md` when adding or fixing tests.

## Configuration and instantiation

- No configuration keys or property files are defined at this level.
- Production classes under `main/java/org/` are loaded by the package-scanning runtime. The store beans need a `DataSource`; wiring is described in `main/java/org/AGENTS.md`.
- Test configuration is the Spring XML context `test/resources/applicationContext-jdbc-test.xml`.

## Gotchas

- Keep production classes under `main/java/` and test classes under `test/java/`. Do not mix them.
- Keep test configuration and SQL fixtures under `test/resources/`.
- Store tests use JUnit 4. Their setup and known inconsistencies are in `test/java/org/dragonrider/test/store/AGENTS.md`.
- The test context loads `schema-ddl.sql` and `ff-store.sql` from the classpath. `schema-ddl.sql` is not in `test/resources/`, so the schema must come from another classpath location.
- `main/java/AGENTS.md` lists production pitfalls, including the `AuditLedger.getEventByUUID` timestamp argument being unused and the `CustodyLedger.updateProperty` statements running without `@Transactional`.
