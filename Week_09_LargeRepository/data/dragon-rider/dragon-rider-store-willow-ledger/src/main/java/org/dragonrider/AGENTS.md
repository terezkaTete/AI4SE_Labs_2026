# dragonrider

The `org.dragonrider` package is the parent of the willow-ledger code. This folder contains no Java classes; the implementation lives in the `willowledger/` subpackage. Use this file to find where to work, then read the subfolder's AGENTS.md.

## Files

- No Java source files are directly in this folder.

## Subfolders

- **willowledger/**: root package of the willow-ledger module (`org.dragonrider.willowledger`). It has no classes of its own. Its `store/` subpackage holds the JDBC persistence layer (`AuditLedger`, `CustodyLedger`, `TreasuryLedger`). Look here for ledger or persistence work. See `willowledger/AGENTS.md`.

## Configuration and instantiation

- This folder defines no configuration keys, init parameters, or property files.
- The store beans need a `DataSource`. `CustodyLedger` and `TreasuryLedger` are `@Repository` beans and require component scanning. `AuditLedger` has no visible annotation and must be wired explicitly. See `willowledger/store/AGENTS.md`.

## Gotchas

- Nothing in this folder runs by itself, so there is nothing to instantiate here.
- Code-level gotchas are in the subfolder files. The most important:
  - `AuditLedger.getEventByUUID(String, Long)` binds only the UUID. The `timestamp` argument is not used in the query.
  - `CustodyLedger.updateProperty(Property<T>)` runs `deleteProperty` and `createProperty` as separate statements. The method has no `@Transactional`.
  - `TreasuryLedger.create` is `@Transactional`, so the feature row, permissions, and properties are written together.
  - Mappers depend on `JdbcStoreConstants` names and SQL aliases. A mismatch fails at runtime, not at compile time.
