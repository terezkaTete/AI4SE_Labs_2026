# java

This folder is the Java test source root for the `dragon-rider-store-ember-ledger` module (`src/test/java`). It contains no test classes directly. All test code sits in subfolders that follow the package path.

## Files

- None directly in this folder.

## Subfolders

- `org/`: package root for `org` test sources. It has no tests of its own. Look here for tests under `org.dragonrider`, including `emberledger/` (`PropertyStoreEmberLedger`, `DragonRiderPolledConfigurationSource`). See `org/AGENTS.md`.

## Gotchas

- Place test classes in a folder that matches their package path, because this tree is organized by package.
- Tests under this tree share one JVM. Archaius configuration is process-wide, so a `ConfigurationManager.install` call in one test affects the others. See `org/AGENTS.md` and `org/dragonrider/AGENTS.md` for the specific test that does this.
