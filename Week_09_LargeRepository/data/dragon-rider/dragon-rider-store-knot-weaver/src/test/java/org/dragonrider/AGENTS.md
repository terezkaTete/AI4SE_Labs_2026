# dragonrider

This folder is the test source root for the `org.dragonrider` package in the KnotWeaver store module. It contains no test classes of its own. All tests are in the `knotweaver` subfolder.

## Subfolders

- `knotweaver/`: JUnit 4 tests for the KnotWeaver store, run against an embedded Neo4j database. Covers `KnotWeaverMapper`, `PropertyStoreKnotWeaver`, and `RelicVaultKnotWeaver`. Look here for any KnotWeaver mapper, property store, or relic vault test work. See `knotweaver/AGENTS.md`.
