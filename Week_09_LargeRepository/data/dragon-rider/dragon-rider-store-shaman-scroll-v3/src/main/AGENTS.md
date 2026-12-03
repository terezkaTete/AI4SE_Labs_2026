# main

This is the Maven `src/main` folder of the `dragon-rider-store-shaman-scroll-v3` module. It contains no files directly; the production Java sources are under `java/`.

## Files

- None directly in this folder.

## Subfolders

- `java/`: the Java source root (`src/main/java`) with the `org.dragonrider` package tree, including the MongoDB backend in `org/dragonrider/mongo/`. Look here for any class in this module. See `java/AGENTS.md`, and `java/org/AGENTS.md` for the package layout.

## Gotchas

- Nothing in this folder is compiled or wired by itself. Classes go under `java/` in directories that match their package names (for example, `org.dragonrider.mongo` lives in `java/org/dragonrider/mongo/`).
- Changing the values in `ShamanScrollConstants` (in `java/org/dragonrider/mongo/`) changes the MongoDB database, collection, and document field names that the store reads and writes. See `java/org/dragonrider/AGENTS.md` for details.
