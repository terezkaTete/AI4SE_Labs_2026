# dto

Data transfer objects for the willow-ledger store module. This folder holds simple serializable beans that carry hit-count data for a single column between store code and its callers.

## Files

- **HitCountDto.java**: Serializable bean pairing a column name with a `MutableHitCount` (from `org.dragonrider.audit`).
  - Constructors: no-arg default, and `HitCountDto(String columnName, MutableHitCount hitcount)`.
  - Accessors: `getColumnName()` / `setColumnName(String)`, `getHitcount()` / `setHitcount(MutableHitCount)`.
  - `serialVersionUID = 1L`.
  - Depends on the `MutableHitCount` type from the audit library; the object is a plain holder with no logic or validation.

## Gotchas

- The class is a mutable JavaBean. Setters and getters are unguarded, and the object is not thread-safe.
- `hitcount` is a mutable reference, so the DTO shares state with whoever supplied the `MutableHitCount`. Changes made through that instance are visible here.
- No annotations, configuration keys, or init parameters are defined in this folder.
- There are no subfolders.
