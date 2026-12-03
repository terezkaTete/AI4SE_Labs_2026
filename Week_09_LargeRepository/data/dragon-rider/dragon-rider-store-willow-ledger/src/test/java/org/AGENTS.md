# org

This folder is the `org` package root of the test source tree under `src/test/java`. It contains no Java files of its own, only the `dragonrider/` package subtree, which holds the WillowLedger tests.

## Files

None directly in this folder.

## Subfolders

- `dragonrider/`: Package root for `org.dragonrider`. Contains no test classes itself; its `test/` subfolder holds the tests. Read it to find where tests live under `org.dragonrider`.

## Gotchas

- Test classes do not belong in this folder. Place them in the subfolder that matches their package, such as `dragonrider/test/store/` for WillowLedger store tests.
- Before changing store tests, read the `AGENTS.md` files in `dragonrider/`, `dragonrider/test/`, and `dragonrider/test/store/`. The store tests use JUnit 4, and `dragonrider/test/store/AGENTS.md` covers their setup and known inconsistencies.
