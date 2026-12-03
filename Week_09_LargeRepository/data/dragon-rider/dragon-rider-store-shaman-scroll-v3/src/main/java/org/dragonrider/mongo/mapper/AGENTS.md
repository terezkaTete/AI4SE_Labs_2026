# mapper

Maps ShamanScroll domain objects (`Feature`, `Property`, `Event`) to and from MongoDB `org.bson.Document` instances. Used by the Mongo store layer of `dragonrider-store-shamanscroll-v3`.

## Files
- `MongoFeatureMapper.java`: implements `FeatureMapper<Document>`. `fromStore(Document)` builds a `Feature` (uid, enable flag, description, group, permissions from roles, toggle doctrine, custom properties). `toStore(Feature)` writes the reverse via `FeatureDocumentBuilder`. Uses `MappingUtil` for strategy/init-params and `JsonUtils.customPropertiesAsJson` for custom properties. Holds a static `MongoPropertyMapper PMAPPER`.
- `MongoPropertyMapper.java`: implements `PropertyMapper<Document>`. `toStore(Property<?>)` goes through `PropertyJsonBean` and `PropertyDocumentBuilder`. `fromStore(Document)` and `fromStore(DBObject)` rebuild a `Property<?>` via `PropertyJsonBean.asProperty()`.
- `MongoEventMapper.java`: implements `EventMapper<Document>`. `toStore(Event)` uses `Document.parse(bean.toJson())`. `fromStore(Document)` reads `EventConstants` attributes (`ATTRIBUTE_*`) and parses the `ATTRIBUTE_KEYS` JSON string into custom keys.
- `FeatureDocumentBuilder.java`: final fluent builder for feature documents. Each `addX(...)` appends to an internal `Document`; `build()` returns it. `getX(...)` returns a single-field `Document`.
- `PropertyDocumentBuilder.java`: final fluent builder for property documents, same pattern. `addFixedValues(Set<String>)` writes a `BasicDBList` only when the set is non-null.
- `package-info.java`: package Javadoc only.

## Key constants and dependencies
- Field names come from `org.dragonrider.mongo.ShamanScrollConstants` (`FEATURE_*`, `PROPERTY_*`).
- Event field names come from `org.dragonrider.audit.EventConstants` (`ATTRIBUTE_*`).
- Domain types: `org.dragonrider.core.Feature`, `ToggleDoctrine`, `org.dragonrider.property.Property`, `org.dragonrider.audit.Event`.
- Interfaces: `org.dragonrider.mapper.FeatureMapper`, `PropertyMapper`, `EventMapper`.

## Gotchas
- Mappers are plain classes with no-arg construction; there is no registration or injection. Callers instantiate them directly.
- `MongoFeatureMapper.fromStore` reads `FEATURE_ENABLE` with `getBoolean`, and `MongoEventMapper.fromStore` uses `getInteger`/`getLong`, so missing or wrongly typed fields throw at read time.
- Strategy handling: if `FEATURE_STRATEGY` is empty, `mapStrategy` falls back to `document.get(FEATURE_STRATEGY, ToggleDoctrine.class)`, which expects a non-string value. The `toStore` side always writes the class name as a string.
- Custom properties and event keys are stored as JSON strings and parsed with `com.mongodb.util.JSON.parse`, with unchecked casts. Malformed JSON or unexpected shapes fail at runtime.
- `MongoPropertyMapper.fromStore(Document)` casts `FEATURE_FIXEDVALUES` to `ArrayList<String>` and the `DBObject` overload casts to `BasicDBList`. Both overloads are kept, so pick the one matching the driver type you hold.
- `FeatureDocumentBuilder.addRoles` copies the `Set` into an `ArrayList`. `getRoles(String)` is typed differently and is not a true set builder.
- Builders are not thread-safe. Create a new instance per document.
- `MongoFeatureMapper` and `MongoPropertyMapper` mappers have no mutable state apart from the static `PMAPPER`, which is also stateless.
