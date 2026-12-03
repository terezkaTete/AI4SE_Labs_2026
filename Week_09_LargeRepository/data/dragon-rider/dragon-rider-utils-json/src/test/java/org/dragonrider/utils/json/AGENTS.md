# json

JUnit 4 unit tests for the JSON parsers and serializers in `org.dragonrider.utils.json`. Each test class covers one main class in the package, mainly round-trip serialization, null/empty input, and invalid-input behavior.

## Files
- `CustomObjectMapperTest.java`: `init` test that asserts `new DragonRiderCustomObjectMapper()` is not null.
- `EventJsonParserTest.java`: tests `EventJsonParser` (`parseEvent`, `eventArrayToJson`, `parseEventArray`) and checks the private constructor with `Util.instanciatePrivate`. Builds events with `EventBuilder` on a `DragonRider("test-dragonrider-parser.xml")` instance and stubs `AuthorizationsManager` via `setAuthorizationsManager`.
- `FeatureJsonParserTest.java`: tests `FeatureJsonParser` (`parseFeature`, `parseFeatureArray`, `featureArrayToJson`, `parseFlipStrategyAsJson(featureName, json)`). Uses Jackson `ObjectMapper` as the reference serializer: `assertMarshalling` compares `PropertyJsonBean.asJson()` with Jackson output for each custom property of each feature from `DragonRider.getFeatures()`.
- `PropertyJsonParserTest.java`: tests `PropertyJsonParser.parseProperty(String)`. Null or empty input returns null, invalid JSON throws `IllegalArgumentException`, and a full JSON sample yields a `Property` with its type and value.

## Gotchas
- Parsing null or `""` returns null for `EventJsonParser.parseEventArray`, `FeatureJsonParser.parseFeatureArray`, and `PropertyJsonParser.parseProperty`.
- Invalid JSON input throws `IllegalArgumentException` in all parsers. `FeatureJsonParser.parseFlipStrategyAsJson` also throws it for invalid input.
- `eventArrayToJson(null)` and `featureArrayToJson(null)` return non-null output.
- The parser classes are used statically and are checked for a private constructor with `Util.instanciatePrivate(...)` (from `org.dragonrider.utils.Util`).
- `EventJsonParserTest` and `FeatureJsonParserTest` need `test-dragonrider-parser.xml` on the test classpath. That file is not in this folder. Its features and events come from the MemoryStore sample.
- `EventJsonParserTest` replaces the `AuthorizationsManager` on the `DragonRider` instance. Each test method gets a fresh instance because JUnit 4 creates a new test class instance per method.
