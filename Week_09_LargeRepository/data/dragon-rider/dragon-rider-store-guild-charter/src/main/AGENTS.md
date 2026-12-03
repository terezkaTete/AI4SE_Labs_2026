# main

This folder is the main source root of the `dragon-rider-store-guild-charter` module. It has no source files of its own. All Java code lives under `java/`, which bridges the `PropertyStore` abstraction to Apache Commons Configuration 1.x.

## Files

- No files are directly in this folder.

## Subfolders

- **java/**: Java source root containing the `org.dragonrider` package and the Commons Configuration bridge classes. Look here for any code change. Read `java/AGENTS.md` first.

## Gotchas

- Nothing in this folder runs directly. All code changes belong under `java/`.
- The bridge classes in `org.dragonrider.commonsconf` (`DragonCharter`, `PropertyStoreGuildCharter`) have no-arg constructors for IoC. Set the store or configuration before first use, using `setConfiguration` on `PropertyStoreGuildCharter` or a constructor argument.
- `PropertyStoreGuildCharter.listPropertyNames()` and `DragonCharter.setProperty` throw `NullPointerException` when their backing field is null. `conf()` throws `IllegalStateException` in the same case.
- Values are stored as strings, so type information is lost on write.
- `getKeys(prefix)` and `getProperties(prefix)` use plain `startsWith`, not dot-aware matching. For example, `getKeys("db")` also matches `dbname`.
- `DragonCharter.subset(prefix)` returns a copy. Writes to the subset do not reach the original store.
