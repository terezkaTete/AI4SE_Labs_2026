# org

This folder is the top-level Java package directory for `dragon-rider-core`. It holds no source files of its own and only leads to the `dragonrider` root package, which contains the public API.

## Important files

None directly in this folder.

## Subfolders

- `dragonrider/`: Root package of `dragonrider-core`. Contains `DragonRider`, the public entry point for feature toggles and properties, and its sub-packages. Look here for any code change. Read `dragonrider/AGENTS.md` first.

## Gotchas

- Start in `dragonrider/`. The main API class `DragonRider` is there, not in this folder.
- The `dragonrider` sub-packages (`audit`, `cache`, `conf`, `core`, `store`, `strategy`, `web`, and others) hold the implementations. Read their AGENTS.md files before changing behavior.
- Reading only this file and `dragonrider/AGENTS.md` is enough to find the entry point. Deeper package details are in the AGENTS.md files of their own folders.
