# java

This folder is the Java source root (`src/main/java`) of `dragon-rider-core`. It contains no source files itself. All code sits under the `org/` package tree, which leads to the `org.dragonrider` root package.

## Important files

None directly in this folder.

## Subfolders

- `org/`: Package path `org/` down to `dragonrider/`, the root package with the public API class `DragonRider`. Look here to find the package tree. Read `org/AGENTS.md`, then `org/dragonrider/AGENTS.md`.

## Gotchas

- Java package directories mirror the package names. The `org/dragonrider/` path corresponds to package `org.dragonrider`.
- The main entry point `DragonRider` is not in this folder. Go to `org/dragonrider/`.
- Behavior lives in the `dragonrider` sub-packages (`audit`, `cache`, `conf`, `core`, `store`, `strategy`, `web`, and others). Read their AGENTS.md files before changing behavior.
