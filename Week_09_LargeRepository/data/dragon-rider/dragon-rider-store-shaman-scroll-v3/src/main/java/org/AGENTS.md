# org

Java source root for the Shaman Scroll v3 store module, under `src/main/java`. This folder holds no classes of its own. All code is under the `dragonrider` package subfolder.

## Files
- None directly in this folder.

## Subfolders
- `dragonrider/`: the `org.dragonrider` package root. It has no sources of its own. The MongoDB backend is in `dragonrider/mongo/`, which contains `ShamanScrollConstants`, `mapper/`, and `store/`. Look here for any package-level navigation. See `dragonrider/AGENTS.md`.

## Gotchas
- Package names map to directories. Classes in `org.dragonrider.mongo` belong in `org/dragonrider/mongo/` under `src/main/java`. Keep the directory path matching the `package` declaration, because this module's layout depends on it.
- Nothing at this level is instantiated or wired. Runtime behavior and configuration live in the subfolders.
- Changing the values in `ShamanScrollConstants` (in `dragonrider/mongo/`) changes the MongoDB database, collection, and document field names that the store reads and writes. See `dragonrider/AGENTS.md` for details.
