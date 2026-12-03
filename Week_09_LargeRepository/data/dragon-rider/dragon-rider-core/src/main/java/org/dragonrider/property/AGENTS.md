# property

Typed `Property<T>` classes for DragonRider configuration values, built on the abstract base `Property`. Each class parses its value from a String with `fromString`. `BasePropertyBean` is a separate String-valued bean used by `util.PropertyJsonBean`.

## Files
- `Property.java`: Abstract base, `Property<T> implements Serializable`. Fields: `name`, `description`, `type` (defaults to `getClass().getName()`), `value`, `fixedValues`, `readOnly`. Key methods: abstract `fromString(String)`, `setValueFromString(String)`, `asString()`, `asInt()`, `asDouble()`, `asBoolean()`, `getValue()`/`setValue(T)`, `getName()`, `add2FixedValue(T)`, `add2FixedValueFromString(String)`, `parameterizedType()`.
- `BasePropertyBean.java`: Plain bean, not a `Property`. String fields `name`, `description`, `type`, `value`, `fixedValues`, with getters and setters. `util.PropertyJsonBean` extends it.
- `EstateScroll.java`: `Property<String>`, the default string property. `fromString` returns its input and throws `IllegalArgumentException` on null. Constructors: `()`, `(name)`, `(name, value)`, `(name, value, Set<String> fixed)`, where `fixed` must be non-null.
- `PropertyBoolean.java`: `Property<Boolean>`. The `(uid, String)` and `(uid, boolean)` constructors set fixed values `TRUE` and `FALSE`.
- `PropertyLogLevel.java`: `Property<LogLevel>`. Nested enum `LogLevel {TRACE, DEBUG, INFO, WARN, ERROR, FATAL}`. Setters `trace()`, `debug()`, `info()`, `warn()`, `error()`, `fatal()`.
- `PropertyDate.java`, `PropertyCalendar.java`: `Property<Date>` and `Property<Calendar>`. Each has a public static `SDF` used by `asString()`: `yyyy-MM-dd HH:mm:ss` for Date, `yyyy-MM-dd HH:mm` for Calendar. Parse errors become `IllegalArgumentException`.
- `PropertyInstant.java`, `PropertyLocalDateTime.java`: `Property<Instant>` and `Property<LocalDateTime>`, both using the formatter `yyyy-MM-dd HH:mm:ss.SSS`. `PropertyInstant` adds a `zone` field (default `ZoneOffset.UTC`), `getZone()`, `setZone(ZoneOffset)`, and `toLocalDateTime()`.
- `PropertyClass.java`: `Property<Class<?>>`. `fromString` uses `Class.forName`. `asString()` returns the class name.
- `PropertyInt.java`, `PropertyLong.java`, `PropertyShort.java`, `PropertyDouble.java`, `PropertyFloat.java`, `PropertyBigInteger.java`, `PropertyBigDecimal.java`: Numeric `Property<N>`. `fromString` wraps `NumberFormatException` in `InvalidPropertyTypeException`.
- `PropertyByte.java`: `Property<Byte>`. Accepts 1 to 3 characters and returns the first byte of `getBytes()`.
- `package-info.java`: Package Javadoc only.

## Gotchas
- **Instantiation:** `util.PropertyFactory` creates properties by reflection through a public `(String, String)` constructor. Every concrete class needs one, and a wrong class name fails at runtime.
- **Construction-time checks:** `Property(String name)` calls `Util.assertHasLength(name)`, so empty names are rejected. Constructors that take a String value call `fromString` immediately, so bad input fails at construction.
- **Fixed values:** The `Property(name, value, fixed)` constructor throws `IllegalArgumentException` if a non-empty fixed set does not contain the value. `setValue` and `setValueFromString` do not check fixed values.
- **`parameterizedType()`:** It casts `getGenericSuperclass()` to `ParameterizedType`. A subclass of a concrete property, such as one extending `PropertyInt`, throws `ClassCastException`.
- **Boolean parsing:** `PropertyBoolean.fromString` accepts `true` in any case but only lowercase `false`, so `"FALSE"` and `"False"` throw. Null throws NPE.
- **Date formats:** `PropertyDate` and `PropertyCalendar` share static `SimpleDateFormat` instances, which are not thread-safe. The Calendar format drops seconds.
- **Zone handling:** `PropertyInstant.asString()` renders in `zone`, and `fromString` interprets input in `zone`. Calling `setZone` changes the displayed text of an existing value.
- **Null handling:** Only `EstateScroll` (throws) and `PropertyByte` (returns null) handle null explicitly. The other `fromString` implementations do not.
- **Log levels:** `PropertyLogLevel.fromString` uses `LogLevel.valueOf`, which is case-sensitive.
- **Javadoc:** Many constructor Javadoc blocks were copied from other classes (`lvl`, "log level"). Trust the signatures.
- **Thread safety:** No class here adds synchronization, and `Property` objects are mutable.

## Subfolders
- `multi/`: Abstract base classes for collection (`List`, `Set`) and map-valued properties. Look here when subclassing for multi-valued properties.
- `store/`: `PropertyStore` interface and implementations (`InMemoryPropertyStore`, JDBC `EstateLedger`). Look here for persistence and CRUD.
- `util/`: `PropertyFactory` and `PropertyJsonBean`. Look here when building properties from names, types, or strings, or converting them to JSON.
