# java

Java source root (`src/main/java`) for the dragon-rider Maven module `dragon-rider-store-wyvern-spring`. This folder holds no source files directly. All Java code lives in packages below `org/`.

## Important files

None directly in this folder.

## Subfolders

- `org/`: Top-level package folder for `org.dragonrider`. Contains no source files itself. Go into it to reach the WyvernSpring (Elasticsearch) integration. See `org/AGENTS.md`.

## Gotchas

- Most code changes belong in `org/dragonrider/wyvernspring/`. Read `org/dragonrider/wyvernspring/AGENTS.md` before editing there.
- Per `org/AGENTS.md`, constructing a `WyvernSpringConnection` in `NATIVE_HERALDHALLENT` or `JEST_HERALDHALLENT` mode deletes the existing index and recreates it, which wipes its data. `TRANSPORT_HERALDHALLENT` does not.
- Per `org/AGENTS.md`, the connection constructor swallows `IOException` silently, so init failures show up only later as missing or failing operations.
