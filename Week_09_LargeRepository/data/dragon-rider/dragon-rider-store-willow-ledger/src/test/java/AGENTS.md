# java

This folder is the root of the test source tree for the `dragon-rider-store-willow-ledger` module. It contains no Java files itself. All test classes live in the `org/` package subtree.

## Files

None directly in this folder.

## Subfolders

- `org/`: Package root for the tests. Contains no classes itself and holds only the `dragonrider/` subtree. Read it to locate tests for `org.dragonrider`.

## Gotchas

- Do not put test classes in this folder. Place each one in the subfolder that matches its package, such as `org/dragonrider/test/store/` for WillowLedger store tests.
- Before changing store tests, read the `AGENTS.md` files in `org/`, `org/dragonrider/`, `org/dragonrider/test/`, and `org/dragonrider/test/store/`. The store tests use JUnit 4, and `org/dragonrider/test/store/AGENTS.md` covers their setup and known inconsistencies.
