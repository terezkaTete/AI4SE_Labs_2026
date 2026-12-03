# java

This folder is the Java source root for the `dragon-rider-test` module's JUnit tests. It has no test classes of its own; all test sources live under the `org/` package tree.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Package root for the test sources (`org.dragonrider`). It has no test classes itself. Continue into `org/dragonrider/` and then `org/dragonrider/test/`. See `org/AGENTS.md`.

## Gotchas

- Put new test classes in a package under `org/` rather than directly in this folder.
- Per `org/AGENTS.md`, the shared test helpers (`AssertDragonRider`, `TestsDragonRiderConstants`, `PropertyStoreTestSupport`, `RelicVaultTestSupport`, `AbstractCacheManagerJUnitTest`, `EventRepositoryTestSupport`) live in the `dragonrider-test` module, not in this source tree. Look there before assuming a helper is missing.
- Subfolder tests load `test-dragonrider-features.xml` from the classpath and assert on its fixed contents. Changing that file breaks tests under `org/dragonrider/test/`.
- Some classes in `org/dragonrider/test/store/` do not follow the usual naming or annotation conventions and may not run under surefire's default includes. Check `org/dragonrider/test/AGENTS.md` before assuming a test executes.
