# dragonrider

This folder is the `org/dragonrider` package root of the test source tree. It has no test classes of its own. All test code lives under the `test/` subfolder, which uses package `org.dragonrider.test`.

## Files

None directly in this folder.

## Subfolders

- `test/`: Root of the test source tree for package `org.dragonrider.test`, with no test classes of its own. Read it to locate tests or decide where new ones go. It points to `test/store/`, which holds the JUnit 4 tests for the WillowLedger stores (`TreasuryLedger`, `CustodyLedger`, `AuditLedger`).

## Gotchas

- Do not add test classes directly to this folder. Put them in `test/`, or in a subfolder that matches the code under test, such as `test/store/` for WillowLedger stores.
- The `test/AGENTS.md` file says to read `store/AGENTS.md` before changing store tests. That file covers the test setup and its known inconsistencies.
