# test

This folder is the root of the test source tree for package `org.dragonrider.test`. It contains no test classes of its own. The WillowLedger store tests live in the `store` subfolder.

## Files

None directly in this folder.

## Subfolders

- `store/`: JUnit 4 tests for the WillowLedger stores (`TreasuryLedger`, `CustodyLedger`, `AuditLedger`) in package `org.dragonrider.test.store`. Read it when changing store behavior, schema setup, or the store test support suites.

## Gotchas

- Put new tests in a subfolder that matches the code under test, such as `store/` for WillowLedger stores. Do not add test classes directly to this folder.
- Agents working in this folder should also read the `store/AGENTS.md` file, which covers the test setup and its known inconsistencies.
