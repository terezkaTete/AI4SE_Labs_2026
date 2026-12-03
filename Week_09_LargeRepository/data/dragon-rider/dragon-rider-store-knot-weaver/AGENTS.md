# dragon-rider-store-knot-weaver

Maven module (jar) for the dragon-rider KnotWeaver store backed by Neo4j. This folder holds the build descriptor and the Cypher reference for the feature, group, property and flipping-strategy graph model.

## Files directly in this folder

- `pom.xml`: Build descriptor. Parent `org.dragon-rider:dragon-rider-parent:1.8.3`. Compiles with Java 1.8. Main dependencies: `dragon-rider-core` and `dragon-rider-utils-json` (both `${project.version}`), and `org.neo4j:neo4j` (`${version.knot-weaver}`). Test dependencies include `dragon-rider-test`, the Neo4j `neo4j-io` and `neo4j-kernel` test-jars, `spring-test`, `junit`, `mockito-all`, `hamcrest-all` 1.3 and `logback-classic`. The failsafe plugin runs the `integration-test` and `verify` goals. Repositories are `https://m2.knot-weaver.org/content/groups/everything` and `https://m2.knot-weaver.org/releases`. The `license.licenseResolver` property points to `${project.baseUri}/../src/license`.
- `README.md`: Cypher reference for the graph. It has sample creation, READ, UPDATE and DELETE queries, plus Java `String` constants (`QUERY_CYPHER_*`, `QUERY_READ_GROUPS`) that the store runs. The constants shown cover: group name lookup (`GETGROUPNAME`), strategy lookup (`GET_TOGGLEDOCTRINE`), feature counts and reads per group (`COUNT_FEATURE_OF_GROUP`, `READ_FEATURES_OF_GROUP`), group listing (`READ_GROUPS`), enable/disable (`ENABLE`, `DISABLE`), add role (`ADD_ROLE`) and group enable (`ENABLE_GROUP`). The constants use `DragonRiderKnotWeaverLabels` for labels.

## Graph model (from README)

- Labels: `DRAGONRIDER_FEATURE` (`uid`, `enable`, `description`, `roles`), `DRAGONRIDER_FEATURE_GROUP` (`name`), `DRAGONRIDER_PROPERTY` (`name`, `value`, `type`, `fixedValues`), `DRAGONRIDER_FLIPPING_STRATEGY` (`type`, `initParams`).
- Relationships: `(feature)-[:MEMBER_OF]->(group)`, `(property)-[:PROPERTY_OF]->(feature)`, `(strategy)-[:STRATEGY_OF]->(feature)`.
- Example strategy: `type:'org.dragon-rider.strategy.el.ExpressionFlipStrategy'`, `initParams:['expression=third|second']`.
- Example property types: `org.dragon-rider.property.PropertyInt`, `org.dragon-rider.property.PropertyLogLevel`.

## Query parameters

- `{uid}`: feature id. `{groupName}`: group name. `{roleName}`: role appended to `f.roles`.
- `ENABLE`/`DISABLE` set `f.enable` and return it. `ADD_ROLE` runs `SET f.roles = f.roles + {roleName}`.

## Subfolders

- `src/`: Source root with `main/` (production code) and `test/` (tests and sample data). Look here for any Java or resource file. See `src/AGENTS.md`.

## Gotchas

- Placeholders are written `{name}`, not `$name`. Keep the parameter names in the Java constants and the Cypher in sync.
- Read and group queries match relationships undirected (`--`, `-[:MEMBER_OF]-`), so edge direction does not affect them. The creation and update examples use directed arrows.
- The creation script uses `CREATE`, so running it again adds duplicate nodes. Use the `count(*)` existence queries before re-seeding.
- The "Add a feature to a group" UPDATE snippet contains leftover Java string concatenation (`" + `). Copy only the Cypher statement.
- Labels and relationship types are hard-coded in both `README.md` and the Java constants. Change them together.
