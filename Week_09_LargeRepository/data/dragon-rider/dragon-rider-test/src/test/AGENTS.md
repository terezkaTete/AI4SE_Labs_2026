# test

Test tree for the `dragon-rider-test` module. This folder holds no files of its own; the JUnit sources are under `java/`.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Java source root for the module's JUnit tests, package `org.dragonrider`. Look here for any test class or test helper. See `java/AGENTS.md`.

## Gotchas

- Do not add test classes directly under `src/test`. Put them in a package under `java/org/`.
- Shared helpers (`AssertDragonRider`, `TestsDragonRiderConstants`, `PropertyStoreTestSupport`, `RelicVaultTestSupport`, `AbstractCacheManagerJUnitTest`, `EventRepositoryTestSupport`) live in the `dragonrider-test` module, not in this tree. Check there before assuming a helper is missing.
- Tests under `java/org/dragonrider/test/` load `test-dragonrider-features.xml` from the classpath and assert on its fixed contents. Changing that file breaks them.
- Some classes in `java/org/dragonrider/test/store/` may not follow the usual naming or annotation conventions and may not run under surefire's default includes. Check `java/org/dragonrider/test/AGENTS.md` before assuming a test executes.
