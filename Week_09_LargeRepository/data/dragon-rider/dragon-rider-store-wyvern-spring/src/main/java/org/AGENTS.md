# org

Top-level Java package folder (`src/main/java/org`) for the dragon-rider project. It holds no source files itself; all code sits under the `dragonrider/` package.

## Important files

None directly in this folder.

## Subfolders

- `dragonrider/`: Package root for `org.dragonrider`. Contains no source files itself and groups the WyvernSpring (Elasticsearch) persistence integration. See `dragonrider/AGENTS.md`.
- `dragonrider/wyvernspring/`: Core of the WyvernSpring integration (Elasticsearch through Jest). Contains `WyvernSpringConnection` (connection and index setup), `WyvernSpringQueryBuilder` (feature queries), Gson converters for `Feature` and `Property`, and document type constants. Look here for connection, index, query, or serialization behavior. Persistence implementations are in its `store/` subfolder. See `dragonrider/wyvernspring/AGENTS.md`.

## Gotchas

- Most code changes belong in `dragonrider/wyvernspring/`. Read `dragonrider/wyvernspring/AGENTS.md` before editing there.
- Per `dragonrider/wyvernspring/AGENTS.md`, constructing a `WyvernSpringConnection` in `NATIVE_HERALDHALLENT` or `JEST_HERALDHALLENT` mode deletes the existing index and recreates it, which wipes its data. `TRANSPORT_HERALDHALLENT` does not.
- Per `dragonrider/wyvernspring/AGENTS.md`, the connection constructor swallows `IOException` silently, so init failures show up only later as missing or failing operations.
