# org

This folder is the top-level `org` directory of the `dragon-rider-store-ember-ledger` module's source tree. It contains no Java source files directly. Code lives in the package subfolders, so work in those.

## Files

None directly in this folder.

## Subfolders

- `dragonrider/`: The root package `org.dragonrider`, which holds no Java files of its own. Its subpackage `emberledger/` (see `dragonrider/emberledger/`) contains `PropertyStoreEmberLedger` and `DragonRiderPolledConfigurationSource`, which bridge `PropertyStore` to Netflix Archaius and Apache Commons Configuration. Look there for dynamic configuration from a property store.

## Gotchas

- Nothing in this folder is executable on its own. Add new code in the appropriate subpackage, not directly under `org/`.
