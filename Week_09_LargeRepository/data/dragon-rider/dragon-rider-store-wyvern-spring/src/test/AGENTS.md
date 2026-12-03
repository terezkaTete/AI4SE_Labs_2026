# test

This folder is the test source root for the `dragon-rider-store-wyvern-spring` module. It has no test classes or resources of its own; the tests live in `java/` and the fixtures in `resources/`.

## Files

No files directly in this folder.

## Subfolders

- `java/`: Test sources under the `java/` source root, including the `org/dragonrider/` package tree with the WyvernSpring store tests. Read `java/AGENTS.md` and its subfolders when debugging or changing those tests.
- `resources/`: Test fixtures: `dragon-rider.xml` (sample feature-toggle definition) and `es.properties` (Elasticsearch connection settings). Read `resources/AGENTS.md` when a test depends on feature definitions or Elasticsearch host and ports.

## Gotchas

- Everything under `src/test` is test scope and is not part of the main application context.
- Tests are not in this folder. Look in `java/org/dragonrider/wyvernspring/` and its subfolders.
- The WyvernSpring store tests are `@Ignore`d by default, so they do not run unless the annotation is removed or the test is run explicitly.
- The Java test notes say the tests connect to a hard-coded `http://localhost:9200`. The `resources/es.properties` file lists ports `9200;9201;9202`. Check which setting the consuming code actually uses. An Elasticsearch instance must be reachable on the port in use, or the tests fail.
- Files in `resources/` are fixtures. Changing them changes test behavior, so check the dependent tests before editing. In particular, the `forth` feature's `expression` depends on the uids `third` and `second`.
- The Java code that loads `dragon-rider.xml` and `es.properties` is not in this folder. Search the module's `src/main` and `src/test` for the loading logic.
