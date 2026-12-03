# main

Source root for the `dragon-rider-store-wyvern-spring` Maven module. This folder holds no files directly. All Java code is under `java/`.

## Important files

None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java`). Contains the `org/` package tree with the WyvernSpring (Elasticsearch) integration. See `java/AGENTS.md`.

## Gotchas

- Most code changes belong in `java/org/dragonrider/wyvernspring/`. Read that folder's AGENTS.md before editing.
- Constructing a `WyvernSpringConnection` in `NATIVE_HERALDHALLENT` or `JEST_HERALDHALLENT` mode deletes the existing index and recreates it, which wipes its data. `TRANSPORT_HERALDHALLENT` does not.
- The connection constructor swallows `IOException` silently, so initialization failures appear only later as missing or failing operations.
