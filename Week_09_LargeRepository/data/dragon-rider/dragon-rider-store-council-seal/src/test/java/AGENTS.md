# java

Test source root for the `dragon-rider-store-council-seal` module's Java tests. This folder has no test classes of its own. It holds only the `org` package tree, where the tests live.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Test root for the `org` package tree. It has no tests itself and groups the `org.dragonrider` test packages. See `org/AGENTS.md` for its contents.

## Gotchas

- No code lives directly in this folder, so no folder-level gotchas apply.
- Setup for the CouncilSeal store tests (`@Ignore` annotations, port `8800`, and the `dragonrider.xml` classpath requirement) is documented in `org/dragonrider/cache/store/AGENTS.md`.
