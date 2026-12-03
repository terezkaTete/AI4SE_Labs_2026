# src

Source tree of the `dragon-rider-store-ember-ledger` module, split into `main/` (production code and resources) and `test/` (tests and fixtures). This folder has no files of its own, so work in the subfolders.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Main source tree. Its `java/` subfolder holds the `org.dragonrider.emberledger` package, with `PropertyStoreEmberLedger` and `DragonRiderPolledConfigurationSource`, which bridge `PropertyStore` to Netflix Archaius and Apache Commons Configuration. Look here for production Java code or property-store-backed dynamic configuration. See `main/AGENTS.md` and `main/java/AGENTS.md`.
- `test/`: Test sources and fixtures. Its `java/` subfolder holds the Java test classes, and its `resources/` subfolder holds sample inputs (`application.properties`, `dragon-rider-configuration.xml`, `dragon-rider-properties.xml`) for property loading and typing tests. See `test/AGENTS.md`, `test/java/AGENTS.md`, and `test/resources/AGENTS.md`.

## Gotchas

- Do not add files directly under `src/`. Put production Java code under `main/java/` and test Java code under `test/java/`, in directories that match their package names.
- Maven expects package paths to match directory structure. Use `org/dragonrider/emberledger/` for `org.dragonrider.emberledger`.
- Test classes and fixtures are in separate trees. Find test classes under `test/java/` and input files under `test/resources/`.
- Tests under `test/java/` share one JVM. Archaius configuration is process-wide, so a `ConfigurationManager.install` call in one test affects the others. See `test/java/AGENTS.md`.
- Class-level details, config keys, and lifecycle behavior are documented in the subfolder AGENTS.md files, not in this file.
