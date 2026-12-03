# java

Java source root for the Shaman Scroll v3 store module (`src/main/java`). No classes are declared directly in this folder. All sources live in the package tree under `org/`.

## Files

- None directly in this folder.

## Subfolders

- `org/`: the source tree for the `org.dragonrider` package, including the MongoDB backend in `org/dragonrider/mongo/`. Look here for any class in this module. See `org/AGENTS.md` for the package layout.

## Gotchas

- Package names map to directories. A class declared as `package org.dragonrider.mongo;` must be in `org/dragonrider/mongo/` under this folder, and the module's layout depends on that match.
- Nothing at this level is instantiated or wired. Runtime behavior and configuration are in the subfolders.
- Changing the values in `ShamanScrollConstants` (in `org/dragonrider/mongo/`) changes the MongoDB database, collection, and document field names that the store reads and writes. See `org/AGENTS.md` and `org/dragonrider/AGENTS.md` for details.
