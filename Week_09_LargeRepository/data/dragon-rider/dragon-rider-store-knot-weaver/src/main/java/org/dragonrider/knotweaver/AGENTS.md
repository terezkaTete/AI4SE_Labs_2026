# knotweaver

Constants, Neo4j labels, and relationship types for the KnotWeaver store implementation. The Cypher query strings built here are used by the `store` and `mapper` subfolders.

## Files

- `DragonRiderKnotWeaverConstants.java`: public class with static final strings only.
  - Property keys: `NODEFEATURE_ATT_UID` ("uid"), `NODEFEATURE_ATT_ENABLE` ("enable"), `NODEFEATURE_ATT_ROLES` ("roles"), `NODEFEATURE_ATT_DESCRIPTION`, `NODESTRATEGY_ATT_TYPE` ("type"), `NODESTRATEGY_ATT_INITPARAMS` ("initParams"), `NODEPROPERTY_ATT_NAME`, `_DESCRIPTION`, `_VALUE`, `_FIXEDVALUES`, `_TYPE`, and `NODEGROUP_ATT_NAME` ("name").
  - `QUERY_CYPHER_ALIAS` ("NB") is the column alias in count queries such as `QUERY_CYPHER_EXISTS`, `QUERY_CYPHER_EXISTS_PROPERTY`, and `QUERY_CYPHER_EXISTS_GROUP`.
  - Read and write queries: `QUERY_CYPHER_ADDTO_GROUP` (creates `MEMBER_OF`), `QUERY_CYPHER_READ_FEATURE`, `QUERY_CYPHER_READ_ALL`, `QUERY_CYPHER_READ_PROPERTY`, `QUERY_CYPHER_READ_ALLPROPERTIES`, `QUERY_CYPHER_GETGROUPNAME`, `QUERY_CYPHER_GET_TOGGLEDOCTRINE`, and `QUERY_CYPHER_COUNT_FEATURE_OF_GROUP`.
  - Query strings are built by concatenating label and relationship names from the enums below.
  - The source file is truncated, so other `QUERY_CYPHER_*` constants are not listed here.
- `DragonRiderKnotWeaverLabels.java`: enum implementing Neo4j `Label`. Values: `DRAGONRIDER_FEATURE`, `DRAGONRIDER_FEATURE_GROUP`, `DRAGONRIDER_PROPERTY` (standalone property), `DRAGONRIDER_FEATURE_PROPERTY`, `DRAGONRIDER_FLIPPING_STRATEGY`.
- `DragonRiderKnotWeaverRelationShips.java`: enum implementing Neo4j `RelationshipType`. Values: `STRATEGY_OF` (toggle doctrine to feature), `MEMBER_OF` (feature to group), `PROPERTY_OF` (property to feature).
- `package-info.java`: package Javadoc only ("Constants and utilities relative to store implementations").

## Subfolders

- `mapper/`: `KnotWeaverMapper` converts Neo4j nodes into `Feature`, `ToggleDoctrine`, and `Property`. Look here when node data is read into the core model.
- `store/`: `PropertyStoreKnotWeaver` and `RelicVaultKnotWeaver` persist data through these Cypher queries. Look here for CRUD behaviour and transaction handling.

## Gotchas

- Labels, relationship types, and property keys are stored in the graph under their names. Renaming an enum value or a key constant changes what the code looks for and can break existing data.
- Parameters use the `{name}` placeholder form (for example `{uid}`, `{groupName}`), not `$name`. Keep this syntax when editing queries.
- `QUERY_CYPHER_READ_SINGLE` hardcodes `DRAGONRIDER_FEATURE` in the string instead of using the enum. Changing the label means editing this string by hand.
- `NAME_GROUP_NAME` and `WHERE_F` are query fragments, not complete queries.
- This folder contains constants only: no logic, no config keys, and no init-params.
