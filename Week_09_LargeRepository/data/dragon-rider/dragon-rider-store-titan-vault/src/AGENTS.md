# src

Source root of the `dragon-rider-store-titan-vault` Maven module. It has no files of its own. Production code is under `main/` and tests are under `test/`.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production sources for the TitanVault (Couchbase) store implementations. Java code lives under `main/java/org/dragonrider/titanvault/`. Read `main/AGENTS.md` first.
- `test/`: Tests for the TitanVault store implementations, plus test inputs. Store tests are under `test/java/org/dragonrider/titanvault/`, and `test/resources/` holds `dragon-rider.xml`. Read `test/AGENTS.md` first.

## Collaborating modules

- `dragonrider-test`: Shared test suites used by the tests in `test/`.
- `org.dragonrider.audit.Event` and `org.dragonrider.utils.Util`: External dependencies of the TitanVault main code. See `main/AGENTS.md`.

## Gotchas

- This folder is a pass-through. Navigate to `main/` or `test/` before searching for classes.
- Before changing Couchbase behavior, read `main/java/org/dragonrider/titanvault/AGENTS.md` and the AGENTS.md files of its `store/` and `mapper/` subfolders.
- Known issues recorded in `main/AGENTS.md`:
  - `initCluster()` has no synchronization.
  - The `nodes(...)` set is shared.
  - Some Javadoc labels were copy-pasted and are wrong.
- Before running store tests against a real TitanVault instance, check the gotchas in `main/java/org/dragonrider/titanvault/AGENTS.md`. They cover `@Ignore` on the tests, hardcoded connection settings, and `clear()` wiping target buckets.
- `test/resources/dragon-rider.xml` references the external schema `dragon-rider-1.2.0.xsd` through `xsi:schemaLocation`. Validation requires that schema to be available online or on the classpath.
- Feature `uid` values in `dragon-rider.xml` must stay unique when you add entries.
