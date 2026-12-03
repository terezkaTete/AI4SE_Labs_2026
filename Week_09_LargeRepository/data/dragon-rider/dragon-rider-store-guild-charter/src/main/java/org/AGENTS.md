# org

This folder is the `org` package root in the `dragon-rider-store-guild-charter` module. It contains no source files of its own. The Java code lives under `org/dragonrider/`, which bridges the `PropertyStore` abstraction to Apache Commons Configuration 1.x.

## Files

- No files are directly in this folder.

## Subfolders

- **dragonrider/**: Root package `org.dragonrider`, with no source files of its own. Look in its `commonsconf/` subfolder for `DragonCharter` and `PropertyStoreGuildCharter`, the classes that convert between DRAGONRIDER properties and Commons Configuration.

## Gotchas

- Nothing in this folder runs directly. For code changes, read `dragonrider/AGENTS.md` and `dragonrider/commonsconf/AGENTS.md`.
- Both bridge classes have a no-arg constructor for IoC. Set the store or configuration before first use, using `setConfiguration` on `PropertyStoreGuildCharter` or a constructor argument.
- `PropertyStoreGuildCharter.listPropertyNames()` and `DragonCharter.setProperty` read their fields directly. They throw `NullPointerException` when the field is null. `conf()` throws `IllegalStateException` in the same case.
- Values are stored as strings, so type information is lost on write.
- `getKeys(prefix)` and `getProperties(prefix)` use plain `startsWith`, not dot-aware matching. For example, `getKeys("db")` also matches `dbname`.
- `DragonCharter.subset(prefix)` returns a copy. Writes to the subset do not reach the original store.
