# resources

Test resources for the `dragon-rider-store-wyvern-spring` module. They hold a sample feature-toggle definition (`dragon-rider.xml`) and Elasticsearch connection settings (`es.properties`) used by tests in this module.

## Files

- `dragon-rider.xml`: Sample feature-toggle configuration with the root element `<features>`.
  - `<feature uid="..." enable="..." description="...">`: Defines one feature. Sample uids are `AwesomeFeature`, `first`, `second`, `third`, and `forth`.
  - `<feature-group name="...">`: Groups features. Sample groups are `GRP0` and `GRP1`.
  - `<security><role name="..."/></security>`: Lists roles that may access a feature. Roles used are `USER`, `ADMINISTRATOR`, and `BETA-TESTER`.
  - `<flipstrategy class="..."><param name="..." value="..."/></flipstrategy>`: Sets a strategy for a feature by fully qualified class name. The sample `forth` feature uses `org.dragon-rider.strategy.el.ExpressionFlipStrategy` with param `expression` = `third | second`, which refers to other feature uids.
  - The header comment names the module `dragon-rider-core`, so this file appears to be copied from that module.
- `es.properties`: Elasticsearch connection settings for tests.
  - `elasticsearch.host=localhost`: Host name.
  - `elasticsearch.ports=9200;9201;9202`: Semicolon-separated list of ports. Parsing is done by the consuming code, which is not in this folder.

## Gotchas

- The `expression` param in `forth` depends on the uids `third` and `second`. Renaming or removing those features breaks that expression.
- `second` is disabled (`enable="false"`) and `third` is disabled too, so tests that expect `forth` to resolve must account for that.
- `elasticsearch.ports` is one string with `;` separators, not a comma-separated list or a repeated key.
- Files here are test fixtures. Changing them changes test behavior, so check dependent tests in the module before editing.
- The Java code that reads these files is not in this folder. Check the module's `src/main` and `src/test` code for loading logic.
