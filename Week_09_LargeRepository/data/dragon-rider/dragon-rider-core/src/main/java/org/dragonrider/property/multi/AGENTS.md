# multi

Abstract base classes for dragonrider properties whose value is a collection (`List`, `Set`) or a map. They extend `org.dragonrider.property.Property` and are meant to be subclassed by concrete typed properties. Package-level Javadoc: beans for `Property<? extends Collection<?>>`.

## Files

- **AbstractPropertyMultiValued.java**: Base for collection properties, `Property<C>` implementing `Collection<T>`. Key methods: `fromString(String)` splits the value using the delimiter; `add`, `addAll(Collection)`, `addAll(T...)` (final); `size`, `isEmpty`, `contains`, `iterator`, `clear`, `remove`. Getters/setters: `getListDelimiter()`, `setListDelimiter(String)`. Constant `DEFAULT_DELIMETER = ","` (note the spelling). Null-safe: most methods return a default when the value is null.
- **AbstractPropertyList.java**: `List<T>` property extending `AbstractPropertyMultiValued<T, List<T>>`. Adds index-based operations (`get`, `set`, `add(int, T)`, `remove(int)`, `indexOf`, `subList`, `listIterator`). `fromString` returns a new `ArrayList`. Constructors accept `(String name)`, `(String uid, String value)`, `(String uid, List<T> value)`, and `(String uid, T... value)` (`@SafeVarargs`).
- **AbstractPropertySet.java**: `Set<T>` property extending `AbstractPropertyMultiValued<T, Set<T>>`. `fromString` returns a `HashSet`, so element order is not preserved.
- **AbstractPropertyMap.java**: `Map<String, T>` property extending `Property<M>` where `M extends Map<String, ? extends T>`. The name constructor initializes the value to a `HashMap`. Provides `size`, `get`, `remove`, `clear`, `keySet`, `containsKey`, and related methods. The protected helper `value()` throws `IllegalStateException` if the value is null.
- **package-info.java**: Package Javadoc and license header only.

## Gotchas

- **Null values:** List, set, and collection methods usually return `null`, `false`, `0`, or `-1` when the internal value is null. `AbstractPropertyMap` instead throws `IllegalStateException` through `value()`. Lazy initialization happens only in some paths: `add(int, T)` creates an `ArrayList`, and `addAll(Collection)` assigns the argument directly when the value is null.
- **Delimiter:** `fromString` splits on the regex from `getListDelimiter()`, so a regex metacharacter such as `|` or `.` needs escaping. The default delimiter is `,`.
- **Shared state:** `addAll(Collection)` stores the caller's collection by reference when the value is null, so later changes to that collection affect the property.
- **Set ordering:** `AbstractPropertySet.fromString` returns a `HashSet`, so the order of parsed values is not preserved.
- **Thread safety:** None of these classes add synchronization.
- **Subclassing:** The constructors are the extension points. Concrete subclasses are needed to fix the element type `T`.
