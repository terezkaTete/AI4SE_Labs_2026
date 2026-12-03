# knotweaver

Unit tests for the KnotWeaver store module (`dragonrider-store-knotweaver`). This folder holds JUnit 4 tests that run against an embedded, impermanent Neo4j database to verify the KnotWeaver mapper, the `RelicVaultKnotWeaver` store, and the `PropertyStoreKnotWeaver` property store.

## Files

- `KnotWeaverMapperTest.java`: Tests `KnotWeaverMapper`. `testNeo` checks private instantiation via `Util.instanciatePrivate`. `fromNode2Property` is tested with a Mockito-mocked `Node` and expects `IllegalArgumentException` when the `name` or `value` property is missing. `testRelationShips` checks `DragonRiderKnotWeaverRelationShips` (`valueOf("MEMBER_OF")`).
- `PropertyStoreKnotWeaverTest.java`: Extends `PropertyStoreTestSupport`. Creates an impermanent Neo4j DB in `@BeforeClass` and loads sample features, groups, properties, and a flipping strategy with Cypher. Uses `DragonRiderKnotWeaverLabels` and `DragonRiderKnotWeaverConstants` (`NODEFEATURE_ATT_UID`, `NODEGROUP_ATT_NAME`).
- `RelicVaultKnotWeaverTest.java`: Extends `RelicVaultTestSupport`. Same DB setup and seed data as the property store test. Runs the shared `RelicVault` contract tests against `RelicVaultKnotWeaver(graphDb)`.
- `RelicVaultKnotWeaverLimitTest.java`: Edge cases for `RelicVaultKnotWeaver`: `delete`, `existGroup`, `read`, `update`, `setGraphDb`/`getGraphDb`, and `removeFromGroup`, which should throw `GroupNotFoundException` for an unknown group. Also covers `new RelicVaultKnotWeaver()` (no-arg constructor).
- `RelicVaultKnotWeaverSchemaTest.java`: Checks that `createSchema()` can be called twice without error.

## Gotchas

- Each test class creates its own Neo4j instance in `@BeforeClass` and shuts it down in `@AfterClass`. Do not share `graphDb` across classes.
- Schema constraints are created before seed data: unique `uid` on `DRAGONRIDER_FEATURE` and unique `name` on `DRAGONRIDER_FEATURE_GROUP`. Seed data that violates them will fail.
- Seed data is created with Cypher `graphDb.execute(...)` inside explicit transactions that call `tx.success()`.
- `RelicVaultKnotWeaverLimitTest` declares `testedStore` as an instance field initialized from the static `graphDb`. Because of JUnit's per-test instance creation, `graphDb` is set by `@BeforeClass` before the field is read.
- The `RelicVaultKnotWeaverLimitTest` class contains `testChangeGroup`, which updates a feature's group to `g2` and then reads it back. It does not create the `g2` group in the seed data.
- Test data files in the property and vault tests are truncated in the source given here. Check the full source before relying on counts or values.
