# main

Main source tree of the `dragon-rider-store-ember-ledger` module, laid out in the standard Maven structure. This folder has no files of its own; all main code sits in the `java/` subfolder.

## Files

None directly in this folder.

## Subfolders

- `java/`: Source root for the module's main Java code. Contains the `org/` package tree. Its package `org/dragonrider/emberledger/` holds `PropertyStoreEmberLedger` and `DragonRiderPolledConfigurationSource`, which bridge `PropertyStore` to Netflix Archaius and Apache Commons Configuration. Look here for any Java code or dynamic configuration backed by a property store. See `java/AGENTS.md` for details.

## Gotchas

- Do not add files directly under `src/main/`. Java sources belong under `java/`, in directories that match their package, for example `java/org/dragonrider/emberledger/` for `org.dragonrider.emberledger`.
- Maven and the Java compiler expect package paths to match directory structure.
- Class-level details, config keys, and lifecycle behavior are documented in the subfolder AGENTS.md files, not in this file.
