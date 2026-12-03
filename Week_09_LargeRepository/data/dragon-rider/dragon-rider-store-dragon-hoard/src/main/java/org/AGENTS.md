# org

This folder is the top-level `org` package directory of the `dragon-rider-store-dragon-hoard` module. It contains no Java classes of its own. All code sits under the `org.dragonrider` package.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Package `org.dragonrider`, the root package of the dragon-rider module. It holds no classes directly and contains only the `dragonhoard` subpackage, which has the DragonHoard database integration. Look here for anything database-related. See `dragonrider/AGENTS.md` for details.

## Gotchas

- Nothing in this folder is instantiated or configured directly. For connection setup, constants, and views, go to `dragonrider/dragonhoard/`.
- Keep new code in subpackages under `org.dragonrider`. The existing code is organized by subpackage, so adding classes at this level has no clear home.
