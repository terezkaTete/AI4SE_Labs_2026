# java

This folder is the Java test source root (`src/test/java`) of the `dragon-rider-store-titan-vault` module. It contains no Java files directly, and all test code lives in the package tree under `org/`.

## Important files

- None directly in this folder.

## Subfolders

- `org/`: Root of the `org` package tree. It holds no Java files directly and leads to `org/dragonrider/`, which contains the `titanvault/` tests. Look here when navigating to TitanVault store tests. See `org/AGENTS.md`.

## Collaborating modules

- The tests under this tree cover the TitanVault-backed implementations in the module's main sources.
- The shared test suites come from `dragonrider-test`.

## Gotchas

- None specific to this folder. The subfolder gotchas (`@Ignore` on the tests, hardcoded connection settings, and `clear()` wiping target buckets) are documented in `org/dragonrider/titanvault/AGENTS.md`.
