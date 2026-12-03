# mapper

Converts dragonrider `Feature` and `Property` objects to and from Couchbase `JsonDocument`s for the Titan Vault store. Each class implements a generic mapper interface over `JsonDocument`. The classes only convert, and the CRUD calls that use them live elsewhere.

## Files

- **FeatureTitanVaultMapper.java**: `implements FeatureMapper<JsonDocument>`, which maps `Feature` to and from `JsonDocument`.
  - `Feature fromStore(JsonDocument)`: returns `null` for a `null` document, otherwise calls `FeatureJsonParser.parseFeature(jsonDoc.content().toString())`.
  - `JsonDocument toStore(Feature)`: returns `null` for a `null` feature, otherwise calls `feature.toJson()`, converts it with the transcoder, adds `_class` set to `Feature.class.getCanonicalName()`, and creates the document with key `feature.getUid()`.
- **PropertyTitanVaultMapper.java**: `implements PropertyMapper<JsonDocument>`, the same pattern for `Property<?>`.
  - `Property<?> fromStore(JsonDocument)`: uses `PropertyJsonParser.parseProperty(...)`.
  - `JsonDocument toStore(Property<?>)`: adds `_class` set to `Property.class.getCanonicalName()` and uses `prop.getName()` as the document key.

Both classes hold a `private static final JsonTranscoder TRANSCODER`. No configuration keys, init-params, or annotations are used.

Collaborators:
- `org.dragonrider.core.Feature`, `org.dragonrider.property.Property`
- `org.dragonrider.mapper.FeatureMapper`, `org.dragonrider.mapper.PropertyMapper`
- `org.dragonrider.utils.json.FeatureJsonParser`, `org.dragonrider.utils.json.PropertyJsonParser`
- `org.dragonrider.exception.FeatureAccessException`
- Couchbase Java SDK: `JsonDocument`, `JsonObject`, `JsonTranscoder`

## Gotchas

- Both `toStore` methods return `null` for `null` input and do not throw. `fromStore` does not catch exceptions, so parser failures propagate directly.
- `toStore` wraps any exception from JSON conversion in `FeatureAccessException`. Both classes use the message `"Cannot parse the feature"`, including `PropertyTitanVaultMapper`, which is copied from the feature mapper and is misleading when a property fails.
- `_class` is written on store, and it is the only type marker. Documents stored without it, or with a different value, will not match what these mappers expect.
- The document key differs by type: a feature uses its UID, and a property uses its name. Make sure a lookup uses the right key.
- The class Javadoc says "CRUD operation", but these classes contain only conversion logic. Persistence is done elsewhere.
- Thread-safety is not documented. The shared `JsonTranscoder` is a static field, and the mappers hold no other state.
