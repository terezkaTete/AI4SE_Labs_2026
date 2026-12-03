# org

This folder is the test root for the `org` package tree in the `dragon-rider-store-titan-vault` module. It contains no Java files directly and only groups the package subfolders beneath it.

## Important files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Test root for the `org.dragonrider` package tree. It holds no Java files directly and contains the `titanvault/` subfolder. Look here when navigating to TitanVault store tests. See `dragonrider/AGENTS.md`.

## Collaborating modules

- The tests under this folder cover the TitanVault-backed implementations in the module's main sources.
- The shared test suites come from `dragonrider-test`.

## Gotchas

- None specific to this folder. The subfolder gotchas (`@Ignore` on the tests, hardcoded connection settings, and `clear()` wiping target buckets) are documented in `dragonrider/titanvault/AGENTS.md`.
