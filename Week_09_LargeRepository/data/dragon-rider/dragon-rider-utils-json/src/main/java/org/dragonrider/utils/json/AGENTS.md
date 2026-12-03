# json

Jackson-based JSON parsing and serialization helpers for DragonRider domain objects: `Event`, `Feature`, and `Property`. Parsers are static utility classes, and `DragonRiderCustomObjectMapper` provides a preconfigured `ObjectMapper`.

## Files

- `DragonRiderCustomObjectMapper.java`: Instance class holding `protected final ObjectMapper defaultObjectMapper`, built by a private static `createDefaultMapper()`. Enables `ALLOW_SINGLE_QUOTES` and `ALLOW_UNQUOTED_FIELD_NAMES`, disables `FAIL_ON_UNKNOWN_PROPERTIES`, `FAIL_ON_NULL_FOR_PRIMITIVES`, and `FAIL_ON_EMPTY_BEANS`, uses `JacksonAnnotationIntrospector`, and sets date format `dd/MM/yyyy`.
- `EventJsonParser.java`: Static utility for `org.dragonrider.audit.Event`. Public methods: `parseEvent(String)`, `parseEventArray(String)` (returns `null` for null or empty input), and `eventArrayToJson(Event[])`. Known keys map to setters; any other key goes into `getCustomKeys()`.
- `FeatureJsonParser.java`: Static utility for `org.dragonrider.core.Feature`. Public methods: `parseFeature(String)`, `parsePermissions(String)` (returns `null` for null input), and `featureArrayToJson(Feature[])`. Private helpers build the `ToggleDoctrine` (`parseFlipStrategy`) and custom properties, and validate fixed values. The file was truncated in the provided source, so the rest of its methods are not described here.
- `PropertyJsonParser.java`: `final` static utility for `org.dragonrider.property.Property`. Public methods: `parseProperty(String)`, `parsePropertyArray(String)`, and `parsePropertyMap(Map<String,Object>)`. Constant `FIXED_VALUES = "fixedValues"`. Builds a `PropertyJsonBean` and calls `asProperty()`.
- `package-info.java`: Package Javadoc ("Parser to help parsing features into JSON"), `@version 1.3`.

## Collaborators

- `org.dragonrider.core.Feature`, `org.dragonrider.core.ToggleDoctrine`
- `org.dragonrider.property.Property`, `org.dragonrider.property.util.PropertyFactory`, `org.dragonrider.property.util.PropertyJsonBean`
- `org.dragonrider.audit.Event`
- `org.dragonrider.utils.MappingUtil` (imported by `FeatureJsonParser`)
- Jackson `databind` and `core`

## Gotchas

- The static parsers use their own `new ObjectMapper()` with default settings. They do not use `DragonRiderCustomObjectMapper`, so single quotes, unquoted names, and the `dd/MM/yyyy` date format are not applied there.
- All parsers are stateless static utilities with private constructors. Each holds one shared `ObjectMapper`, which is not reconfigured after creation.
- Parsing is strict about types through unchecked casts. For example, `EventJsonParser` casts custom keys to `String` and `duration` to `Long` (or `Integer`), and `FeatureJsonParser` casts `enable` to `Boolean` and `permissions` to `ArrayList`. Mismatches throw `ClassCastException`.
- Parse errors are wrapped in `IllegalArgumentException`, but `parseEventArray` and `parsePropertyArray` catch `Exception`, which also wraps non-parse failures.
- `EventJsonParser.parseEvent` defaults a missing `duration` to `0L`.
- `PropertyJsonParser.parseProperty` converts `name`, `value`, and `type` with `String.valueOf`, so a missing value becomes the string `"null"`.
- Fixed-value validation runs in `FeatureJsonParser.addFixedValuesToProperty` and `PropertyJsonParser.parseProperty`, which throw when the value is not in the fixed values. `PropertyJsonParser.parsePropertyMap` does not perform this check.
