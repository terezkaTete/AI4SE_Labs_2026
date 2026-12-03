# src

This folder is the source root of the `dragon-rider-store-sorceress-chronicle` Maven module. It has no files of its own. Production code, test code, and resources are split between `main/` and `test/`, which follow the standard Maven layout.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production code root (`src/main`). Holds the `java/` source tree with the module's packages and `resources/` with `ddl-create.-cql.sql`, the Cassandra script that creates the `dragon-rider` keyspace, the `features`, `properties`, and `audit` tables, and sample `audit` rows. Read `main/AGENTS.md` for the layout, then `main/java/AGENTS.md` for classes or `main/resources/AGENTS.md` for the schema.
- `test/`: Test code and fixtures root (`src/test`). Holds `java/` with the `SorceressChronicle` tests under `org/dragonrider/sorceresschronicle/` and `resources/` with `dragon-rider.xml`, a sample feature configuration, and `sorceress-chronicle-test-queries.sql`, a manual CQL script. Read `test/AGENTS.md` first, especially its Gotchas section, before running or changing tests or fixtures.

## Gotchas

- The `src` folder has no code of its own, so there is nothing to configure here. Look in the subfolder AGENTS.md files for the details.
- Test-related pitfalls are listed in `test/AGENTS.md`. They include `@Ignore` on the `SorceressChronicle` test classes and the expected embedded server on `127.0.0.1:9142`.
- Schema changes belong in `main/resources/`. Test fixtures belong in `test/resources/`. The two sets of SQL and XML files are not interchangeable.
