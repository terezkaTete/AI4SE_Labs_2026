# org

This folder is the top-level package root for JUnit test sources under `org` in the dragon-rider Maven project. It contains no test classes or files itself; all tests are in subfolders.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: JUnit test sources for the `org.dragonrider` package. It contains no test classes itself and holds the `test/` subfolder with the security and store tests. Look here to locate the package root, then continue into `dragonrider/test/`. See `dragonrider/AGENTS.md`.

## Gotchas

- This folder has no test classes, so a test failure or missing test is not caused by code here. Start the search in `dragonrider/`.
- Test helpers (`AssertDragonRider`, `TestsDragonRiderConstants`, `PropertyStoreTestSupport`, `RelicVaultTestSupport`, `AbstractCacheManagerJUnitTest`, `EventRepositoryTestSupport`) are in the `dragonrider-test` module, not in this source tree.
- Subfolder tests load `test-dragonrider-features.xml` from the classpath and assert on its fixed contents, so changing that file breaks tests under `dragonrider/test/`.
- Some classes in `dragonrider/test/store/` do not follow the usual naming or annotation conventions and may not run under surefire's default includes. Check `dragonrider/test/AGENTS.md` before assuming a test executes.
