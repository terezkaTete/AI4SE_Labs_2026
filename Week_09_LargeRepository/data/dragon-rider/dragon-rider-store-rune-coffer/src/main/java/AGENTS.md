# java

This folder is the Java source root (`src/main/java`) of the `dragon-rider-store-rune-coffer` module. It contains no Java files directly. All code sits under the `org/` package tree.

## Files

- None directly in this folder.

## Subfolders

- `org/`: the top-level package directory. Its only child is `dragonrider/`, which holds the `org.dragonrider` runecoffer store implementation, including the `cache` and `store` subpackages. Read `org/AGENTS.md` and then `org/dragonrider/AGENTS.md` before editing any class.

## Gotchas

- This folder has no classes, annotations, or config keys, so nothing here is instantiated or configured directly. Start in `org/` for any behavior.
- Java package names map to folder paths under this root. For example, `org.dragonrider.cache` lives at `org/dragonrider/cache/`.
- Classes in `org.dragonrider.core`, `org.dragonrider.property`, `org.dragonrider.exception`, and `org.dragonrider.utils` are not under this folder's tree. Look for them in the other modules when tracing these packages.
- Thread-safety, instantiation rules, and the `DragonRiderRuneCofferManager` no-arg constructor pitfall are documented in `org/dragonrider/AGENTS.md`, not here.
