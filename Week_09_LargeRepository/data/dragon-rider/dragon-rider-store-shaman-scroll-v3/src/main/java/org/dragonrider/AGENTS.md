# dragonrider

This folder is the `org.dragonrider` package root of the Shaman Scroll v3 store module. It has no Java sources directly in it; the implementation lives in the `mongo/` subfolder.

## Files
- None directly in this folder. Java sources for the package are under `mongo/`.

## Subfolders
- `mongo/`: MongoDB backend package. It holds `ShamanScrollConstants` (database, collection, and document field names), plus the `mapper/` and `store/` subfolders. Look here for any persistence, document format, or Mongo CRUD work. See `mongo/AGENTS.md` for details.

## Gotchas
- The package name `org.dragonrider` maps to this directory. New classes that declare `package org.dragonrider` belong here, or in a subfolder whose path matches its package (for example `org.dragonrider.mongo` maps to `mongo/`).
- Nothing in this folder itself is instantiated or wired. Code in `mongo/` depends on `ShamanScrollConstants`, so changes to those constant values change the stored MongoDB field names, as described in `mongo/AGENTS.md`.
