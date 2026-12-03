# main

This folder is the Maven `src/main` directory of the `dragon-rider-store-rune-coffer` module, which holds the module's production sources. It contains no files directly. The Java source root is the `java/` subfolder.

## Files

- None directly in this folder.

## Subfolders

- `java/`: the Java source root (`src/main/java`). It contains no Java files directly. All code sits under `org/`, which holds the `org.dragonrider` runecoffer store implementation. Read `java/AGENTS.md` first, then the `org/` and `org/dragonrider/` AGENTS.md files before editing any class.

## Gotchas

- Do not look for Java classes in this folder. Every class lives under `java/org/`.
- Java package names map to folder paths under `java/`. For example, `org.dragonrider.cache` is at `java/org/dragonrider/cache/`.
- The packages `org.dragonrider.core`, `org.dragonrider.property`, `org.dragonrider.exception`, and `org.dragonrider.utils` are not under this folder's tree. Find them in the other modules when tracing these packages.
- Thread-safety, instantiation rules, and the `DragonRiderRuneCofferManager` no-arg constructor pitfall are documented in `java/org/dragonrider/AGENTS.md`, not here.
