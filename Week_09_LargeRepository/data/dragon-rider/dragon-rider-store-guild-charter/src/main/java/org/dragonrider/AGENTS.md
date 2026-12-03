# dragonrider

This folder is the root package of the `org.dragonrider` Java code. It has no source files of its own. Its only subfolder, `commonsconf`, adapts the `PropertyStore` abstraction to Apache Commons Configuration 1.x in both directions.

## Files

- No files are directly in this folder. Look in `commonsconf/` for the implementation.

## Subfolders

- **commonsconf/**: `DragonCharter` (`PropertyStore` to `Configuration`) and `PropertyStoreGuildCharter` (`Configuration` to `PropertyStore`). Look here for any code that bridges DRAGONRIDER properties and Commons Configuration.

## Gotchas

- Both bridge classes have a no-arg constructor for IoC. Call `setConfiguration` on `PropertyStoreGuildCharter`, or pass the store or configuration to the constructor, before first use.
- `PropertyStoreGuildCharter.listPropertyNames()` reads the `configuration` field directly, so it throws `NullPointerException` when the field is null. `conf()` throws `IllegalStateException` in the same case.
- `DragonCharter.setProperty` reads the `dragonriderStore` field directly and throws `NullPointerException` when it is null. `DragonCharter()` leaves that field null.
- Values are stored as strings (`asString()` or `String.valueOf(value)`), so type information is lost on write.
- `getKeys(prefix)` and `getProperties(prefix)` use plain `startsWith`, not dot-aware matching. `getKeys("db")` also matches `dbname`.
- `PropertyStoreGuildCharter.createProperty` calls `Util.hasLength(value.getName())` without `assert` and ignores the result. Check `org.dragonrider.utils.Util` before assuming this validates the name.
- `DragonCharter.subset(prefix)` returns a copy in a new `InMemoryPropertyStore`. Writes to the subset do not reach the original store.
- `DragonCharter` uses `DELIMITER = ","` for multivalued properties.
