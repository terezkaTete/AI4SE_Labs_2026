# test

Test source and resource root for the `dragon-rider-store-sorceress-chronicle` module, under `src/test`. It has no files of its own; all test code and fixtures are in the subfolders.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Test sources root (`src/test/java`). Contains only the `org/` package tree, with the `SorceressChronicle` tests under `org/dragonrider/sorceresschronicle/`. See `java/AGENTS.md` when adding or debugging tests.
- `resources/`: Test fixtures: `dragon-rider.xml`, a sample feature configuration, and `sorceress-chronicle-test-queries.sql`, a manual CQL script. See `resources/AGENTS.md` when changing fixtures or checking what a test loads.

## Gotchas

- The `SorceressChronicle` test classes are annotated `@Ignore`, so they do not run as-is. The embedded server they depend on is marked "KO" in the source.
- The integration tests expect an embedded server on `127.0.0.1:9142` and wait 15000 ms in `@BeforeClass`.
- Two tests load `test-dragonrider-features.xml` and `dragonrider.xml` from the classpath. Neither name matches the file in `resources/`, which is `dragon-rider.xml`. Confirm the expected resources exist before running them.
- `SorceressChronicleTest.java` ends with a commented-out `DragonRider` setup block and is truncated after it.
- `sorceress-chronicle-test-queries.sql` is not runnable as written. It has a hyphenated keyspace name, inconsistent `FEAT_UID`/`UID` columns, a trailing comma in `CREATE TABLE latest_temperatures`, typographic quotes, and a cqlsh-only `CONSISTENCY ALL;` line.
- In `dragon-rider.xml`, the `flipstrategy` class `org.dragon-rider.strategy.el.ExpressionFlipStrategy` contains a hyphen, which is invalid in a Java package name. Check how the loader resolves it.
- Feature `uid` values in `dragon-rider.xml` must stay unique, including those inside `<feature-group>` elements.
