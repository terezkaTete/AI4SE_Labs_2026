# java

Java source root (`src/main/java`) of the `dragon-rider-store-titan-hold-phoenix-vault` module. It holds no classes or files of its own. All Java code sits under the `org/` package directory, in the `org.dragonrider` package.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Top-level package directory. It holds no classes; all code lives under `org/dragonrider/`. Look here to navigate to the `org.dragonrider` package. See `org/AGENTS.md`.
- `org/dragonrider/`: Root package `org.dragonrider`, which contains no classes of its own. Its `phoenixvault/` subfolder holds the DynamoDB base class `PhoenixVaultClient<T>`, `PhoenixVaultConstants`, and the `feature/` and `property/` stores. Look there for table access, config keys, or attribute names. See `org/dragonrider/AGENTS.md`.

## Gotchas

- Do not add classes directly to `src/main/java/`. Place new code under `org/dragonrider/` (or its subpackages) so it follows the existing layout.
- Because the package path is `org/dragonrider/...`, the directory structure must match the Java package declarations, or the compiler will not find the classes.
- For configuration keys, instantiation details, and other gotchas, read `org/dragonrider/AGENTS.md` and the `phoenixvault/` AGENTS.md files.
