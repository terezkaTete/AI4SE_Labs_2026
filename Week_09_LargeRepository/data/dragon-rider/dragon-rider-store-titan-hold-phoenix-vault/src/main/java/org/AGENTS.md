# org

Top-level package directory (`org/`) of the `dragon-rider-store-titan-hold-phoenix-vault` module, under `src/main/java`. It holds no classes itself; all code lives in the `org.dragonrider` package beneath it.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Root package `org.dragonrider`, which contains no classes of its own. Its `phoenixvault/` subfolder holds the DynamoDB base class `PhoenixVaultClient<T>`, `PhoenixVaultConstants`, and the `feature/` and `property/` stores. Look there for table access, config keys, or attribute names. See `dragonrider/AGENTS.md` for configuration and gotchas.

## Gotchas

- Do not add classes directly to `org/`. Place new code under `org/dragonrider/` (or its subpackages) so it follows the existing layout.
