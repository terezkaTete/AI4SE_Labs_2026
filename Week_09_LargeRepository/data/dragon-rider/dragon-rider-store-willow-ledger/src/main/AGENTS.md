# main

This is the Maven `src/main` folder of the `dragon-rider-store-willow-ledger` module. It holds no source files itself. Its only content is the `java/` source root, which contains the `org.dragonrider.willowledger` code.

## Files

- No files are directly in this folder.

## Subfolders

- **java/**: Maven main source root (`src/main/java`). All Java code lives under `org/`. See `java/AGENTS.md`.

## Configuration and instantiation

- This folder defines no configuration keys, init parameters, or property files.
- Nothing here runs by itself. Classes under `java/org/` are loaded and instantiated by the runtime that scans the packages.
- The store beans need a `DataSource`. Wiring details are in `java/org/AGENTS.md` and the store subfolder's AGENTS.md.

## Gotchas

- Code-level gotchas are in the subfolder files. Start with `java/AGENTS.md`, which lists the most important:
  - `AuditLedger.getEventByUUID(String, Long)` binds only the UUID. The `timestamp` argument is not used in the query.
  - `CustodyLedger.updateProperty(Property<T>)` runs `deleteProperty` and `createProperty` as separate statements and has no `@Transactional`.
  - `TreasuryLedger.create` is `@Transactional`, so the feature row, permissions, and properties are written together.
  - Mappers depend on `JdbcStoreConstants` names and SQL aliases. A mismatch fails at runtime, not at compile time.
