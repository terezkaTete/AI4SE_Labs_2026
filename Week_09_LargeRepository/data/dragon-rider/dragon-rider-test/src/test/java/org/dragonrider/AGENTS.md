# dragonrider

This folder is the root of the JUnit test sources for the `org.dragonrider` package in the dragon-rider Maven project. It contains no test classes itself; all tests live in subfolders.

## Files

- None directly in this folder.

## Subfolders

- `test/`: JUnit test sources for the `org.dragonrider.test` package, grouped into `security/` (authorisation and assertion helpers) and `store/` (property store, relic vault and cache tests). Look here for any feature, store, or security test. See `test/AGENTS.md`.

## Dependencies

- Test helpers used by the subfolders (`AssertDragonRider`, `TestsDragonRiderConstants`, `PropertyStoreTestSupport`, `RelicVaultTestSupport`, `AbstractCacheManagerJUnitTest`, `EventRepositoryTestSupport`) are in the `dragonrider-test` module, not in this folder.

## Gotchas

- The subfolder tests load `test-dragonrider-features.xml` from the classpath. Their assertions depend on its fixed contents, so changing that file breaks tests under `test/`.
- Some test-related classes in `test/store/` do not follow the usual naming or annotation conventions, so they may not run under surefire's default includes or at all. Check `test/AGENTS.md` before assuming a test class executes.
