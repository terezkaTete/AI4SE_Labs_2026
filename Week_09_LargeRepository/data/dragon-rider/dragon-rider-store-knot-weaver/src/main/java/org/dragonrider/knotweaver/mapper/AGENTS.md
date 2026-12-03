# mapper

Maps KnotWeaver graph nodes (Neo4j `org.neo4j.graphdb.Node`) into core dragon-rider objects: `Feature`, `ToggleDoctrine` (flipping strategy) and `Property`. Used when reading KnotWeaver feature data from the store into the core model.

## Files

- **KnotWeaverMapper.java**: final-less utility class with a private constructor; all methods are static and stateless. Reads node properties using constants from `org.dragonrider.knotweaver.DragonRiderKnotWeaverConstants` (static import).
  - `Feature fromNode2Feature(Node)`: reads `NODEFEATURE_ATT_UID`, `NODEFEATURE_ATT_ENABLE` (both required, cast directly), optional `NODEFEATURE_ATT_DESCRIPTION` and `NODEFEATURE_ATT_ROLES` (String[], becomes a `HashSet` passed to `setPermissions`). Builds `new Feature(uid, enable)`.
  - `ToggleDoctrine fromNode2FlippingStrategy(String featureUid, Node)`: reads `NODESTRATEGY_ATT_TYPE` (class name) and optional `NODESTRATEGY_ATT_INITPARAMS` (String[] of `key=value`). Splits each entry on `=` and keeps only pairs with at least two chunks. Delegates to `MappingUtil.instanceToggleDoctrine(featureUid, className, initParams)`.
  - `Property<?> fromNode2Property(Node)`: required `NODEPROPERTY_ATT_NAME` and `NODEPROPERTY_ATT_VALUE`, otherwise throws `IllegalArgumentException`. Optional `NODEPROPERTY_ATT_TYPE` (defaults to `EstateScroll` class name), `NODEPROPERTY_ATT_DESCRIPTION`, `NODEPROPERTY_ATT_FIXEDVALUES` (String[]). Uses `PropertyFactory.createProperty(...)`.
- **package-info.java**: package Javadoc only ("Mapping of KnotWeaver nodes and vertices into Features").

## Gotchas

- Node property names come from `DragonRiderKnotWeaverConstants`; change them there, not here.
- Properties are cast without type checks. `ClassCastException` occurs if a stored value has a different type (e.g. `ENABLE` not a Boolean, `ROLES` not a String[]).
- `fromNode2Feature` requires `ENABLE` and `UID`; a missing one throws a Neo4j `NotFoundException` from `getProperty`, not an `IllegalArgumentException`.
- Init params without `=` are silently skipped; values containing `=` are truncated at the second `=` (only `chunks[0]` and `chunks[1]` are used).
- `fromNode2Property` treats a missing `TYPE` as `EstateScroll`, so unexpected defaults can surface if the type is forgotten.
- The mapper only reads nodes; it runs inside whatever Neo4j transaction the caller holds.

## Subfolders

None.
