# test

This folder is the top of the test tree for the `dragon-rider-store-willow-ledger` module. It has no files of its own. Its two subfolders hold the Java test sources and the test resources.

## Files

None directly in this folder.

## Subfolders

- `java/`: Root of the test source tree. Contains no classes itself and holds only the `org/` package subtree, which contains `org/dragonrider/` tests. Read `java/AGENTS.md` before adding or locating Java tests.
- `resources/`: Test resources for the module. Contains the Spring XML test context `applicationContext-jdbc-test.xml` and SQL scripts that create and seed the feature-flag and property tables. Read `resources/AGENTS.md` when changing test configuration or test data.

## Gotchas

- Put Java test classes under `java/org/dragonrider/...` in the subfolder that matches their package, not in this folder.
- Put test configuration and SQL fixtures under `resources/`, not here.
- Store tests use JUnit 4. Their setup and known inconsistencies are described in `java/org/dragonrider/test/store/AGENTS.md`.
- The `resources/` context loads `schema-ddl.sql` and `ff-store.sql` from the classpath. `schema-ddl.sql` is not in `resources/`, so the schema must come from elsewhere on the classpath.
