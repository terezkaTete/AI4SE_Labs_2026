# src

Source root of the `dragon-rider-store-dragon-hoard` module, split into production code (`main/`) and test code and fixtures (`test/`). This folder has no files of its own, so work happens in the subfolders.

## Subfolders

- `main/`: Production code. The Java source root is `main/java/` (package `org.dragonrider`), which holds the DragonHoard database and relic vault code. See `main/AGENTS.md`.
- `test/`: Tests and fixtures. `test/java/` is the Java test tree, and `test/resources/` holds fixtures such as `dragon-rider.xml`, which is validated against `dragon-rider-1.2.0.xsd`. See `test/AGENTS.md`.

## Gotchas

- Production Java goes under `main/java/` and test Java under `test/java/`. Package names must match their directory paths.
- The DragonHoard store tests under `test/java/org/dragonrider/dragonhoard/store/` are disabled. `PropertyStoreDragonHoardTest` has a class-level `@Ignore`, and the setup in the other two store test classes is inside block comments. Re-enabling them needs Testcontainers imports and a `dragonhoard:latest` container on port `5984`, with `DRAGONHOARD_USER` and `DRAGONHOARD_PASSWORD` set to `dragonrider`.
- Running tests under `test/java/` gives no signal about the DragonHoard stores, because no active test classes are reachable from there.
