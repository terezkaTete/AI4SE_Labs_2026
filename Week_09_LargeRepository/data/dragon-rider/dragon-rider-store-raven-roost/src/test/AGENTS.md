# test

This folder holds the test sources and test fixtures for the `dragon-rider-store-raven-roost` module. Java test code lives under `java/`, and XML configuration fixtures live under `resources/`.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Root of the Java test-source tree. Tests are in `java/org/dragonrider/` and its subfolders. See `java/AGENTS.md`.
- `resources/`: Test configuration fixtures: DragonRider feature and property XML, a Raven Roost cache config, and a Terracotta server config. Look here when a test needs a fixture or config file. See `resources/AGENTS.md`.

## Gotchas

- Add Java test classes under `java/org/dragonrider/`, not directly under `java/` or `org/`.
- Add config fixtures under `resources/`, not in the Java tree.
- The Terracotta ports in `resources/tc-config.xml` are fixed (9510, 9520, 9540). Running tests in parallel on one machine can cause port conflicts.
- Some features and properties are duplicated across fixtures (for example, `dragon-rider.xml` and `test-raven-roostProvider.xml`). Update every copy when changing one. See `resources/AGENTS.md` for other fixture-specific pitfalls.
