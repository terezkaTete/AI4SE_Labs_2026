# src

Source tree of the `dragon-rider-store-wyvern-spring` Maven module. It holds no files directly. Production code lives under `main/` and test code under `test/`.

## Important files

No files directly in this folder.

## Subfolders

- `main/`: Source root for the module. Holds `java/`, which contains the `org/dragonrider/wyvernspring/` WyvernSpring (Elasticsearch) integration. Read `main/AGENTS.md` before changing production code.
- `test/`: Test source root. Holds `java/` (WyvernSpring store tests) and `resources/` (fixtures). Read `test/AGENTS.md` when debugging or changing tests.

## Gotchas

- Production changes belong in `main/java/org/dragonrider/wyvernspring/`, not in this folder.
- Tests are in `test/java/`, not in `src/` directly. Everything under `test/` is test scope and is not part of the main application context.
- `WyvernSpringConnection` in `NATIVE_HERALDHALLENT` or `JEST_HERALDHALLENT` mode deletes and recreates its index, which wipes the data. `TRANSPORT_HERALDHALLENT` does not.
- The `WyvernSpringConnection` constructor silently swallows `IOException`, so initialization failures show up later as missing or failing operations.
- The WyvernSpring store tests are `@Ignore`d by default and do not run unless the annotation is removed or the test is run explicitly.
- The Java test code connects to a hard-coded `http://localhost:9200`, while `test/resources/es.properties` lists ports `9200;9201;9202`. Check which one the consuming code uses. Elasticsearch must be reachable on that port or the tests fail.
- Files in `test/resources/` are fixtures. Changing them changes test behavior. The `forth` feature's `expression` depends on the uids `third` and `second`.
- The code that loads `dragon-rider.xml` and `es.properties` is not in this folder. Search `main/` and `test/` for it.
