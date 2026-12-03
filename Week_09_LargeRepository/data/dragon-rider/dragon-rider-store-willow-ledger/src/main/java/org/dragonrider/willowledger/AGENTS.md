# willowledger

This folder is the root package of the willow-ledger module (`org.dragonrider.willowledger`). It has no classes of its own. The implementation lives in the `store/` subpackage, which provides the JDBC persistence for the audit, property, and feature APIs.

## Files

- No Java source files are directly in this folder. Look in `store/` for the implementation.

## Subfolders

- **store/**: JDBC persistence layer (`AuditLedger`, `CustodyLedger`, `TreasuryLedger`), plus its `dto/` and `rowmapper/` subpackages. Look here for any code change, query, or persistence bug.

## Configuration and instantiation

- This folder defines no configuration keys, init parameters, or property files.
- The store beans need a `DataSource`. `CustodyLedger` and `TreasuryLedger` are `@Repository` beans and require component scanning. `AuditLedger` has no visible annotation and must be wired explicitly. See `store/AGENTS.md`.

## Gotchas

- Nothing in this folder runs by itself. Code-level gotchas are in `store/AGENTS.md`. The most important are:
  - `AuditLedger.getEventByUUID(String, Long)` binds only the UUID; the `timestamp` argument is not used in the query.
  - `CustodyLedger.updateProperty(Property<T>)` runs `deleteProperty` and `createProperty` as separate statements, with no `@Transactional` on the method.
  - `TreasuryLedger.create` is `@Transactional`, so the feature row, permissions, and properties are written together.
  - Mappers depend on `JdbcStoreConstants` names and SQL aliases. A mismatch fails at runtime, not at compile time.
