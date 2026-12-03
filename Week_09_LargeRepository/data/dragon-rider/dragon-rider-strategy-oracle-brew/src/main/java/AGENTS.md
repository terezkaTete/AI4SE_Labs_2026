# java

Main Java source root of the `dragon-rider-strategy-oracle-brew` module (`src/main/java`). It contains no source files directly. All code lives in the `org/` package tree.

## Files

- None directly in this folder.

## Subfolders

- **org/**: Top-level package folder with no classes of its own. It leads to the `org/dragonrider` package tree. See `org/AGENTS.md`.

## Gotchas

- The OracleBrew service is a global static singleton. The first initialization wins, so configuration passed to later constructors or `init` calls is ignored. See `org/AGENTS.md` and `dragonrider/oraclebrew/AGENTS.md` for the configuration keys.
