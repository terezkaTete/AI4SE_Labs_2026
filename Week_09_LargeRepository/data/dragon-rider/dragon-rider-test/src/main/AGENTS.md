# main

Main source tree of the `dragon-rider-test` module (`src/main`). It holds no files of its own and only groups the Java sources and resources that Maven compiles and packages for this module.

## Files

None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java`) with all module code under `org/dragonrider/`, including shared test helpers in `org/dragonrider/test/`. Look here for any Java class. See `java/AGENTS.md`.
- `resources/`: Logback logging configs (`logback-test.xml`, `logback.xml`) and the sample DragonRider config `test-dragon-rider-features.xml`. Look here for logging levels or test configuration data. See `resources/AGENTS.md`.

## Gotchas

- Put new files in the matching subfolder, not here. Java goes under `java/`, and configuration or logging files go under `resources/`.
- Gotchas specific to the Java packages and the XML/Logback files are documented in `java/AGENTS.md` and `resources/AGENTS.md`.
