# java

This is the Java source root (`src/main/java`) of the `dragon-rider-store-dragon-hoard` module. It holds no classes directly; all code lives in package directories below it.

## Files

- None directly in this folder.

## Subfolders

- `org/`: The `org` package directory. It contains no classes and leads to `org.dragonrider`, the root package of the module. Look here to navigate to the DragonHoard database code. See `org/AGENTS.md`.

## Gotchas

- Maven compiles from this directory, so each class's package must match its directory path under `src/main/java` (for example, `org.dragonrider.dragonhoard` maps to `org/dragonrider/dragonhoard/`).
- Don't add classes at this level or under `org/`. Put new code in a subpackage under `org.dragonrider`, where the existing code is organized.
- For database connection setup, constants, and views, go to `org/dragonrider/dragonhoard/` and read its AGENTS.md.
