# util

Utilities for building `Property` instances from names, types, values, or JSON-friendly beans. `PropertyFactory` maps Java values and class names to `Property` implementations, and `PropertyJsonBean` is a serializable bean that can be converted to and from `Property`.

## Files

- **PropertyFactory.java**: Static factory for `Property<?>`.
  - `createProperty(String pName, Object value)`: picks the type from `value`'s class. Wrapper types (Byte, Short, Integer, Long, Double, Boolean, Float, BigInteger, BigDecimal, `PropertyLogLevel.LogLevel`) map to their `Property*` class through a static `validPropertyPrimitives` map. `String` maps to `EstateScroll`. `Date` uses `PropertyDate.SDF`, `Calendar` uses `PropertyCalendar.SDF`, a `Property` is returned as-is, and arrays or collections are joined with `","` into an `EstateScroll`. Any other type throws `IllegalArgumentException`.
  - `createProperty(String pName, String pType, String pValue)`: delegates with null description and fixed values.
  - `createProperty(PropertyJsonBean pgb)`: returns null for null input. Otherwise it uses the bean's name, type, value, description, and fixed values.
  - `createProperty(String pName, String pType, String pValue, String desc, Set<String> fixedValues)`: the core method. `pType` is a fully qualified class name loaded with `Class.forName`. It instantiates the class through its public `(String, String)` constructor, then sets the description. Name and type are checked with `Util.assertNotNull`.
  - Depends on `org.dragonrider.utils.Util` and the classes in `org.dragonrider.property`.

- **PropertyJsonBean.java**: `extends BasePropertyBean implements Serializable` with `serialVersionUID`.
  - Public no-arg constructor, required for introspection.
  - `PropertyJsonBean(Property<?> property)`: copies name, description, type, and `asString()` value, and converts fixed values to strings. Does nothing if the argument is null.
  - `addFixedValue(String)`: adds to the fixed-values set, creating it if needed, and returns `this`.
  - `asProperty()`: calls `PropertyFactory.createProperty(this)`.
  - `asJson()` / `toString()`: builds JSON by string concatenation. Values are not escaped, so quotes or backslashes in them produce invalid JSON.

- **package-info.java**: Package Javadoc only. It says the package provides Property utilities (Factory, JSON).

## Subfolders

None.

## Gotchas

- `PropertyFactory` instantiates properties by reflection. The class named by `pType` must exist on the classpath and have a public `(String, String)` constructor. A wrong name fails at runtime.
- The static map sends `String` values to `EstateScroll`, not a plain string property. Check this when debugging string-typed properties.
- The Javadoc on the factory methods lists `pType` and `pValue`, but the Object-based overload takes `value`. Trust the signatures.
- `PropertyFactory` stores nothing and holds no mutable state beyond the static map, which is filled in a static initializer. Nothing in the visible code is synchronized.
- Only the first part of `PropertyFactory.java` was provided, so the tail of the five-argument `createProperty` is not described here.
