# dragonrider

This folder is the test root for the `org.dragonrider` package tree. It contains no Java files directly and only groups the per-module test folders beneath it.

## Important files

- None directly in this folder.

## Subfolders

- `titanvault/`: Root test folder for the TitanVault store module (`org.dragonrider.titanvault`). It holds no classes itself and contains the `test/` subfolder. Look here when working on TitanVault store tests. See `titanvault/AGENTS.md`.

## Collaborating modules

- The `titanvault/` subtree tests the TitanVault-backed implementations in the `dragon-rider-store-titan-vault` module's main sources.
- The shared test suites come from `dragonrider-test`.

## Gotchas

- None specific to this folder. The subfolder gotchas (`@Ignore` on the tests, hardcoded connection settings, and `clear()` wiping target buckets) are documented in `titanvault/AGENTS.md`.
