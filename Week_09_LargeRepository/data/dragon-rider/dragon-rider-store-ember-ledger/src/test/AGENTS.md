# test

Test sources and fixtures for the `dragon-rider-store-ember-ledger` module. This folder has no files of its own. Its two subfolders hold the Java test classes (`java/`) and the sample property and XML inputs (`resources/`).

## Files

- None directly in this folder.

## Subfolders

- `java/`: Java test source root (`src/test/java`), organized by package path. Its `org/` tree holds tests under `org.dragonrider`, including `emberledger/` (`PropertyStoreEmberLedger`, `DragonRiderPolledConfigurationSource`). Look here for test classes. See `java/AGENTS.md`.
- `resources/`: Test fixtures: `application.properties`, `dragon-rider-configuration.xml`, and `dragon-rider-properties.xml`. Look here for the sample inputs used to test property loading and typing. See `resources/AGENTS.md`.

## Gotchas

- Test classes and fixtures are in separate trees. Find test classes under `java/` by package path, and find input files under `resources/`.
- Tests under `java/` share one JVM. Archaius configuration is process-wide, so a `ConfigurationManager.install` call in one test affects the others. See `java/AGENTS.md`.
- Keys in `resources/application.properties` (`a` to `g`) match the property names in the XML fixtures. Keep them aligned if a test compares the sources.
- Both XML fixtures point `xsi:schemaLocation` at a relative path to `src/main/resources`. That path resolves only when the file is read from `resources/`.
- Fixture contents differ between the XML files. `fixedValues`, `description`, and `type` appear only in `dragon-rider-properties.xml`. `resources/AGENTS.md` lists other known fixture quirks, such as the duplicate `EAST` value.
