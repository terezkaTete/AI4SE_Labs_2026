# resources

Test resources for the `dragon-rider-store-knot-weaver` module. Holds a sample DragonRider XML configuration and a Cypher script that seeds and queries the same feature model in a graph store.

## Files

- `dragon-rider.xml`: Sample feature configuration in the `http://www.dragon-rider.org/schema/dragon-rider` namespace. Its license header names `dragon-rider-core`. Validated against `../../main/resources/dragon-rider-1.4.0.xsd` (relative path from this folder).
  - `<feature uid enable description>`: Top-level features. Sample uids: `AwesomeFeature`, `first`.
  - `<feature-group name>`: Groups `GRP0` (`second`) and `GRP1` (`third`, `forth`).
  - `<security><role name>`: Roles per feature, e.g. `USER`, `ADMINISTRATOR`, `BETA-TESTER`.
  - `<custom-properties><property name type value>`: Feature-scoped properties. `type` is optional (e.g. `org.dragon-rider.property.PropertyInt`, `PropertyLogLevel`).
  - `<fixedValues><value>`: Allowed values for a property. Note: `regionIdentifier` lists `EAST` twice.
  - `<flipstrategy class>` with `<param name value>`: Uses `org.dragon-rider.strategy.el.ExpressionFlipStrategy`, param `expression`, value `third | second` on `forth`.
  - `<properties><property>`: Global properties `a` to `g`.
- `knot-weaver-queries.properties`: Cypher script (despite the name, it is not a Java properties file). Mirrors the XML model in a graph.
  - Node labels: `DRAGONRIDER_FEATURE`, `DRAGONRIDER_FEATURE_GROUP`, `DRAGONRIDER_FEATURE_PROPERTY`, `DRAGONRIDER_PROPERTY`, `DRAGONRIDER_FLIPPING_STRATEGY`.
  - Relationships: `PROPERTY_OF`, `STRATEGY_OF`, `MEMBER_OF`.
  - Setup statements: `MATCH (n) DETACH DELETE n`, then indexes on `DRAGONRIDER_FEATURE(uid)` and `DRAGONRIDER_FEATURE_GROUP(name)`, then `CREATE` of the full model.
  - Remaining sections are sample read, toggle, and update queries (e.g. `MATCH ... RETURN count(*)`, `SET f.enable`).

## Gotchas

- The script wipes the whole graph first (`DETACH DELETE n`). Run it only against a test database.
- The first `MATCH ... CREATE` linking `ppint` to `first` runs before any nodes exist, so it creates nothing. The later `CREATE` statement does not link `ppint`.
- Feature properties are created with the `DRAGONRIDER_FEATURE_PROPERTY` label, but top-level properties `a` to `g` use `DRAGONRIDER_PROPERTY`.
- The "Toggle On" query runs `SET f.enable = false`, the same as "Toggle Off". It does not turn the feature on.
- The "Mise à jour de la flipping strategy" query sets `initParams = 'HELLO'`, a plain string, not the list format used in the `CREATE` statements.
- Flipping expressions differ in spacing: `third | second` in the XML, `third|second` in the Cypher.
- Comments and some strings are in French and contain a mis-encoded character (`Mise � jour`). Keep the file encoding consistent when editing.
- Changing the model means updating both files by hand. Nothing here keeps them in sync.
