# dragonrider

Test root for the `org.dragonrider` package in the `dragon-rider-store-council-seal` module. This folder holds no test classes of its own; it only groups the package's test subfolders.

## Files

- None directly in this folder.

## Subfolders

- `cache/`: Test package for `org.dragonrider.cache`. It has no tests of its own. Its `store/` subfolder holds the CouncilSeal-backed store tests (`PropertyStoreCouncilSealEmbeddedTest`, `RelicVaultCouncilSealEmbeddedTest`). Look here for CouncilSeal store tests. See `cache/AGENTS.md` and `cache/store/AGENTS.md` for details, including the `it/` subfolder that targets an external server.

## Gotchas

- No code in this folder, so no folder-level gotchas apply.
- Setup details for the store tests (`@Ignore` annotations, port `8800`, and the `dragonrider.xml` classpath requirement) are documented in `cache/store/AGENTS.md`.
