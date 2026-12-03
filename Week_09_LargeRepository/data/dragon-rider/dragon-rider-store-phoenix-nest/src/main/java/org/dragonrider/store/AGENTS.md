# store

Persistence layer of the PHOENIXNEST store module (package `org.dragonrider.store`). Implements the audit event repository, property store and relic vault on top of a PhoenixNest (Redis-protocol, Jedis-based) server.

## Files

- `EventRepositoryPhoenixNest.java` - Extends `AbstractEventRepository`; persists `Event` objects as JSON sorted-set members. Key methods: `saveEvent(Event)`, `getEventByUUID(String uuid, Long timestamp)`, `createSchema()` (no-op). Uses Jackson `ObjectMapper` (static, `FAIL_ON_UNKNOWN_PROPERTIES=false`). Constant `UPPER_LIMIT = 50000`. Works with `org.dragonrider.audit.*`, `PhoenixNestConnection`, `PhoenixNestContants`.
- `PropertyStorePhoenixNest.java` - Extends `AbstractPropertyStore`; stores each `Property` as JSON under `KEY_PROPERTY + name` and registers the name in the `KEY_PROPERTY_MAP` set. Key methods: `existProperty`, `createProperty`, `readProperty`, `deleteProperty`, `readAllProperties`, `listPropertyNames`. Throws `PropertyAlreadyExistException` on duplicate create.
- `RelicVaultPhoenixNest.java` - Extends `AbstractRelicVault`; stores `Feature` objects as JSON under `KEY_FEATURE + uid`, indexed in `KEY_FEATURE_MAP`. Key methods: `exist`, `read`, `create`, `update`, `enable`, `disable`. Throws `FeatureNotFoundException` / `FeatureAlreadyExistException`.
- `package-info.java` - Package Javadoc only.

## Constructors and configuration

- No-arg constructors create a `PhoenixNestConnection()` with default settings.
- Overloads accept `(host, port)`, `(host, port, password)`, or a `PhoenixNestConnection` instance. Stores also accept an XML features/properties file path, which is imported in the constructor via `importPropertiesFromXmlFile` / `importFeaturesFromXmlFile`.
- Constructors that take an XML file path call the import method after the connection is set up.

## Gotchas

- Every operation obtains a `Jedis` via `getJedis()` and closes it in a `finally` block. Keep this pattern when adding methods.
- `saveEvent` keys events by date (`yyyyMMdd`, via a static `SimpleDateFormat`, which is not thread-safe) with an `_audit` infix when `action` is non-null. `saveEvent` sets the event UUID to its timestamp string.
- `getEventByUUID` searches only a ±100 ms window around the timestamp, returning at most 10 members.
- `saveEvent` throws `IllegalArgumentException` on JSON serialization failure and does not return `false`, so callers should not expect retries.
- `PhoenixNest` is schema-free: `createSchema()` does nothing, and unknown JSON properties are ignored on read.
- `enable`/`disable` in the relic vault are read-modify-write sequences without locking, so concurrent updates may overwrite each other.

## Subfolders

(none)
