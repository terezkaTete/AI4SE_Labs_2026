# org

This folder is the top of the `org` package tree in the willow-ledger module. It holds no Java classes of its own. Its only content is the `dragonrider/` subpackage, which contains the willow-ledger implementation.

## Files

- No Java source files are directly in this folder.

## Subfolders

- **dragonrider/**: the `org.dragonrider` package, parent of the willow-ledger code. It has no classes of its own. Go here to find the willow-ledger package. See `dragonrider/AGENTS.md`.
- **dragonrider/willowledger/**: root package of the willow-ledger module (`org.dragonrider.willowledger`). It has no classes of its own. Look here for ledger or persistence work. See `dragonrider/willowledger/AGENTS.md`.
- **dragonrider/willowledger/store/**: JDBC persistence layer with `AuditLedger`, `CustodyLedger`, and `TreasuryLedger`. Look here for ledger queries, mappers, or transactions. See `dragonrider/willowledger/store/AGENTS.md`.

## Configuration and instantiation

- This folder defines no configuration keys, init parameters, or property files.
- Nothing in this folder runs by itself, so there is nothing to instantiate here.
- The store beans need a `DataSource`. `CustodyLedger` and `TreasuryLedger` are `@Repository` beans and require component scanning. `AuditLedger` has no visible annotation and must be wired explicitly. See `dragonrider/willowledger/store/AGENTS.md`.

## Gotchas

- Code-level gotchas are in the subfolder files. The most important:
  - `AuditLedger.getEventByUUID(String, Long)` binds only the UUID. The `timestamp` argument is not used in the query.
  - `CustodyLedger.updateProperty(Property<T>)` runs `deleteProperty` and `createProperty` as separate statements. The method has no `@Transactional`.
  - `TreasuryLedger.create` is `@Transactional`, so the feature row, permissions, and properties are written together.
  - Mappers depend on `JdbcStoreConstants` names and SQL aliases. A mismatch fails at runtime, not at compile time.
