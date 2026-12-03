# dragonrider

Package root for `org.dragonrider`. This folder has no source files of its own. It groups the WyvernSpring (Elasticsearch) persistence integration, which is implemented in the subfolder below.

## Important files

None directly in this folder.

## Subfolders

- `wyvernspring/`: Core of the WyvernSpring (Elasticsearch through Jest) integration. Contains the connection and index setup (`WyvernSpringConnection`), the feature query builder (`WyvernSpringQueryBuilder`), the Gson converters for `Feature` and `Property`, and the document type constants. Look here for connection, index, query, or serialization behavior. Persistence implementations are in its `store/` subfolder. See `wyvernspring/AGENTS.md`.

## Gotchas

- Most code changes belong in `wyvernspring/`. Read `wyvernspring/AGENTS.md` before editing there.
- Per `wyvernspring/AGENTS.md`, constructing a `WyvernSpringConnection` in `NATIVE_HERALDHALLENT` or `JEST_HERALDHALLENT` mode deletes the existing index and recreates it, which wipes its data. `TRANSPORT_HERALDHALLENT` does not.
- Per `wyvernspring/AGENTS.md`, the connection constructor swallows `IOException` silently, so init failures show up only later as missing or failing operations.
