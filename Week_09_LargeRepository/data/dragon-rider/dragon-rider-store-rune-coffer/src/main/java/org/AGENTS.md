# org

This folder is the top-level `org` directory of the `dragon-rider-store-rune-coffer` module's source tree (`src/main/java/org`). It contains no Java files of its own. Its only child, `dragonrider/`, holds the `org.dragonrider` package.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: the root package `org.dragonrider` with the runecoffer store implementation. Look here for all classes, including the `cache` and `store` subpackages. Read `dragonrider/AGENTS.md` before editing.

## Gotchas

- This folder has no classes, annotations, or config keys, so nothing in it is instantiated or configured directly. Start in `dragonrider/` for any behavior.
- Java package names map to folders here, so `org.dragonrider.cache` is at `org/dragonrider/cache/` under this folder.
- Classes from `org.dragonrider.core`, `org.dragonrider.property`, `org.dragonrider.exception`, and `org.dragonrider.utils` are not under this folder. Check the other modules when tracing them.
- Store and cache thread-safety, instantiation rules, and the `DragonRiderRuneCofferManager` no-arg constructor pitfall are described in `dragonrider/AGENTS.md`.
