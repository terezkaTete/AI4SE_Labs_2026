# commonsconf

This folder adapts DRAGONRIDER's `PropertyStore` abstraction to Apache Commons Configuration 1.x in both directions: `DragonCharter` exposes a store as a `Configuration`, and `PropertyStoreGuildCharter` exposes a `Configuration` as a `PropertyStore`. There are no subfolders.

## Files

- **DragonCharter.java**: `extends AbstractConfiguration`, a bridge from `PropertyStore` to `Configuration`.
  - Constructors: `DragonCharter()` (no store) and `DragonCharter(PropertyStore)`.
  - `setProperty(key, value)` adds the property if missing, then updates it with `String.valueOf(value)`.
  - `addProperty` and `addPropertyDirect` create properties through `PropertyFactory.createProperty(key, value)`.
  - `getProperty(key)` returns `readProperty(key).getValue()`.
  - `getProperties(prefix)` and `getKeys(prefix)` filter by `startsWith(prefix)`.
  - `subset(prefix)` copies matching properties into a new `InMemoryPropertyStore` and returns a new `DragonCharter` over it.
  - `clearProperty` calls `deleteProperty`; `clear` calls `clear`; `containsKey` calls `existProperty`; `isEmpty` calls `isEmpty`.
  - `getKeys()` returns the iterator from `listPropertyNames()`.
  - Private `getValue(key)` is unused in the shown code.
  - Uses `DELIMITER = ","` for multivalued properties.

- **PropertyStoreGuildCharter.java**: `extends AbstractPropertyStore`, a `PropertyStore` backed by a commons `Configuration`.
  - Constructors: `PropertyStoreGuildCharter()` (for IoC, configure with the setter) and `PropertyStoreGuildCharter(Configuration)`.
  - `getConfiguration()` and `setConfiguration(...)` are the bean accessors.
  - `existProperty` checks `containsKey`; `readAllProperties` iterates all keys.
  - `readProperty` returns `new EstateScroll(name, value)`.
  - `createProperty` stores `value.asString()`.
  - `deleteProperty` and `readProperty` throw `PropertyNotFoundException` for missing names.
  - `createProperty` throws `PropertyAlreadyExistException` for existing names.
  - `listPropertyNames` returns the configuration's keys as a `Set<String>`.

## Dependencies

- Apache Commons Configuration 1.x (`Configuration`, `AbstractConfiguration`).
- `org.dragonrider.property`: `Property`, `EstateScroll`, `PropertyFactory`, `store.PropertyStore`, `store.AbstractPropertyStore`, `store.InMemoryPropertyStore`.
- `org.dragonrider.exception`: `PropertyNotFoundException`, `PropertyAlreadyExistException`, `InvalidPropertyTypeException`.
- `org.dragonrider.utils.Util`.

## Gotchas

- Both classes are created with a no-arg constructor for IoC. Call `setConfiguration` or supply the store, or the first use fails. `PropertyStoreGuildCharter.conf()` throws `IllegalStateException`, but `listPropertyNames()` reads the `configuration` field directly and throws `NullPointerException` when it is null.
- `DragonCharter()` leaves the store null. Calls that go through `dragonriderStore()` depend on the truncated part of the file for their null handling. `setProperty` reads the `dragonriderStore` field directly and throws `NullPointerException` when it is null.
- Values are persisted as strings. `createProperty` and `setProperty` store `asString()` or `String.valueOf(value)`, so type information is lost.
- Prefix matching is a plain `startsWith`, not dot-aware. `getKeys("db")` also matches `dbname`.
- In `createProperty`, `Util.hasLength(value.getName())` is called without `assert`, and its result is not checked. The check may therefore not enforce anything; verify this in `Util` before relying on it.
- `DragonCharter.subset` returns a copy, so writes to the subset do not reach the original store.
