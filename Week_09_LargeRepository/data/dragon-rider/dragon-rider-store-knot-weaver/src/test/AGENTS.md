# test

Test tree for the `dragon-rider-store-knot-weaver` module (`src/test`). This folder contains no files of its own. Its test code is in `java/`, and its sample configuration and graph script are in `resources/`.

## Files

None directly in this folder.

## Subfolders

- `java/`: Java test source root (`src/test/java`). Holds no classes directly. Its `org/` subtree contains the `org.dragonrider` package tests. Look here for test classes. See `java/AGENTS.md`.
- `resources/`: Test resources: the sample `dragon-rider.xml` feature configuration and the `knot-weaver-queries.properties` Cypher script that mirrors it in a graph. Look here for sample configuration or graph seed data. See `resources/AGENTS.md`.

## Gotchas

- New test sources belong in a subfolder of `java/` whose path matches the package name, for example `org/dragonrider/...` for `org.dragonrider`.
- `resources/knot-weaver-queries.properties` is a Cypher script, not a Java properties file. It starts with `MATCH (n) DETACH DELETE n`, which deletes the whole graph, so run it only against a test database.
- `resources/dragon-rider.xml` is validated against `../../main/resources/dragon-rider-1.4.0.xsd`, a path relative to `resources/`. Keep that relative path valid if files move.
- The XML model and the Cypher model are maintained by hand and are not synchronized automatically. Changing one requires updating the other.
