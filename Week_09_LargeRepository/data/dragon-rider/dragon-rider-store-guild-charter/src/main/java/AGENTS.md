# java

This is the Java source root of the `dragon-rider-store-guild-charter` module. It has no source files of its own. All code sits under the `org` package tree, which bridges the `PropertyStore` abstraction to Apache Commons Configuration 1.x.

## Files

- No files are directly in this folder.

## Subfolders

- **org/**: Package root `org`, with no source files of its own. Look here to reach `org/dragonrider/` and its bridge classes. Read `org/AGENTS.md` first.
- **org/dragonrider/**: Root package `org.dragonrider`, with no source files of its own. Read `org/dragonrider/AGENTS.md` for the package layout.
- **org/dragonrider/commonsconf/**: Contains `DragonCharter` and `PropertyStoreGuildCharter`, the classes that convert between DRAGONRIDER properties and Commons Configuration. Read `org/dragonrider/commonsconf/AGENTS.md` before changing either class.

## Gotchas

- Nothing in this folder runs directly. Code changes belong in the subfolders listed above.
- Both bridge classes have a no-arg constructor for IoC. Set the store or configuration before first use, either with `setConfiguration` on `PropertyStoreGuildCharter` or through a constructor argument.
- `PropertyStoreGuildCharter.listPropertyNames()` and `DragonCharter.setProperty` read their fields directly and throw `NullPointerException` when the field is null. `conf()` throws `IllegalStateException` in the same case.
- Values are stored as strings, so type information is lost on write.
- `getKeys(prefix)` and `getProperties(prefix)` use plain `startsWith`, not dot-aware matching. For example, `getKeys("db")` also matches `dbname`.
- `DragonCharter.subset(prefix)` returns a copy. Writes to the subset do not reach the original store.
