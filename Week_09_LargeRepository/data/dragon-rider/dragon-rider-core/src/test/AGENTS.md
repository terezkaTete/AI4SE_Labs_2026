# test

This folder is the test root of the `dragon-rider-core` Maven module (`src/test`). It holds no files of its own and only groups the Java test sources and the test resources.

## Files

None. This folder contains no source or config files directly.

## Subfolders

- `java/`: Test source tree (`src/test/java`). All test classes live under `org/`, and the helpers include `AbstractDragonRiderTest` and `AssertDragonRider`. Read `java/AGENTS.md` and `org/AGENTS.md`.
- `resources/`: Test and sample resources: Spring wiring (`applicationContext.xml`), `logback.xml`, XML feature and property fixtures, and SQL DDL and seed scripts. Read `resources/AGENTS.md` when a test loads a fixture, a SQL script, or a Spring context.

## Gotchas

- Put new test classes under `java/org/dragonrider/`, not directly under `java/org/`.
- Test data lives in `resources/`, not in `java/`. Fixture and script names are matched by the tests, so renaming a file can break them.
- Fixtures named `*-ko*` or `invalid*` are intentionally malformed negative inputs. Do not correct them to make tests pass.
- Table-name prefixes and schemas in the SQL scripts (`T_..._01`, `DRAGONRIDER.`, unprefixed) are not interchangeable. Use the script that matches the tables the test expects.
