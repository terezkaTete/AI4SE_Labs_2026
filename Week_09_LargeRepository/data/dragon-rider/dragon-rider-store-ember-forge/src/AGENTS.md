# src

Source root for the `dragon-rider-store-ember-forge` module, split into production code (`main/`) and tests (`test/`). This folder has no files of its own. Work in the subfolders.

## Important files

- None directly in this folder.

## Subfolders

- `main/`: Maven main source root. Production code is in `main/java/` (`org.dragonrider`), including the EmberForge, cache, and store classes. Look here for any production change. See `main/AGENTS.md`.
- `test/`: Maven test source root. Test code is in `test/java/`, with EmberForge-backed tests under `dragonrider/emberforge/` and store tests (`PropertyStoreEmberForge`, `RelicVaultEmberForge`) under `dragonrider/store/`. Look here for test changes. See `test/AGENTS.md`.

## Gotchas

- Put production Java code under `main/java/` and test code under `test/java/`. Neither belongs directly in `src/`.
- Read `main/java/AGENTS.md` and its child AGENTS.md files before changing EmberForge classes. The constructor behavior of `DragonRiderCacheManagerEmberForge` is noted there.
- Read `test/java/org/dragonrider/AGENTS.md` before changing tests under `dragonrider/`.
- Test classes under `emberforge/` start and stop their own `EmberForge` instance in `@BeforeClass` and `@AfterClass`. A startup failure fails the whole class.
- Check the license header and Javadoc of a test class before moving it, since they may not match the code under test.
