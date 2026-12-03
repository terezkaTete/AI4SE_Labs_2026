# src

Source root of the `dragon-rider-store-knot-weaver` Maven module, split into production code in `main/` and tests in `test/`. This folder has no files of its own, so look in the subfolders below.

## Files directly in this folder

None.

## Subfolders

- `main/`: Main (non-test) sources. Production Java code is under `main/java/` in the `org.dragonrider` package tree. Look here for production classes. See `main/AGENTS.md`.
- `test/`: Test tree. Test Java code is under `test/java/`, and sample configuration and the graph seed script are under `test/resources/`. Look here for tests or sample data. See `test/AGENTS.md`.

## Gotchas

- Keep production code in `main/java/` and test code in `test/java/`. Do not mix them.
- Package folders must match each class's `package` declaration, for example `org/dragonrider/...` for `org.dragonrider`.
- `test/resources/knot-weaver-queries.properties` is a Cypher script, not a Java properties file. It starts with `MATCH (n) DETACH DELETE n`, which deletes the whole graph, so run it only against a test database.
- `test/resources/dragon-rider.xml` is validated against `../../main/resources/dragon-rider-1.4.0.xsd`, a path relative to `test/resources/`. Keep that relative path valid if files move.
- The XML model and the Cypher model are maintained by hand and are not synchronized automatically. Change both together.
- For store and Neo4j knotweaver details, see `main/java/org/dragonrider/AGENTS.md` and `main/java/org/dragonrider/knotweaver/AGENTS.md`.
