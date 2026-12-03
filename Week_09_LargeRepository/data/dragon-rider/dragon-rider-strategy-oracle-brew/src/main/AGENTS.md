# main

Production source tree of the `dragon-rider-strategy-oracle-brew` module, following the standard Maven `src/main` layout. This folder holds no files of its own. All Java code is in the `java/` subfolder.

## Files

- None directly in this folder.

## Subfolders

- **java/**: Main Java source root (`src/main/java`). It contains no source files directly. All code lives under `org/dragonrider`. Look here for any production Java class. See `java/AGENTS.md`.

## Gotchas

- Do not add code directly to `src/main`. Place Java sources under `java/`, in the `org/dragonrider` package tree.
- The OracleBrew service is a global static singleton. The first initialization wins, and configuration passed to later constructors or `init` calls is ignored. When debugging configuration, check the first initialization. See `java/AGENTS.md`, `java/org/AGENTS.md`, and `java/org/dragonrider/oraclebrew/AGENTS.md` for the configuration keys.
