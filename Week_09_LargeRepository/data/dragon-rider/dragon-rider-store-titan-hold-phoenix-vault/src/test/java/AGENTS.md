# java

Root test source directory for the `dragon-rider-store-titan-hold-phoenix-vault` module of the dragon-rider Maven project. It holds only the top-level package tree for test classes, and the tests themselves live in the subfolders.

## Files

None directly in this folder.

## Subfolders

- `org/`: Root test folder for the `org` package tree. It contains no tests itself, so go into its subfolders (starting with `org/dragonrider/`) to find test classes. See `org/AGENTS.md`.

## Gotchas

- This folder contains no test classes, resources, or configuration. Look in `org/` and its subfolders for the actual tests and their setup.
- Java package directories must match the package declarations of the classes they contain. When you add a test, place it under the directory that matches its package.
