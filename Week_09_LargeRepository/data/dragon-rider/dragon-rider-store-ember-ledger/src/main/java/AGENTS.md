# java

Source root for the `dragon-rider-store-ember-ledger` module's main Java code, following the standard Maven layout. This folder has no Java files of its own. All code is in package subfolders under `org/`.

## Files

None directly in this folder.

## Subfolders

- `org/`: Top-level package directory with no Java files of its own. Its subpackage `org/dragonrider/emberledger/` holds `PropertyStoreEmberLedger` and `DragonRiderPolledConfigurationSource`, which bridge `PropertyStore` to Netflix Archaius and Apache Commons Configuration. Look there for dynamic configuration backed by a property store. See `org/AGENTS.md` for details.

## Gotchas

- Nothing in this folder is executable on its own. Put new classes in a package subfolder such as `org/dragonrider/emberledger/`, not directly under `src/main/java/`.
- Package paths must match the directory structure (`org/dragonrider/emberledger/` for `org.dragonrider.emberledger`), as Maven and the Java compiler expect.
- This file covers only what is present in the given context. Class-level details, config keys, and lifecycle behavior are documented in the subfolder AGENTS.md files, not here.
