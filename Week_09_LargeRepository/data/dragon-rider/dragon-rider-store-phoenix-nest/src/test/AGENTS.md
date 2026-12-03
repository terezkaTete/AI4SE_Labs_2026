# test

Test sources and test resources for the `dragon-rider-store-phoenix-nest` module. This folder has no files of its own. It contains `java/` (the Java test source root) and `resources/` (XML and logging configuration used by the tests).

## Files

- None directly in this folder.

## Subfolders

- `java/`: Java test source root. Test classes live in the `org/dragonrider/` tree, including `cache/` and `store/` (store integration tests are under `store/it/`). Look here when changing or running test classes. See `java/AGENTS.md`.
- `resources/`: Test configuration: `dragon-rider.xml` (feature toggle definitions), `logback.xml` (logging), and `test-phoenix-nest-applicationContext.xml` (an empty Spring test context). Look here when changing feature definitions, roles, or logging for tests. See `resources/AGENTS.md`.

## Gotchas

- Put test classes under `java/org/dragonrider/...` and test configuration under `resources/`. Do not add files directly to this folder.
- Feature `uid` values in `resources/dragon-rider.xml` are used by tests and by the `ExpressionFlipStrategy` expression `third | second`. Renaming a feature breaks those references.
- The store tests in `java/` delete all properties or features in the configured store and destroy the connection pool in `@After`. Run them only against a disposable PhoenixNest instance.
- Several store tests are disabled with `@Ignore`. Check `java/AGENTS.md` before assuming a test runs.
