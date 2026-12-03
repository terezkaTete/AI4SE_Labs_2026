# store

Neo4j-backed persistence for KnotWeaver. `PropertyStoreKnotWeaver` stores properties and `RelicVaultKnotWeaver` stores features, groups, and strategies, both through Cypher queries run on a `GraphDatabaseService`.

## Files

- `PropertyStoreKnotWeaver.java`: extends `AbstractPropertyStore` and implements `PropertyStore`.
  - Constructors: `PropertyStoreKnotWeaver()` (leaves `graphDb` null) and `PropertyStoreKnotWeaver(GraphDatabaseService)`.
  - `existProperty(String)`: runs `QUERY_CYPHER_EXISTS_PROPERTY` and reads the `QUERY_CYPHER_ALIAS` count.
  - `createProperty(Property<T>)`: throws `PropertyAlreadyExistException` if the name exists. Builds the `CREATE` statement by string concatenation with label `DragonRiderKnotWeaverLabels.DRAGONRIDER_PROPERTY`.
  - `readProperty(String)`: maps the node with `KnotWeaverMapper.fromNode2Property`.
  - `updateProperty(String, String)`: validates the value with `fromString` before writing.
  - `updateProperty(Property<T>)`: calls `deleteProperty` then `createProperty`.
  - `deleteProperty(String)`, `readAllProperties()`: use the `QUERY_CYPHER_*` constants.
- `RelicVaultKnotWeaver.java`: extends `AbstractRelicVault`.
  - Same two constructors as the property store.
  - `exist(String featId)`: checks by `uid` parameter.
  - `enable(String uid)`: calls `assertFeatureExist` first.
  - Other methods, not fully visible in the provided file, use constants for features, groups, roles, strategies, and toggle doctrine (for example `QUERY_CYPHER_DISABLE_GROUP`, `QUERY_CYPHER_ADD_ROLE`, `QUERY_READ_GROUPS`).
  - Exposes `GROUPNAME` and `GROUP_NAME` constants.
  - Throws `FeatureAlreadyExistException` and `FeatureNotFoundException`.
- `package-info.java`: package Javadoc describing the RelicVault implementation that persists data into KnotWeaver.

## Collaborators

- Constants: `DragonRiderKnotWeaverConstants` (all `QUERY_CYPHER_*` strings, `NODEFEATURE_ATT_UID`, `NODEGROUP_ATT_NAME`), `DragonRiderKnotWeaverLabels`, `DragonRiderKnotWeaverRelationShips`.
- Mapping: `org.dragonrider.knotweaver.mapper.KnotWeaverMapper` (`fromNode2Feature`, `fromNode2FlippingStrategy`, `fromNode2Property`).
- Core: `org.dragonrider.property.store.AbstractPropertyStore`, `org.dragonrider.store.AbstractRelicVault`, `org.dragonrider.core.Feature`, `org.dragonrider.core.ToggleDoctrine`.
- Validation: `org.dragonrider.utils.Util` (`assertHasLength`, `assertNotNull`).
- Neo4j API: `GraphDatabaseService`, `Result`, `Transaction`, `Node`.

## Gotchas

- Instances from the no-arg constructors have a null `graphDb` and fail on first use. Use the `GraphDatabaseService` constructor.
- Every write follows the pattern `graphDb.beginTx()`, execute, `tx.success()`. The visible code never closes the transaction, so check the truncated sections before assuming cleanup.
- `createProperty` concatenates `name`, `value`, `description`, and fixed values directly into the Cypher string. Values containing a single quote will break the query. Prefer parameters, as the other methods do.
- `updateProperty(Property)` is not atomic. It deletes and then creates in separate operations, so a failure in between can lose the property.
- `existProperty` assumes the count is a `long`, so the cast `(long) count` fails if the query returns another type.
- Methods like `readProperty` and `updateProperty` depend on an existence check (`assertPropertyExist`) and do not re-check for null results.
- No synchronization is visible. Treat the instances as not thread-safe unless the injected `GraphDatabaseService` is shared and your usage is confirmed.
