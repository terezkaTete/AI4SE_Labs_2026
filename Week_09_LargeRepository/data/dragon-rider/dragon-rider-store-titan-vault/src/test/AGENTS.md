# test

Test source root for the `dragon-rider-store-titan-vault` module (`src/test`). It holds Java test code under `java/` and test input files under `resources/`. The tests cover the TitanVault-backed implementations in the module's main sources and use shared suites from `dragonrider-test`.

## Important files

- None directly in this folder.

## Subfolders

- `java/`: Java test source root (`src/test/java`). All test classes live under `org/dragonrider/titanvault/`. Look here for TitanVault store tests. See `java/AGENTS.md`.
- `resources/`: Test input files. Holds `dragon-rider.xml`, a sample feature configuration (features, groups, security roles, flip strategy). Look here when a test needs feature definitions. See `resources/AGENTS.md`.

## Collaborating modules

- `dragon-rider-store-titan-vault` main sources: the TitanVault-backed implementations under test.
- `dragonrider-test`: shared test suites used by the tests in this tree.

## Gotchas

- This folder has no files of its own. Look in `java/` for test code and `resources/` for test input.
- Store test gotchas (`@Ignore` on the tests, hardcoded connection settings, and `clear()` wiping target buckets) are documented in `java/org/dragonrider/titanvault/AGENTS.md`. Check them before running the tests against a real TitanVault instance.
- `resources/dragon-rider.xml` references the external schema `dragon-rider-1.2.0.xsd` through `xsi:schemaLocation`. Validation needs that schema available online or on the classpath.
- Feature `uid` values in `dragon-rider.xml` are identifiers. Keep them unique when you add entries.
