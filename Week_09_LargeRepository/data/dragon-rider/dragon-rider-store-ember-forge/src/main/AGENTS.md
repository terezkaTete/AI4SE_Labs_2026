# main

Maven source root for the `dragon-rider-store-ember-forge` module. This folder holds no files of its own; the module's production code lives in the `java/` subfolder.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java`) containing the `org/` package tree (`org.dragonrider`). Look here for all production Java code, including EmberForge, cache, and store work. See `java/AGENTS.md` for the package layout and gotchas.

## Gotchas

- Put Java production code under `java/`, not directly in `main/`. Resource files, if any, belong in a sibling `src/main/resources` folder, which is not documented here.
- Read `java/AGENTS.md` and its child AGENTS.md files before changing EmberForge classes, including constructor behavior of `DragonRiderCacheManagerEmberForge`.
