# resources

Test and sample resources for `dragon-rider-core`: Spring wiring, logging config, SQL DDL and seed scripts, and XML feature and property fixtures. Valid fixtures are named `*-ok*` or `test-*`; deliberately invalid fixtures are named `*-ko*` or `invalid*`.

## Spring and logging
- `applicationContext.xml`: Spring beans. `dragon-rider.store` is `org.dragon-rider.store.InMemoryRelicVault` (property `location` = `dragon-rider.xml`). `dragon-rider.cache` is `InMemoryCacheManager` (`ttl` = 1). `dragon-rider.storeproxy` is `RelicVaultCacheProxy` (`target`, `cacheManager`). `dragon-rider` is `org.dragon-rider.DragonRider` (`store` = storeproxy, `authorizationsManager` = inline `SpringSecurityAuthorisationManager`). The security and citadel imports are commented out.
- `logback.xml`: ConsoleAppender `STDOUT`; root and `org.springframework` loggers at WARN.

## XML fixtures
- `dragon-rider.xml`: full valid sample (features, feature-group, security roles, flipstrategy, custom-properties, properties). It is the store `location` in `applicationContext.xml`.
- `dragon-rider-parser-all.xml`, `-parser-features.xml`, `-parser-properties.xml`: the same data split into combined, features-only and properties-only files.
- `test-featureXmlParserTest-ok.xml`, `test-featureXmlParserTest-import-export.xml`: valid features, groups and strategies (ReleaseDate, Expression, ClientFilter, ServerFilter, Ponderation).
- `test-featureXmlParserTest-ko-enablerequired.xml`, `-ko-uidrequired.xml`: feature missing `enable` or `uid`.
- `test-feature-ko1.xml` to `ko7.xml`: invalid features. ko1 uses `clazz` instead of `class`; ko2 has a `param` with no value; ko3 has an unknown `invalidTag`; ko4 has an unknown `toto`; ko5 has a `feature-group` with no name; ko6 has a duplicate `features` root; ko7 has a `param` with no name.
- `test-ponderationStrategy-ok.xml` / `-ko.xml`: PonderationStrategy weights. The ko file sets `pond_6` to `2`; the ok file uses `0.6`.
- `test-expressionFlipStategy-ok.xml`: ExpressionFlipStrategy with `A & B | !C | B` in CDATA.
- `test-clientFilterStrategy.xml`: ClientFilterStrategy with `grantedClients`.
- `test-property1.xml` to `test-property5.xml`: property fixtures. property1 has a value (`INVALID`) outside its fixedValues; property2 has no value; property3 has no name.
- `test-serverFilterStrategy.xml`, `test-releaseDateStrategyTest-ok.xml`, `test-strategy-officehour.xml`: strategy fixtures.

## SQL scripts
- `ddl-prefix-schema.sql`: creates `T_DRAGONRIDER_FEATURES_01`, `_ROLES_01`, `_CUSTOM_PROPERTIES_01`, `_PROPERTIES_01` and `T_DRAGONRIDER_AUDIT_01`.
- `ddl-prefix-data.sql`: seed inserts for the `_01` tables.
- `named-schema-ddl.sql`: `CREATE SCHEMA DRAGONRIDER` and the same tables as `DRAGONRIDER.DRAGONRIDER_*`. Its audit table is `DRAGONRIDER_AUDIT`, with 100-character name and action columns.
- `schemanamed-ff-store.sql`: seed inserts into `DRAGONRIDER.DRAGONRIDER_*`.
- `ff-store.sql`: seed inserts into unprefixed `DRAGONRIDER_*` tables.
- `ff-invalidstore.sql`: seed variant with bad data, such as `ExpressionFlipStrategyXXX` for `forth` and class `org.dragon-rider.property.Property` for `ppString`.

## Gotchas
- Table-name prefixes and schemas (`T_..._01`, `DRAGONRIDER.`, unprefixed) are not interchangeable. Use the script that matches the table names the test expects.
- `ddl-prefix-data.sql` ends statements with `;;`.
- Class names such as `org.dragon-rider.*` contain hyphens and are not valid Java package names. They are used verbatim in XML and SQL, so the classes must be registered under these exact names.
- XML `xsi:schemaLocation` paths are relative (`../../main/resources/dragon-rider-1.x.xsd`), and the versions (1.2.0 to 1.4.0) differ between files.
- Do not "fix" `*-ko*` or `invalid*` files. They are negative test inputs.
