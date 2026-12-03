# main

This is the main source tree of the `dragon-rider-store-phoenix-nest` module. It contains no files of its own; all production code is under `java/`, which implements the PhoenixNest Redis (Jedis) connection, cache, and store.

## Files

None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java`) with package `org.dragonrider`. Look here for any code change. Read `java/AGENTS.md` first, then the AGENTS.md of the subfolder you edit.

## Gotchas

- Nothing specific to this folder. The code-level gotchas (lazy Jedis pool creation, unsynchronized `getJedis()`, key prefixes shared by `cache/` and `store/`, `DEL` versus `SCAN` in property and feature clearing, and unlocked read-modify-write in `RelicVaultPhoenixNest`) are documented in `java/AGENTS.md`.
