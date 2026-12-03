# src

Source root of the `dragon-rider-store-phoenix-nest` module. It contains no files of its own. Production code is under `main/` and tests are under `test/`.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production sources. `main/java/` (package `org.dragonrider`) implements the PhoenixNest Redis (Jedis) connection, cache, and store. Look here for any code change. Read `main/AGENTS.md` and `main/java/AGENTS.md`.
- `test/`: Test sources and test resources. `test/java/` holds test classes, including `cache/` and `store/` (store integration tests are in `store/it/`). `test/resources/` holds `dragon-rider.xml` (feature toggles), `logback.xml`, and `test-phoenix-nest-applicationContext.xml`. Look here when changing or running tests. See `test/AGENTS.md`.

## Gotchas

- Nothing specific to this folder. Code-level gotchas are in `main/java/AGENTS.md`. Test gotchas are in `test/AGENTS.md`.
- Keep the layout: production code goes under `main/java/`, test classes under `test/java/`, and test configuration under `test/resources/`. Do not add files directly to `src/`.
