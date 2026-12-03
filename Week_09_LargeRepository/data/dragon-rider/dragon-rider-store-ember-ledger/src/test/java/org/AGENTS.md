# org

This folder is the package root for `org` under `src/test/java` in the `dragon-rider-store-ember-ledger` module. It contains no test classes or other files of its own. The tests are in subfolders that follow the package path.

## Subfolders

- `dragonrider/`: test root for the `org.dragonrider` package tree. It has no tests of its own. Look here for tests under `org.dragonrider`, including the `emberledger/` tests (`PropertyStoreEmberLedger`, `DragonRiderPolledConfigurationSource`). See `dragonrider/AGENTS.md` for details.

## Gotchas

- Tests under this tree share one JVM. Archaius configuration is process-wide, so a `ConfigurationManager.install` call in one test affects the others. See `dragonrider/AGENTS.md` for the specific test that does this.
