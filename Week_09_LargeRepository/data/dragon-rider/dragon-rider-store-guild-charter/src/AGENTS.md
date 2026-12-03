# src

This folder is the source root of the `dragon-rider-store-guild-charter` Maven module. It holds no files of its own. Production code is under `main/` and JUnit 4 tests with their sample configuration are under `test/`.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Main source root. Contains `java/` with the `org.dragonrider` package and the Commons Configuration 1.x bridge (`org.dragonrider.commonsconf`). Look here for any production code change. Read `main/AGENTS.md` first.
- `test/`: Test source root. Contains `java/` with JUnit 4 tests run against `InMemoryPropertyStore`, and `resources/` with sample config files. Look here when adding or changing tests. Read `test/AGENTS.md` first.

## Gotchas

- Nothing in this folder is compiled or run on its own. Maven picks up `main/` and `test/` through the standard `src/main` and `src/test` layout, so changes belong in the subfolders.
- Module-specific pitfalls are documented in the subfolder files: null backing fields in `PropertyStoreGuildCharter` and `DragonCharter`, prefix matching in `getKeys`/`getProperties`, and copy semantics of `DragonCharter.subset`.
- The test gotcha names `dragonrider-configuration.xml` and `dragonrider-properties.xml`, but the sample files in `test/resources/` are named `dragon-rider-configuration.xml` and `dragon-rider-properties.xml`. Check the expected file names in the test classes before renaming anything.
