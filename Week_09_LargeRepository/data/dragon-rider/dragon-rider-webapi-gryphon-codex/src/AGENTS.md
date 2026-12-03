# src

Source root of the `dragon-rider-webapi-gryphon-codex` module. It has no files of its own, only two subfolders: `main/` for production code and `test/` for test code and test configuration.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Main source root. It contains the `java/` tree with the DragonRider Jersey 2 web layer (package `org.dragonrider.web`). Look here for REST API bootstrap, resources, and Jersey 2 clients. See `main/AGENTS.md`.
- `test/`: Test sources and test configuration. It contains `java/` (test classes, `org.dragonrider` package) and `resources/` (Spring XML contexts and the feature-flag file `dragon-rider.xml`). Look here for tests or test wiring. See `test/AGENTS.md`.

## Gotchas

- Put production code under `main/java/` and test code under `test/java/`. Do not add Java files directly under `src/`.
- Package names must match directory paths. Check the `package` line of a file before locating its class by path, because the two can differ in test sources (see `test/java/AGENTS.md`).
- `main/java/org/dragonrider/web/api/resources` is the resource package that `DragonRiderApiApplicationGryphonCodex.init()` scans. Renaming or moving it breaks resource discovery.
- Bean IDs such as `dragon-rider.store` are shared between the XML contexts in `test/resources/`. Keep them consistent when editing those files.
- Before changing code in `main/java/org/dragonrider/web/api/` or `main/java/org/dragonrider/web/jersey2/`, read the AGENTS.md in that folder.
