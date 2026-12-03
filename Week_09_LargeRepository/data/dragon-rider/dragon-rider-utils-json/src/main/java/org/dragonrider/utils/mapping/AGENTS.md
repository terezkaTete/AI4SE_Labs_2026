# mapping

Converts dragonrider domain objects (`Event`, `Feature`, `Property`) to and from JSON strings for storage. Each mapper delegates serialization to the bean's `toJson()` method and parsing to the matching `*JsonParser` class in `org.dragonrider.utils.json`.

## Files

- **JsonStringEventMapper.java**: Implements `EventMapper<String>` for `org.dragonrider.audit.Event`.
  - `String toStore(Event bean)`: returns `null` for a `null` bean, otherwise `bean.toJson()`.
  - `Event fromStore(String bean)`: returns `EventJsonParser.parseEvent(bean)`.
  - Depends on: `org.dragonrider.mapper.EventMapper`, `org.dragonrider.utils.json.EventJsonParser`.

- **JsonStringFeatureMapper.java**: Implements `FeatureMapper<String>` for `org.dragonrider.core.Feature`.
  - `String toStore(Feature bean)`: returns `null` for a `null` bean, otherwise `bean.toJson()`.
  - `Feature fromStore(String bean)`: returns `FeatureJsonParser.parseFeature(bean)`.
  - Depends on: `org.dragonrider.mapper.FeatureMapper`, `org.dragonrider.utils.json.FeatureJsonParser`.

- **JsonStringPropertyMapper.java**: Implements `PropertyMapper<String>` for `org.dragonrider.property.Property`.
  - `String toStore(Property<?> bean)`: returns `null` for a `null` bean, otherwise `bean.toJson()`.
  - `Property<?> fromStore(String json)`: returns `PropertyJsonParser.parseProperty(json)`.
  - Depends on: `org.dragonrider.mapper.PropertyMapper`, `org.dragonrider.core.Feature` (imported, not used in the code), `org.dragonrider.utils.json.PropertyJsonParser`.

## Gotchas

- Mappers have no constructor, configuration keys, or annotations; they are plain classes instantiated by the caller.
- `toStore` is null-safe; `fromStore` is not. It passes the string straight to the parser, so behavior for `null` or malformed input depends entirely on the `*JsonParser` classes, which are not in this folder.
- Serialization relies on `toJson()` existing on the domain classes (`Event`, `Feature`, `Property`), so changes to those APIs break this folder.
- Thread safety is not declared here. The mappers hold no state, so they are safe to share if the underlying `toJson()` and parser calls are.
- `JsonStringPropertyMapper` takes a `Property<?>` but the `Feature` import is unused, so the mapper does not depend on `Feature`.
