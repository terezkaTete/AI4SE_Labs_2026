# store

Persistence implementations of the `PropertyStore` CRUD interface for DragonRider properties, provided as an in-memory store and a JDBC-backed store (`EstateLedger`). Parent package: `org.dragonrider.property`.

## Files
- `PropertyStore.java` - Interface. Key methods: `existProperty(String)`, `createProperty(Property<T>)`, `readProperty(String)`, `readProperty(String, Property<?> defaultValue)`, `updateProperty(String, String)`, `updateProperty(Property<T>)`, `deleteProperty(String)`, `readAllProperties()`, `listPropertyNames()`, `isEmpty()`, `clear()`, `importProperties(Collection<Property<?>>)`, `createSchema()`.
- `AbstractPropertyStore.java` - Abstract base implementing `PropertyStore`. Provides `importPropertiesFromXmlFile(String)` (loads a classpath XML via `XmlParser`/`XmlConfig`, deletes existing duplicates, then creates), `toJson()`, `isEmpty()`, the `readProperty(name, default)` fallback, and protected guards `assertPropertyExist`, `assertPropertyNotExist`, `assertPropertyNotNull`. `updateProperty(String, String)` reads, calls `setValueFromString`, then `updateProperty(Property)`.
- `InMemoryPropertyStore.java` - Stores properties in a `LinkedHashMap`. Constructors: `()`, `(String fileName)` (classpath XML, via `XmlParser`), `(InputStream)`, `(Map<String, Property<?>>)`. Setters `setProperties`, `setLocation(String)` (loads XML file; suitable for Spring-style property injection), `setFileName`; getter `getFileName`. `readAllProperties()` returns the live backing map.
- `EstateLedger.java` - JDBC implementation (class name is the store's name; it is not a generic JDBC class). Constructors: `()`, `(DataSource)`, `(DataSource, String xmlConfFile)`. Needs a `DataSource` set before use. Uses `JdbcQueryBuilder` (`getQueryBuilder()`) for SQL and `JdbcPropertyMapper` to map rows. Overrides `createSchema()` to create the properties table if absent (via `JdbcUtils.isTableExist`/`executeUpdate`). Each operation opens and closes its own connection. Throws `PropertyAccessException` on `SQLException`, `PropertyNotFoundException`, `PropertyAlreadyExistException`.
- `JdbcPropertyMapper.java` - Maps a `ResultSet` row to a `Property<?>` via `PropertyFactory.createProperty(...)`. Column names come from `JdbcStoreConstants` (`COL_PROPERTY_ID`, `COL_PROPERTY_VALUE`, `COL_PROPERTY_TYPE`, `COL_PROPERTY_DESCRIPTION`, `COL_PROPERTY_FIXED`). Fixed values are stored comma-separated.
- `package-info.java` - Package Javadoc only.

## Gotchas
- `XmlParser`/XML configuration is the only documented way to load initial properties; `importPropertiesFromXmlFile` and the XML constructors throw `IllegalArgumentException` if the classpath resource is missing.
- `InMemoryPropertyStore(Map)` and `readAllProperties()` expose the internal map directly; mutations affect the store.
- `InMemoryPropertyStore.listPropertyNames()` returns a live `keySet()` view; `readProperty` on a missing name throws `PropertyNotFoundException` (use the default-value overload to avoid it).
- `EstateLedger.readProperty` and `existProperty` open connections per call; `createProperty` performs an existence check and insert on separate statements, so concurrent creates of the same name can race.
- `EstateLedger.createProperty` writes fixed values by stripping the brackets of `Set.toString()`; a value containing commas will not round-trip.
- Thread safety: `InMemoryPropertyStore` uses a non-synchronized `LinkedHashMap`; it is not thread-safe.
- Call `createSchema()` before first use of `EstateLedger` against a new database.

## Subfolders
None.
