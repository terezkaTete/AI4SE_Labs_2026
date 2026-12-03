# src

`src` is the source root of the `dragon-rider-citadel-watch` module. It separates production code (`main/`) from test code and test resources (`test/`). This folder has no files of its own, so work happens in the subfolders.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production source. All CITADELWATCH Java code is under `main/java/org/dragonrider/citadelwatch/`. Read `main/AGENTS.md` and `main/java/AGENTS.md` for any production class.
- `test/`: Test source root. Holds JUnit 4 and Spring tests under `test/java/` and test configuration under `test/resources/`. Read `test/AGENTS.md` before running or changing tests.

## Gotchas

- Start debugging production behavior in `main/java/org/dragonrider/citadelwatch/`. The `org/` and `org/dragonrider/` levels have no behavior of their own.
- `DragonRider` is referenced from `org.dragonrider`, but no source file for it exists in the `org/` or `org/dragonrider/` levels.
- Per the notes in `main/AGENTS.md`, `RelicVaultMBeanSpring.internalStore` is never assigned, so its operations throw `NullPointerException`. Read `org/dragonrider/citadelwatch/AGENTS.md` before debugging them.
- Package names differ between `test/java/` and `test/resources/`. The Java tree uses `org.dragonrider...`, while the XML uses `org.dragon-rider...`. Hyphens are invalid in Java package names, so verify actual names before editing.
- The Spring test context filename differs between docs and disk. `test/java/AGENTS.md` names `applicationContext-dragonrider-citadelwatch-test.xml`, but `test/resources/` contains `applicationContext-dragon-rider-citadel-watch-test.xml`. Confirm which file the tests load.
- Both `test/java/` and `test/resources/` must be on the test classpath, or the test configuration fails to load.
- Run tests from the package folder that owns them, not from `src/` or `test/`.
