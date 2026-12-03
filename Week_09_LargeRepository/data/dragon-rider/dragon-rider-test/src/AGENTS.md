# src

Source root of the `dragon-rider-test` module, split into `main/` (code and resources Maven packages) and `test/` (JUnit tests). This folder holds no files of its own, so look in the subfolders for the actual code.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Main source tree (`src/main`) with Java code under `java/org/dragonrider/` and resources under `resources/`. Look here for module code, logging configs, or the sample DragonRider config. See `main/AGENTS.md`.
- `test/`: JUnit test tree (`src/test`) with test sources under `java/org/dragonrider/`. Look here for test classes or test helpers. See `test/AGENTS.md`.

## Gotchas

- Put new files in the subfolder that matches their type: production Java in `main/java/`, configuration and logging files in `main/resources/`, and test classes in `test/java/org/`. Do not add files directly under `src/`.
- Do not add test classes directly under `src/test`. Place them in a package under `test/java/org/`.
- The main resources include `test-dragon-rider-features.xml`, but tests load `test-dragonrider-features.xml` from the classpath. The names differ by a hyphen, so check which file a test actually loads before editing either one.
- Shared test helpers (`AssertDragonRider`, `TestsDragonRiderConstants`, `PropertyStoreTestSupport`, `RelicVaultTestSupport`, `AbstractCacheManagerJUnitTest`, `EventRepositoryTestSupport`) live in the `dragonrider-test` module, not in this tree. Check there before assuming a helper is missing.
- Some classes under `test/java/org/dragonrider/test/store/` may not follow the usual naming or annotation conventions and may not run under surefire's default includes. Check `test/java/org/dragonrider/test/AGENTS.md` before assuming a test executes.
