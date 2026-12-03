# java

This is the Maven main source root (`src/main/java`) of the `dragon-rider-store-willow-ledger` module. It contains only the package tree, and all Java code lives under `org/`.

## Files

- No Java source files are directly in this folder.

## Subfolders

- **org/**: top of the `org` package tree. It holds no classes itself and leads to `org.dragonrider.willowledger`, the willow-ledger code. See `org/AGENTS.md`.

## Configuration and instantiation

- This folder defines no configuration keys, init parameters, or property files.
- Nothing here runs by itself. Classes under `org/` are loaded and instantiated by the runtime that scans the packages.
- The store beans need a `DataSource`. Wiring details are in `org/AGENTS.md` and the store subfolder's AGENTS.md.

## Gotchas

- Code-level gotchas are in the subfolder files. The most important:
  - `AuditLedger.getEventByUUID(String, Long)` binds only the UUID. The `timestamp` argument is not used in the query.
  - `CustodyLedger.updateProperty(Property<T>)` runs `deleteProperty` and `createProperty` as separate statements and has no `@Transactional`.
  - `TreasuryLedger.create` is `@Transactional`, so the feature row, permissions, and properties are written together.
  - Mappers depend on `JdbcStoreConstants` names and SQL aliases. A mismatch fails at runtime, not at compile time.
